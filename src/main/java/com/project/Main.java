package com.project;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.json.JSONObject;

/**
 * Classe principal que arrenca l'aplicació JavaFX.
 * S'encarrega de vigilar la mida de la finestra i sincronitzar l'estat
 * entre les vistes de mòbil i escriptori de forma bidireccional.
 */
public class Main extends Application {

    // Amplada i alçada inicials per defecte en obrir l'aplicació
    final int WINDOW_WIDTH = 600;
    final int WINDOW_HEIGHT = 400;

    // Mides mínimes permeses (evita que la finestra s'encongeixi fins a desaparèixer)
    final int MIN_WIDTH = 350;
    final int MIN_HEIGHT = 500;

    // Amplada límit (en píxels) per canviar dinàmicament entre disseny mòbil i escriptori
    private static final double PRAGMA_WIDTH = 600;

    // Guarda l'identificador de la pantalla activa en cada moment
    private String vistaActual = "";
    private Stage stage;

    // VARIABLES GLOBALS DE MEMÒRIA: Recorden què mirava l'usuari abans de redimensionar
    private static String categoriaGuardada = "Personatges";
    private static JSONObject elementoGuardado = null;

    @Override
    public void start(Stage stage) throws Exception {
        this.stage = stage;

        // Aplica una tipografia base al contenidor principal
        UtilsViews.parentContainer.setStyle("-fx-font: 14 arial;");

        // PRECÀRREGA OBLIGATÒRIA: Registrem els 4 fitxers FXML a l'estructura estàtica
        UtilsViews.addView(getClass(), "Desktop", "/assets/layout.fxml");
        UtilsViews.addView(getClass(), "MobileMenu", "/assets/vista_mobil_menu.fxml");
        UtilsViews.addView(getClass(), "MobileList", "/assets/vista_mobil.fxml");
        UtilsViews.addView(getClass(), "MobileDetail", "/assets/vista_mobil_detall.fxml");

        // Avaluem la mida de la finestra a l'inici per carregar la vista correcta
        actualitzarVistaDinamica();

        // OIENT ELÀSTIC: Escolta en temps real quan l'usuari estira o encongeix la finestra
        stage.widthProperty().addListener((obs, oldVal, newVal) -> actualitzarVistaDinamica());

        // Construcció de l'escena i vinculació del full d'estils CSS extern
        Scene scene = new Scene(UtilsViews.parentContainer);
        scene.getStylesheets().add(getClass().getResource("/assets/estils.css").toExternalForm());

        stage.setScene(scene);
        stage.setTitle("Nintendo DB");
        stage.setMinWidth(MIN_WIDTH);
        stage.setWidth(WINDOW_WIDTH);
        stage.setMinHeight(MIN_HEIGHT);
        stage.setHeight(WINDOW_HEIGHT);
        stage.show();
    }

    /**
     * Commuta les pantalles de forma reactiva i sincronitza l'element seleccionat
     */
    private void actualitzarVistaDinamica() {
        double width = stage.getWidth();

        // ========================================================
        // CAS A: COMPORTAMENT MÒBIL (Finestra petita / estreta)
        // ========================================================
        if (Double.isNaN(width) || width < PRAGMA_WIDTH) {
            if (!vistaActual.startsWith("Mobile")) {

                // 1. Consultem al controlador d'escriptori què mirava l'usuari
                Controller ctrlDesktop = (Controller) UtilsViews.getController("Desktop");
                if (ctrlDesktop != null) {
                    elementoGuardado = ctrlDesktop.obtenirElementSeleccionatEscriptori();
                    categoriaGuardada = ctrlDesktop.obtenirCategoriaActualEscriptori();
                }

                // 2. Navegació intel·ligent: Si hi havia un element triat, saltem al detall mòbil
                if (elementoGuardado != null) {
                    // Omplim també la llista mòbil en segon pla per si l'usuari prem "Back"
                    Controller ctrlList = (Controller) UtilsViews.getController("MobileList");
                    if (ctrlList != null) ctrlList.actualitzarLlistaMobil(categoriaGuardada);

                    Controller ctrlDetail = (Controller) UtilsViews.getController("MobileDetail");
                    if (ctrlDetail != null) ctrlDetail.carregarDetallMobilFisic(elementoGuardado);

                    vistaActual = "MobileDetail";
                    UtilsViews.setView("MobileDetail");
                } else {
                    vistaActual = "MobileMenu";
                    UtilsViews.setView("MobileMenu");
                }
            }
        }
        // ========================================================
        // CAS B: COMPORTAMENT ESCRIPTORI (Finestra gran / ampla)
        // ========================================================
        else {
            if (!vistaActual.equals("Desktop")) {
                vistaActual = "Desktop";
                UtilsViews.setView("Desktop");

                // Restaurem l'estat guardat mentre l'usuari navegava en mode mòbil
                if (elementoGuardado != null) {
                    Controller ctrlDesktop = (Controller) UtilsViews.getController("Desktop");
                    if (ctrlDesktop != null) {
                        ctrlDesktop.seleccionarElementEnEscriptori(categoriaGuardada, elementoGuardado.optString("name", ""));
                    }
                }
            }
        }
    }

    /**
     * Mètode pont utilitzat pel controlador mòbil per desar la selecció activa
     */
    public static void registrarElementoActivoMobil(String categoria, JSONObject obj) {
        categoriaGuardada = categoria;
        elementoGuardado = obj;
    }

    public static void main(String[] args) {
        launch(args);
    }
}
