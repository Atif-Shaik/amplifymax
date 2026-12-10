package com.atifstudios.amplifymax.playlist.edit;

import com.atifstudios.amplifymax.playlist.MetaDataManager;
import com.atifstudios.amplifymax.playlist.MusicCardController;
import com.atifstudios.amplifymax.playlist.PlaylistController;
import io.github.palexdev.materialfx.controls.MFXTextField;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Side;
import javafx.scene.Scene;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.MenuItem;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCombination;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.HeaderBar;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Paint;
import javafx.stage.FileChooser;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import org.controlsfx.control.Notifications;
import org.kordamp.ikonli.javafx.FontIcon;

import java.io.File;
import java.util.Objects;

public class EditMetadataDialogController {
    @FXML
    private ImageView banner, appIcon;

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

        titleField.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
            if (event.getCode() == KeyCode.DOWN) {
                artistField.requestFocus();
                event.consume(); // Prevent inner field from moving caret
            } else if (event.getCode() == KeyCode.UP) {
                albumField.requestFocus();
                event.consume();
            }
        });

        artistField.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
            if (event.getCode() == KeyCode.DOWN) {
                albumField.requestFocus();
                event.consume(); // Prevent inner field from moving caret
            } else if (event.getCode() == KeyCode.UP) {
                titleField.requestFocus();
                event.consume();
            }
        });

        albumField.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
            if (event.getCode() == KeyCode.DOWN) {
                titleField.requestFocus();
                event.consume(); // Prevent inner field from moving caret
            } else if (event.getCode() == KeyCode.UP) {
                artistField.requestFocus();
                event.consume();
            }
        });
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
    public void handleSaveButton() {
        newTitle = titleField.getText().trim();
        newArtist = artistField.getText().trim();
        newAlbum = albumField.getText().trim();

        if (newAlbumArt != null || !newTitle.isBlank() || !newArtist.isBlank() || !newAlbum.isBlank()) {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/atifstudios/amplifymax/playlist-resources/edit-resources/ConfirmationDialog.fxml"));
                VBox root = loader.load();
                ConfirmationDialogController controller = loader.getController();
                Scene scene = new Scene(root);
                Stage confirmationStage = new Stage();
                confirmationStage.setTitle("Save Changes");
                confirmationStage.initOwner(stage);
                confirmationStage.initModality(Modality.APPLICATION_MODAL);
                confirmationStage.initStyle(StageStyle.EXTENDED);
                HeaderBar.setSystemButtonHeight(confirmationStage, 0);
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
