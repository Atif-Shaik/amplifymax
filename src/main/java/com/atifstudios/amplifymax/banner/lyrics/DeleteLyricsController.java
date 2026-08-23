package com.atifstudios.amplifymax.banner.lyrics;

import com.atifstudios.amplifymax.banner.BannerViewController;
import javafx.fxml.FXML;
import javafx.stage.Stage;

public class DeleteLyricsController {
    private BannerViewController controller;
    private Stage stage;

    public void setController(BannerViewController controller) {
        this.controller = controller;
    }

    public void setStage(Stage stage) {
        this.stage = stage;
    }

    @FXML
    public void handleDeleteButton() {
        controller.deleteLyrics();
        stage.close();
    } // end

    @FXML
    public void handleCancelButton() {
        stage.close();
    } // end
} // class ends
