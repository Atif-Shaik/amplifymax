package com.atifstudios.amplifymax.playlist.manage;

import com.atifstudios.amplifymax.playlist.Playlist;
import com.atifstudios.amplifymax.playlist.PlaylistController;
import com.atifstudios.amplifymax.playlist.PlaylistRepository;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Side;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.MenuItem;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCombination;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Paint;
import javafx.stage.Stage;
import org.kordamp.ikonli.javafx.FontIcon;

import java.util.List;

public class ManagePlaylistDialogController {
    @FXML
    private VBox playlistContent;

    @FXML
    private ImageView appIcon;

    private Stage stage;
    private List<Playlist> playlists;
    private PlaylistController playlistController;

    public void initialize() {
        playlists = PlaylistRepository.getAllPlaylists();
    } // initialize ends

    public void setStage(Stage stage) {
        this.stage = stage;
    }// end

    public void setPlaylistController(PlaylistController playlistController) {
        this.playlistController = playlistController;
    } // ends

    @FXML
    public void handleCloseButton() {
        stage.close();
    } // method ends

    public void loadPlaylistInView() {
        playlists.forEach(this::loadPlaylistCards); //
        // loop
    } // method ends

    public void loadPlaylistCards(Playlist playlist) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/atifstudios/amplifymax/playlist-resources/manage-playlist/PlaylistManageCard.fxml"));
            HBox root = loader.load();
            PlaylistManageCardController controller = loader.getController();
            controller.setPlaylist(playlist);
            controller.setController(this);
            controller.setStage(this.stage);

            if (playlist.id() == 1) controller.disableButtons();

            playlistContent.getChildren().add(root);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    } // method ends

    public void removePlaylistManageCard(HBox playlistManageCard) {
        playlistContent.getChildren().remove(playlistManageCard);
    } // end

    public void removePlaylistView(String playlistName) {
        String playingPlaylist = playlistController.getPlayingPlaylist();
        if (playingPlaylist.equals(playlistName)) playlistController.removeSelectedPlaylist();
    } // method ends

    public void renamePlaylistLabel(String playlistName, String newPlaylistName) {
        String playingPlaylist = playlistController.getPlayingPlaylist();
        if (playingPlaylist.equals(playlistName)) playlistController.setPlaylistLabel(newPlaylistName);
    } // ends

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
