package com.atifstudios.amplifymax.titlebar;

import javafx.fxml.FXML;
import javafx.stage.Stage;

public class SystemMenuController {
    private Stage stage;

    public void setStage(Stage stage) {
        this.stage = stage;
    } // end

    @FXML
    public void handleRestore() {
        stage.setMaximized(false);
    } // method ends

    @FXML
    public void handleMinimize() {
        stage.setIconified(true);
    } // method ends

    @FXML
    public void handleMaximize() {
        stage.setMaximized(true);
    } // method ends

    public void handleExit() {
        stage.close();
    } // method ends

} // class ends
