package com.atifstudios.amplifymax.playlist.delete;

import com.atifstudios.amplifymax.playlist.MusicCardController;
import javafx.fxml.FXML;
import javafx.stage.Stage;

public class SongDeleteDialogController {
    private MusicCardController controller;
    private Stage stage;

    public void setController(MusicCardController controller) {
        this.controller = controller;
    } // end

    public void setStage(Stage stage) {
        this.stage = stage;
    } // end

    @FXML
    public void handleDeleteButton() {
        controller.deleteSong();
        stage.close();
    } // end

    @FXML
    public void handleCancelButton() {
        stage.close();
    } // end

} // class ends
