package com.atifstudios.amplifymax.playlist.manage;

import javafx.fxml.FXML;
import javafx.stage.Stage;

public class DeleteController {
    private Stage stage;
    private PlaylistManageCardController controller;

    public void setStage(Stage stage) {
        this.stage = stage;
    } // end

    public void setController(PlaylistManageCardController controller) {
        this.controller = controller;
    } // ends

    @FXML
    public void handleDeleteButton() {
        controller.deletePlaylist(); // deleting playlist
        stage.close();
    } // method ends

    @FXML
    public void handleCancelButton() {
        stage.close();
    } // method ends

} // class ends
