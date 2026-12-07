package com.atifstudios.amplifymax.playlist.manage;

import com.atifstudios.amplifymax.playlist.Playlist;
import com.atifstudios.amplifymax.playlist.PlaylistRepository;
import io.github.palexdev.materialfx.controls.MFXButton;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.layout.HBox;
import javafx.scene.layout.HeaderBar;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

import java.util.Objects;

public class PlaylistManageCardController {
    @FXML
    private Label playlistName;

    @FXML
    private HBox playlistManageCard;

    @FXML
    private MFXButton rename, delete;

    private Playlist playlist;
    private SimpleStringProperty PlaylistName;
    private ManagePlaylistDialogController controller;
    private Stage stage;

    public void initialize() {
        PlaylistName = new SimpleStringProperty("Playlist Name");
        playlistName.textProperty().bind(PlaylistName);
    } // ends

    public void setPlaylist(Playlist playlist) {
        this.playlist = playlist;
        PlaylistName.set(playlist.name());
    } // ends

    public void setController(ManagePlaylistDialogController controller) {
        this.controller = controller;
    } // ends

    public void setStage(Stage stage) {
        this.stage = stage;
    } // ends

    public void disableButtons() {
        rename.setDisable(true);
        delete.setDisable(true);
    } // end

    @FXML
    public void handleDeleteButton() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/atifstudios/amplifymax/playlist-resources/manage-playlist/Delete.fxml"));
            VBox root = loader.load();
            DeleteController deleteController = loader.getController();
            Scene scene = new Scene(root);
            Stage deleteStage = new Stage();
            Image icon = new Image(Objects.requireNonNull(getClass().getResourceAsStream("/assets/logo.png")));
            deleteStage.getIcons().add(icon);
            deleteStage.initOwner(stage);
            deleteStage.setScene(scene);
            deleteStage.initModality(Modality.APPLICATION_MODAL);
            deleteStage.initStyle(StageStyle.EXTENDED);
            HeaderBar.setSystemButtonHeight(deleteStage, 0);
            deleteStage.setResizable(false);
            deleteStage.setTitle("Delete Playlist");
            // --- CENTERING LOGIC HERE ---
            deleteStage.setOnShown(event -> {
                if (stage != null) {
                    double centerX = stage.getX() + (stage.getWidth() - deleteStage.getWidth()) / 2;
                    double centerY = stage.getY() + (stage.getHeight() - deleteStage.getHeight()) / 2;
                    deleteStage.setX(centerX);
                    deleteStage.setY(centerY);
                }
            });
            deleteController.setStage(deleteStage);
            deleteController.setController(this);
            deleteStage.showAndWait();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    } // method ends

    @FXML
    public void handleEditButton() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/atifstudios/amplifymax/playlist-resources/manage-playlist/Edit.fxml"));
            VBox root = loader.load();
            EditController editController = loader.getController();
            Scene scene = new Scene(root);
            Stage editStage = new Stage();
            editStage.setScene(scene);
            editStage.initOwner(stage);
            Image icon = new Image(Objects.requireNonNull(getClass().getResourceAsStream("/assets/logo.png")));
            editStage.getIcons().add(icon);
            editStage.setTitle("Edit Playlist");
            editStage.initModality(Modality.APPLICATION_MODAL);
            editStage.initStyle(StageStyle.EXTENDED);
            HeaderBar.setSystemButtonHeight(editStage, 0);
            editStage.setResizable(false);
            // --- CENTERING LOGIC HERE ---
            editStage.setOnShown(event -> {
                if (stage != null) {
                    double centerX = stage.getX() + (stage.getWidth() - editStage.getWidth()) / 2;
                    double centerY = stage.getY() + (stage.getHeight() - editStage.getHeight()) / 2;
                    editStage.setX(centerX);
                    editStage.setY(centerY);
                }
            });
            editController.setController(this);
            editController.setStage(editStage);
            editStage.showAndWait();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    } // method ends

    public void deletePlaylist() {
        PlaylistRepository.deletePlaylist(playlist.id()); // deleting playlist in database
        controller.removePlaylistManageCard(playlistManageCard); // removing playlist caerd
        controller.removePlaylistView(playlist.name()); // removing playlist if selected
    } // method ends

    public void renamePlaylist(String newName) {
        PlaylistRepository.renamePlaylist(playlist.id(), newName);
        PlaylistName.set(newName);
        controller.renamePlaylistLabel(playlist.name(), newName); // changing the playlist label in playlist scene
    } // method ens

} // class ends
