package com.atifstudios.amplifymax.playlist.select;

import com.atifstudios.amplifymax.playlist.Playlist;
import com.atifstudios.amplifymax.playlist.PlaylistController;
import com.atifstudios.amplifymax.playlist.PlaylistRepository;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Side;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.MenuItem;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCombination;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Paint;
import javafx.stage.Stage;
import org.kordamp.ikonli.javafx.FontIcon;

import java.util.List;

public class SelectPlaylistDialogController {
    @FXML
    private VBox playlistContent;

    @FXML
    private ImageView appIcon;

    private PlaylistController playlistController;
    private List<Playlist> playlists;
    private Stage dialogStage;

    public void initialize() {
        playlists = PlaylistRepository.getAllPlaylists();
    } // initialize ends

    public void setPlaylistController(PlaylistController playlistController) {
        this.playlistController = playlistController;
    }

    public void setDialogStage(Stage dialogStage) {
        this.dialogStage = dialogStage;
    }

    public void loadPlaylistCards() {
        if (!playlists.isEmpty()) {
            playlists.forEach(this::createPlaylistCard);
        }
    } // methode ends

    private void createPlaylistCard(Playlist playlist) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/atifstudios/amplifymax/playlist-resources/select-playlist/PlaylistCard.fxml"));
            HBox playlistCard = loader.load();
            PlaylistCardController controller = loader.getController();
            controller.setPlaylistController(playlistController);
            controller.setPlaylistDetails(playlist);
            controller.setStage(dialogStage);
            playlistContent.getChildren().add(playlistCard);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    } // method ends

    @FXML
    public void handleCloseButton() {
        dialogStage.close();
    } // end

    @FXML
    public void handleExitButton() {
        dialogStage.close();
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

        closeMenuItem.setOnAction(e -> dialogStage.close());
        systemExitMenu.getItems().addAll(closeMenuItem);

        systemExitMenu.setStyle("-fx-background-color: #0F172A; -fx-border-color: #444; -fx-border-width: 2px; -fx-selection-bar: #003333; -fx-selection-bar-text: #ffffff;");

        systemExitMenu.show(appIcon, Side.BOTTOM, 0, 4);
    } // method ends

} // class ends
