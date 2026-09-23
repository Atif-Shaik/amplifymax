package com.atifstudios.amplifymax.titlebar;

import javafx.animation.FadeTransition;
import javafx.animation.ParallelTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.TranslateTransition;
import javafx.stage.Stage;
import javafx.util.Duration;

public interface Minimize {

    static void customMinimizeAnimation(Stage mainStage) {
        ParallelTransition pt = getParallelTransition(mainStage);

        pt.setOnFinished( event -> {
            // Reset the scales for when the user restores the window
            mainStage.getScene().getRoot().setOpacity(1);
            mainStage.getScene().getRoot().setScaleX(1);
            mainStage.getScene().getRoot().setScaleY(1);

            mainStage.getScene().getRoot().setTranslateY(0);
            mainStage.getScene().getRoot().setScaleX(1.0);

            mainStage.setIconified(true);
        });
        pt.play();
    } // method ends

    private static ParallelTransition getParallelTransition(Stage mainStage) {
        ScaleTransition scale = new ScaleTransition(Duration.millis(200), mainStage.getScene().getRoot());
        scale.setToX(0.6);
        scale.setToY(0.6);

        TranslateTransition slide = new TranslateTransition(Duration.millis(200), mainStage.getScene().getRoot());
        slide.setToY(mainStage.getHeight() * 0.4);

        FadeTransition fade = new FadeTransition(Duration.millis(180), mainStage.getScene().getRoot());
        fade.setToValue(0.0);

        return new ParallelTransition(scale, slide, fade);
    } // method ends

} // class ends
