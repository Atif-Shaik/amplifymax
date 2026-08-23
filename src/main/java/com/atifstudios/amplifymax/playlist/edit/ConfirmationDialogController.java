package com.atifstudios.amplifymax.playlist.edit;

import javafx.fxml.FXML;
import javafx.stage.Stage;

public class ConfirmationDialogController {
    private EditMetadataDialogController controller;
    private Stage stage;

    public void setController(EditMetadataDialogController controller) {
        this.controller = controller;
    } // end

    public void setStage(Stage stage) {
        this.stage = stage;
    } // end

    @FXML
    public void handleSaveButton() {
        stage.close();
        controller.saveChanges();
    } // end

    @FXML
    public void handleCancelButton() {
       stage.close();
    } // end
} // class ends
