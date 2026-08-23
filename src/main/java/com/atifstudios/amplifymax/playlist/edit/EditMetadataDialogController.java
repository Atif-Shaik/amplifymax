package com.atifstudios.amplifymax.playlist.edit;

import com.atifstudios.amplifymax.media.MediaLoader;
import com.atifstudios.amplifymax.playlist.MetaDataManager;
import com.atifstudios.amplifymax.playlist.MusicCardController;
import com.atifstudios.amplifymax.playlist.PlaylistController;
import io.github.palexdev.materialfx.controls.MFXTextField;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.stage.FileChooser;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.controlsfx.control.Notifications;

import java.io.File;
import java.util.Objects;

public class EditMetadataDialogController {
    @FXML
    private ImageView banner;

    @FXML
    private MFXTextField titleField, artistField, albumField;

    private PlaylistController playlistController;
    private MusicCardController musicCardController;
    private Stage stage, mainStage;
    private String songPath, newTitle, newArtist, newAlbum;
    private Image newAlbumArt;
    private FileChooser fileOpener;
    private File imageFile;

    public void initialize() {
        fileOpener = new FileChooser();
        fileOpener.setTitle("Select an image file");
        fileOpener.getExtensionFilters().addAll(new FileChooser.ExtensionFilter("Images", "*.png", "*.jpg", "*.jpeg"));
    } // initialize ends

    public void setPlaylistController(PlaylistController playlistController) {
        this.playlistController = playlistController;
    } // end

    public void setMusicCardController(MusicCardController controller) {
        musicCardController = controller;
    } // ends

    public void setStage(Stage stage, Stage mainStage) {
        this.stage = stage;
        this.mainStage = mainStage;
    } // ends

    public void setSongPath(String songPath) {
        this.songPath = songPath;
    } // end

    @FXML
    public void handleCancelButton() {
        stage.close();
    } // method ends

    @FXML
    public void handleSaveButton() {
        newTitle = titleField.getText().trim();
        newArtist = artistField.getText().trim();
        newAlbum = albumField.getText().trim();

        if (newAlbumArt != null || !newTitle.isBlank() || !newArtist.isBlank() || !newAlbum.isBlank()) {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/atifstudios/amplifymax/playlist-resources/edit-resources/ConfirmationDialog.fxml"));
                HBox root = loader.load();
                ConfirmationDialogController controller = loader.getController();
                Scene scene = new Scene(root);
                Stage confirmationStage = new Stage();
                confirmationStage.setTitle("Save Changes");
                confirmationStage.initOwner(stage);
                confirmationStage.initModality(Modality.APPLICATION_MODAL);
                confirmationStage.setResizable(false);
                confirmationStage.setScene(scene);
                Image icon = new Image(Objects.requireNonNull(getClass().getResourceAsStream("/assets/logo.png")));
                confirmationStage.getIcons().add(icon);
                // --- CENTERING LOGIC HERE ---
                confirmationStage.setOnShown(event -> {
                    if (stage != null) {
                        double centerX = stage.getX() + (stage.getWidth() - confirmationStage.getWidth()) / 2;
                        double centerY = stage.getY() + (stage.getHeight() - confirmationStage.getHeight()) / 2;

                        confirmationStage.setX(centerX);
                        confirmationStage.setY(centerY);
                    }
                });
                controller.setController(this);
                controller.setStage(confirmationStage);
                confirmationStage.showAndWait();
            } catch (Exception e) {
                throw new RuntimeException(e);
            }

        } // end
    } // method ends

    @FXML
    public void handleAlbumArtButton() {
        imageFile = fileOpener.showOpenDialog(mainStage);

        if (imageFile != null) {
            String filePath = imageFile.toURI().toString();
            newAlbumArt = new Image(filePath);
            banner.setImage(newAlbumArt);
        } // ends
    } // method ends

    public void setSongDetails(Image image, String title, String artist, String albun) {
        banner.setImage(image);
        titleField.setPromptText(title);
        artistField.setPromptText(artist);
        albumField.setPromptText(albun);
    } // method ends

    public void saveChanges() {
        SongTagData songTagData = new SongTagData(newAlbumArt, newTitle, newArtist, newAlbum, songPath, imageFile);
        MetaDataManager metaDataManager = new MetaDataManager();
        boolean result = metaDataManager.editAudioTags(songTagData);

        if (result) {
            playlistController.updateUIFromMetadataEditor(songTagData);
            musicCardController.changeCardVisuals(songTagData);
            Notifications.create()
                    .owner(mainStage)
                    .title("Changes Saved")
                    .text("Your audio file has been updated.")
                    .showInformation();
        } else {
            Notifications.create()
                    .owner(mainStage)
                    .title("Save Failed")
                    .text("Unable to write tags to this file.")
                    .showError();
        }
        stage.close();
    } // method ends

} // class ends
