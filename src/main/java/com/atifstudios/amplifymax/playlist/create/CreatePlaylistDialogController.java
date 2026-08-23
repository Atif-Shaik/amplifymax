package com.atifstudios.amplifymax.playlist.create;

import com.atifstudios.amplifymax.playlist.PlaylistRepository;
import io.github.palexdev.materialfx.controls.MFXTextField;
import javafx.fxml.FXML;
import javafx.stage.Stage;

public class CreatePlaylistDialogController {
    @FXML
    private MFXTextField playlistField;

    private Stage stage;

    public void initialize() {

    } // initialize ends

    public void setStage(Stage stage) {
        this.stage = stage;
    } // end

    @FXML
    public void handleCreateButton() {
        String playlist = playlistField.getText().trim();
        if (!playlist.isBlank()) {
            PlaylistRepository.addPlaylist(playlist);
            stage.close();
        } // end
    } // method ends

    @FXML
    public void handleCancelButton() {
        stage.close();
    } // method ends

} // class ends
