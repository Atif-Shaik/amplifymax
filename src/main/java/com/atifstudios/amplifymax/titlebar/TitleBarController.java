package com.atifstudios.amplifymax.titlebar;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Side;
import javafx.scene.control.ContextMenu;
import javafx.scene.image.ImageView;
import javafx.stage.Stage;

import java.io.IOException;

public class TitleBarController {
    @FXML
    private ImageView appIcon;

    private Stage mainStage;

    public void setStage(Stage mainStage) {
        this.mainStage = mainStage;
    } // method ends

    @FXML
    public void handleSystemMenuButton() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/atifstudios/amplifymax/titlebar-resources/SystemMenu.fxml"));
            ContextMenu systemMenu = loader.load();
            SystemMenuController controller = loader.getController();
            controller.setStage(mainStage);

            systemMenu.show(appIcon, Side.BOTTOM, 0, 4);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    } // method ends

} // class ends
