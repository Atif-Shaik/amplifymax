package com.atifstudios.amplifymax.playlist.edit;

import javafx.fxml.FXML;
import javafx.geometry.Side;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.MenuItem;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCombination;
import javafx.scene.paint.Paint;
import javafx.stage.Stage;
import org.kordamp.ikonli.javafx.FontIcon;

public class ConfirmationDialogController {
    @FXML
    private ImageView appIcon;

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

    @FXML
    public void handleExitButton() {
        stage.close();
    } // end

    @FXML
    public void handleSystemExitButton() {
        ContextMenu systemExitMenu = new ContextMenu();
        MenuItem closeMenuItem = new MenuItem("Close");
        FontIcon closeIcon = new FontIcon("mdi-window-close");
        closeIcon.setIconSize(15);
        closeIcon.setIconColor(Paint.valueOf("#fff"));
        closeMenuItem.setGraphic(closeIcon);
        closeMenuItem.setAccelerator(KeyCombination.valueOf("Alt+F4"));

        closeMenuItem.setOnAction(e -> stage.close());
        systemExitMenu.getItems().addAll(closeMenuItem);

        systemExitMenu.setStyle("-fx-background-color: #0F172A; -fx-border-color: #444; -fx-border-width: 2px; -fx-selection-bar: #003333; -fx-selection-bar-text: #ffffff;");

        systemExitMenu.show(appIcon, Side.BOTTOM, 0, 4);
    } // method ends

} // class ends
