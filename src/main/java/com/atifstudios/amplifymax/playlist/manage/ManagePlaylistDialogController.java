package com.atifstudios.amplifymax.playlist.manage;

import com.atifstudios.amplifymax.playlist.Playlist;
import com.atifstudios.amplifymax.playlist.PlaylistController;
import com.atifstudios.amplifymax.playlist.PlaylistRepository;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.List;

public class ManagePlaylistDialogController {
    @FXML
    private VBox playlistContent;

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

} // class ends
