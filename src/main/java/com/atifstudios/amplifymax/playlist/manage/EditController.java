package com.atifstudios.amplifymax.playlist.manage;

import io.github.palexdev.materialfx.controls.MFXTextField;
import javafx.fxml.FXML;
import javafx.stage.Stage;

public class EditController {
    @FXML
    private MFXTextField playlistNameField;

    private PlaylistManageCardController controller;
    private Stage stage;

    public void setController(PlaylistManageCardController controller) {
        this.controller = controller;
    } // ends

    public void setStage(Stage stage) {
        this.stage = stage;
    } // ends

    @FXML
    public void handleRenameButton() {
        String newName = playlistNameField.getText().trim();
        if (!newName.isBlank()) {
            controller.renamePlaylist(newName);
            stage.close();
        } // ends
    } // method ends

    @FXML
    public void handleCancelButton() {
        stage.close();
    } // method ens

} // class ends
