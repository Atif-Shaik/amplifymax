package com.atifstudios.amplifymax.playlist.select;

import com.atifstudios.amplifymax.playlist.Playlist;
import com.atifstudios.amplifymax.playlist.PlaylistController;
import com.atifstudios.amplifymax.playlist.PlaylistRepository;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.List;

public class SelectPlaylistDialogController {
    @FXML
    private ScrollPane playlistScrollPane;

    @FXML
    private VBox playlistContent;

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
} // class ends
