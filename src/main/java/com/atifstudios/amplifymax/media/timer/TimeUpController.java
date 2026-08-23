package com.atifstudios.amplifymax.media.timer;

import javafx.fxml.FXML;
import javafx.stage.Stage;

public class TimeUpController {
    private Stage stage;

    public void setStage(Stage stage) {
        this.stage = stage;
    } // end

    @FXML
    public void handleOkButton() {
        stage.close();
    } // end

} // class ends
