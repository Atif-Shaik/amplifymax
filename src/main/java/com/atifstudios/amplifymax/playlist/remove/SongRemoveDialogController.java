package com.atifstudios.amplifymax.playlist.remove;

import com.atifstudios.amplifymax.playlist.MusicCardController;
import javafx.fxml.FXML;
import javafx.stage.Stage;

public class SongRemoveDialogController {
    private MusicCardController controller;
    private Stage stage;

    public void setController(MusicCardController controller) {
        this.controller = controller;
    } // end

    public void setStage(Stage stage) {
        this.stage = stage;
    } // end

    @FXML
    public void handleRemoveButton() {
        controller.removeSong();
        stage.close();
    } // end

    @FXML
    public void handleCancelButton() {
        stage.close();
    } // end
} // class ends
