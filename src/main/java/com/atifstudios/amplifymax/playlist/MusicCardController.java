package com.atifstudios.amplifymax.playlist;

import com.atifstudios.amplifymax.playlist.delete.SongDeleteDialogController;
import com.atifstudios.amplifymax.playlist.edit.EditMetadataDialogController;
import com.atifstudios.amplifymax.playlist.edit.SongTagData;
import com.atifstudios.amplifymax.playlist.remove.SongRemoveDialogController;
import io.github.palexdev.materialfx.controls.MFXButton;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Side;
import javafx.scene.Scene;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.Label;
import javafx.scene.control.MenuItem;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.HeaderBar;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import org.kordamp.ikonli.javafx.FontIcon;

import java.io.IOException;
import java.util.Objects;


public class MusicCardController {
    @FXML
    private VBox musicCard;

    @FXML
    private ImageView banner;

    @FXML
    private Label title, artist;

    @FXML
    private MFXButton threeDotBtn;

    private Song song;
    private SimpleStringProperty Title, Artist;
    private PlaylistController playlistController;
    private Stage mainStage;
    private String album;

    public void initialize() {
        Title = new SimpleStringProperty("Song Title");
        title.textProperty().bind(Title);

        Artist = new SimpleStringProperty("Artist Name");
        artist.textProperty().bind(Artist);
    } // initialize ends

    public void setPlaylistController(PlaylistController controller) {
        playlistController = controller;
    } // end

    public Song getSong() {
        return song;
    } // end

    public VBox getMusicCard() {
        return this.musicCard;
    } // end

    public void setSong(Song song) {
        this.song = song;
    } // end

    public void setMainStage(Stage stage) {
        mainStage = stage;
    } // end

    public void setTitle(String title) {
        this.Title.set(title);
    } // end

    public void setArtist(String artist) {
        this.Artist.set(artist);
    } // end

    public void setBanner(Image albumArt) {
        banner.setImage(albumArt);
    } // end

    @FXML
    public void handleMouseClicked(MouseEvent event) {
        if (event.getButton() == MouseButton.PRIMARY) {
            if (playlistController.getActiveMusicCard() != null) {
                playlistController.getActiveMusicCard().getStyleClass().remove("music-card-selected");
                playlistController.getActiveMusicCard().getStyleClass().add("music-card");
            } // end

            musicCard.getStyleClass().add("music-card-selected");
            playlistController.setActiveMusicCard(musicCard);
            playlistController.loadSelectedSong(this);
        }
    } // method ends

    @FXML
    public void handleThreeDotButton() {
        ContextMenu contextMenu = new ContextMenu();
        MenuItem edit = new MenuItem("Edit Metadata");
        FontIcon editIcon = new FontIcon("bi-pencil-square");
        editIcon.setIconSize(20);
        edit.setGraphic(editIcon);
        edit.setOnAction(e -> showEditMetadataDialog());

        MenuItem remove = new MenuItem("Remove Song");
        FontIcon removeIcon = new FontIcon("bi-dash-square");
        removeIcon.setIconSize(20);
        remove.setGraphic(removeIcon);
        remove.setOnAction(e -> showRemoveSongDialog());

        MenuItem delete = new MenuItem("Delete Song");
        FontIcon deleteIcon = new FontIcon("bi-trash");
        deleteIcon.setIconSize(20);
        delete.setGraphic(deleteIcon);
        delete.setOnAction(e -> showDeleteSongDialog());

        contextMenu.getItems().addAll(edit, remove, delete);
        contextMenu.show(threeDotBtn, Side.LEFT, 3, 0);
    } // method ends

    public void createMusicCard(Song song) {
        this.song = song;
        MetaDataManager metaDataManager = new MetaDataManager();
        metaDataManager.loadMetaData(song.filePath());

        Image image = metaDataManager.getAlbumArt();
        banner.setImage(image);

        Title.set(metaDataManager.getTitle());
        Artist.set(metaDataManager.getArtist());
        album = metaDataManager.getAlbum();
    } // method ends

    public void changeCardVisuals(SongTagData songTagData) {
        if (songTagData.albumArt() != null) {
            banner.setImage(songTagData.albumArt());
        }
        if (!songTagData.title().isBlank()) Title.set(songTagData.title());
        if (!songTagData.artist().isBlank()) Artist.set(songTagData.artist());
    } // method ends

