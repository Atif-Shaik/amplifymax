package com.atifstudios.amplifymax.playlist.create;

import com.atifstudios.amplifymax.playlist.PlaylistRepository;
import io.github.palexdev.materialfx.controls.MFXTextField;
import javafx.fxml.FXML;
import javafx.geometry.Side;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.MenuItem;
import javafx.scene.control.TextFormatter;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCombination;
import javafx.scene.input.KeyEvent;
import javafx.scene.paint.Paint;
import javafx.stage.Stage;
import org.kordamp.ikonli.javafx.FontIcon;

public class CreatePlaylistDialogController {
    @FXML
    private MFXTextField playlistField;

    @FXML
    private ImageView appIcon;

    private Stage stage;
    private final int LENGTH = 50;

    public void initialize() {
        playlistField.setTextLimit(LENGTH);
        var classes = playlistField.getStyleClass();

        playlistField.textProperty().addListener((observable, oldValue, newValue) -> {

            if(newValue.length() == LENGTH) {
                if(classes.contains("text-area")) {
                    classes.remove("text-area");
                    classes.add("text-area-long");

                    playlistField.setFloatingText("Too Long Playlist Name");
                }
            } else if(newValue.length() < LENGTH) {
                if(classes.contains("text-area-long")) {
                    classes.remove("text-area-long");
                    classes.add("text-area");

                    playlistField.setFloatingText("Playlist Name");
                }
            }
        });

    } // initialize ends

    public void setStage(Stage stage) {
        this.stage = stage;
    } // end

    @FXML
    public void handleCreateButton() {
        String playlist = playlistField.getText().trim();
        if (!playlist.isBlank()) {
            Stage mainStage = (Stage) stage.getOwner();

            PlaylistRepository.addPlaylist(playlist, mainStage);
            stage.close();
        } // end
    } // method ends

    @FXML
    public void handleCancelButton() {
        stage.close();
    } // method ends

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

    @FXML
    public void handleEnterButton(KeyEvent event) {
        if (event.getCode() == KeyCode.ENTER) {
            handleCreateButton();
        } // end
    } // method ends

} // class ends
