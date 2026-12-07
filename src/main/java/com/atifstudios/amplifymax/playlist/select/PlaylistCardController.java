package com.atifstudios.amplifymax.playlist.select;

import com.atifstudios.amplifymax.playlist.Playlist;
import com.atifstudios.amplifymax.playlist.PlaylistController;
import io.github.palexdev.materialfx.controls.MFXButton;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.stage.Stage;

import java.time.format.DateTimeFormatter;

public class PlaylistCardController {
    @FXML
    private Label playlistName, dateCreated;

    @FXML
    private MFXButton playBtn;

    private PlaylistController playlistController;
    private Playlist playlist;
    private SimpleStringProperty Title, DateTime;
    private Stage stage;

    public void initialize() {
        Title = new SimpleStringProperty("Playlist Name");
        playlistName.textProperty().bind(Title);

        DateTime = new SimpleStringProperty("Created Date");
        dateCreated.textProperty().bind(DateTime);
    } // initialize ends

    public void setPlaylistController(PlaylistController playlistController) {
        this.playlistController = playlistController;
    } // end

    public void setPlaylistDetails(Playlist playlist) {
        this.playlist = playlist;
        Title.set(playlist.name());
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("hh:mm a, dd/MM/yyyy");
        DateTime.set(playlist.createdAt().format(formatter));
    } // end

    public void setStage(Stage stage) {
        this.stage = stage;
    }

    @FXML
    public void handlePlayButton() {
        stage.close();
        playlistController.loadPlaylistInPlaylistViewFromPlaylistCard(playlist);
    } // method ends
} // class ends
