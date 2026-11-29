package ca.qc.bdeb.sim.tp2_a2026;

import javafx.scene.image.Image;
import java.net.URL;

final class Images {

    static Image charger(String nom) {
        URL url = Images.class.getResource("/" + nom);

        if (url == null) {
            throw new IllegalArgumentException("Image introuvable : " + nom);
        }

        return new Image(url.toExternalForm());
    }
}