    public void showEditMetadataDialog() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/atifstudios/amplifymax/playlist-resources/edit-resources/EditMetadataDialog.fxml"));
            VBox root = loader.load();
            EditMetadataDialogController controller = loader.getController();
            Scene scene = new Scene(root);
            Stage stage = new Stage();
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initStyle(StageStyle.EXTENDED);
            HeaderBar.setSystemButtonHeight(stage, 0);
            stage.setTitle("Edit Song");
            stage.initOwner(mainStage);
            stage.setScene(scene);
            stage.setResizable(false);
            Image icon = new Image(Objects.requireNonNull(getClass().getResourceAsStream("/assets/logo.png")));
            stage.getIcons().add(icon);
            // --- CENTERING LOGIC HERE ---
            stage.setOnShown(event -> {
                if (mainStage != null) {
                    double centerX = mainStage.getX() + (mainStage.getWidth() - stage.getWidth()) / 2;
                    double centerY = mainStage.getY() + (mainStage.getHeight() - stage.getHeight()) / 2;

                    stage.setX(centerX);
                    stage.setY(centerY);
                }
            });
            controller.setSongDetails(banner.getImage(), Title.get(), Artist.get(), album);
            controller.setPlaylistController(playlistController);
            controller.setMusicCardController(this);
            controller.setStage(stage, mainStage);
            controller.setSongPath(song.filePath());
            stage.showAndWait();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    } // method ends

    public void showRemoveSongDialog() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/atifstudios/amplifymax/playlist-resources/remove-song/SongRemoveDialog.fxml"));
            VBox root = loader.load();
            SongRemoveDialogController songRemoveDialogController = loader.getController();
            Scene scene = new Scene(root);
            Stage stage = new Stage();
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initStyle(StageStyle.EXTENDED);
            HeaderBar.setSystemButtonHeight(stage, 0);
            stage.setTitle("Remove Song");
            stage.initOwner(mainStage);
            stage.setScene(scene);
            stage.setResizable(false);
            Image icon = new Image(Objects.requireNonNull(getClass().getResourceAsStream("/assets/logo.png")));
            stage.getIcons().add(icon);
            // --- CENTERING LOGIC HERE ---
            stage.setOnShown(event -> {
                if (mainStage != null) {
                    double centerX = mainStage.getX() + (mainStage.getWidth() - stage.getWidth()) / 2;
                    double centerY = mainStage.getY() + (mainStage.getHeight() - stage.getHeight()) / 2;

                    stage.setX(centerX);
                    stage.setY(centerY);
                }
            });
            songRemoveDialogController.setController(this);
            songRemoveDialogController.setStage(stage);
            stage.show();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    } // method ends

    public void showDeleteSongDialog() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/atifstudios/amplifymax/playlist-resources/delete-song/SongDeleteDialog.fxml"));
            VBox root = loader.load();
            SongDeleteDialogController songDeleteDialogController = loader.getController();
            Scene scene = new Scene(root);
            Stage stage = new Stage();
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initStyle(StageStyle.EXTENDED);
            HeaderBar.setSystemButtonHeight(stage, 0);
            stage.setTitle("Delete Song");
            stage.initOwner(mainStage);
            stage.setScene(scene);
            stage.setResizable(false);
            Image icon = new Image(Objects.requireNonNull(getClass().getResourceAsStream("/assets/logo.png")));
            stage.getIcons().add(icon);
            // --- CENTERING LOGIC HERE ---
            stage.setOnShown(event -> {
                if (mainStage != null) {
                    double centerX = mainStage.getX() + (mainStage.getWidth() - stage.getWidth()) / 2;
                    double centerY = mainStage.getY() + (mainStage.getHeight() - stage.getHeight()) / 2;

                    stage.setX(centerX);
                    stage.setY(centerY);
                }
            });
            songDeleteDialogController.setController(this);
            songDeleteDialogController.setStage(stage);
            stage.show();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    } // method ends

    public void removeSong() {
        playlistController.removeSongFromPlaylist(this);
    } // end

    public void deleteSong() {
        playlistController.deleteSong(this);
    } // end

} // class ends
