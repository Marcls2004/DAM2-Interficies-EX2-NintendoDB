package com.project;

import java.util.ArrayList;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.collections.ObservableList;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.util.Duration;

/**
 * Classe d'utilitat encarregada de gestionar la precàrrega i les transicions
 * animades entre les diferents vistes FXML del projecte.
 */
public class UtilsViews {

    // Contenidor gràfic principal (pila) on se superposen totes les vistes carregades
    public static StackPane parentContainer = new StackPane();

    // Llista paral·lela que desa les instàncies dels controladors associats a cada FXML
    public static ArrayList<Object> controllers = new ArrayList<>();

    /**
     * Carrega un fitxer FXML en memòria, li assigna un ID únic i l'afegeix al StackPane.
     */
    public static void addView(Class<?> cls, String name, String path) throws Exception {
        boolean defaultView = false;

        FXMLLoader loader = new FXMLLoader(cls.getResource(path));
        Pane view = loader.load();
        ObservableList<Node> children = parentContainer.getChildren();

        // La primera vista afegida serà la visible per defecte en arrencar
        if (children.isEmpty()) {
            defaultView = true;
        }

        view.setId(name);
        view.setVisible(defaultView);
        view.setManaged(defaultView); // Evita reservar espai si la vista està oculta

        children.add(view);
        controllers.add(loader.getController());
    }

    /**
     * Cerca i retorna el controlador associat a l'identificador d'una vista.
     */
    public static Object getController(String viewId) {
        int index = 0;
        for (Node n : parentContainer.getChildren()) {
            if (n.getId().equals(viewId)) {
                return controllers.get(index);
            }
            index++;
        }
        return null;
    }

    /**
     * Retorna l'ID de la pantalla que s'està mostrant actualment.
     */
    public static String getActiveView() {
        for (Node n : parentContainer.getChildren()) {
            if (n.isVisible()) {
                return n.getId();
            }
        }
        return null;
    }

    /**
     * Canvia de pantalla de forma instantània (sense animació).
     */
    public static void setView(String viewId) {
        ArrayList<Node> list = new ArrayList<>(parentContainer.getChildrenUnmodifiable());

        for (Node n : list) {
            if (n.getId().equals(viewId)) {
                n.setVisible(true);
                n.setManaged(true);
            } else {
                n.setVisible(false);
                n.setManaged(false);
            }
        }
        parentContainer.requestFocus();
    }

    /**
     * Canvia de pantalla amb una animació de lliscament horitzontal (estil app mòbil).
     */
    public static void setViewAnimating(String viewId) {
        ArrayList<Node> list = new ArrayList<>(parentContainer.getChildrenUnmodifiable());

        // 1. Localitza la vista actual i la vista de destí
        Node curView = null;
        for (Node n : list) {
            if (n.isVisible()) curView = n;
        }
        if (curView == null || curView.getId().equals(viewId)) return;

        Node nxtView = null;
        for (Node n : list) {
            if (n.getId().equals(viewId)) nxtView = n;
        }
        if (nxtView == null) return;

        // Fa visible la vista de destí perquè JavaFX la renderitzi durant el moviment
        nxtView.setVisible(true);
        nxtView.setManaged(true);

        double width = parentContainer.getScene().getWidth();
        double xLeftStart, xLeftEnd, xRightStart, xRightEnd;
        Node animatedViewLeft, animatedViewRight;

        // 2. Determina el sentit del lliscament segons l'ordre de les pantalles
        if (list.indexOf(curView) < list.indexOf(nxtView)) {
            // Avançar: la vista actual surt cap a l'esquerra i la nova entra per la dreta
            xLeftStart = 0;
            xLeftEnd = -width;
            xRightStart = width;
            xRightEnd = 0;
            animatedViewLeft = curView;
            animatedViewRight = nxtView;

            curView.translateXProperty().set(xLeftStart);
            nxtView.translateXProperty().set(xRightStart);
        } else {
            // Retrocedir (Back): la vista nova entra per l'esquerra i l'actual surt per la dreta
            xLeftStart = -width;
            xLeftEnd = 0;
            xRightStart = 0;
            xRightEnd = width;
            animatedViewLeft = nxtView;
            animatedViewRight = curView;

            curView.translateXProperty().set(xRightStart);
            nxtView.translateXProperty().set(xLeftStart);
        }

        // 3. Executa la transició suau de 0.4 segons
        final double seconds = 0.4;
        Timeline timelineLeft = new Timeline(
            new KeyFrame(Duration.seconds(seconds), new KeyValue(animatedViewLeft.translateXProperty(), xLeftEnd, Interpolator.EASE_BOTH))
        );
        timelineLeft.play();

        Timeline timelineRight = new Timeline(
            new KeyFrame(Duration.seconds(seconds), new KeyValue(animatedViewRight.translateXProperty(), xRightEnd, Interpolator.EASE_BOTH))
        );

        // En acabar l'animació, amaga la pantalla anterior i restaura les coordenades X a 0
        timelineRight.setOnFinished(t -> {
            for (Node n : list) {
                if (!n.getId().equals(viewId)) {
                    n.setVisible(false);
                    n.setManaged(false);
                }
                n.translateXProperty().set(0);
            }
        });
        timelineRight.play();

        parentContainer.requestFocus();
    }
}