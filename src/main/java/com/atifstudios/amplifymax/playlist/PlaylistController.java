package com.atifstudios.amplifymax.playlist;

import com.atifstudios.amplifymax.banner.BannerViewController;
import com.atifstudios.amplifymax.media.MediaController;
import com.atifstudios.amplifymax.playlist.create.CreatePlaylistDialogController;
import com.atifstudios.amplifymax.playlist.edit.SongTagData;
import com.atifstudios.amplifymax.playlist.help.HelpCenterController;
import com.atifstudios.amplifymax.playlist.manage.ManagePlaylistDialogController;
import com.atifstudios.amplifymax.playlist.select.SelectPlaylistDialogController;
import io.github.palexdev.materialfx.controls.MFXButton;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.stage.FileChooser;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import org.controlsfx.control.Notifications;
import org.kordamp.ikonli.javafx.FontIcon;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ThreadLocalRandom;

public class PlaylistController {
    @FXML
    private BorderPane playlistPane;

    @FXML
    private Button playPauseBtn;

    @FXML
    private MFXButton addSongInPlaylistBtn;

    @FXML
    private VBox playlistView;

    @FXML
    private ScrollPane playlistScroll;

    @FXML
    private FlowPane playlistSelectionArea;

    @FXML
    private ImageView banner;

    @FXML
    private Label titleLabel, artistLabel, playlistLabel;

    @FXML
    private HBox titleContainer;

    private BorderPane homePane;
    private Stage mainStage;
    private HBox bannerPane;
    private VBox mediaPane;
    private SimpleStringProperty Title, Artist, Playlist;
    private MediaController mediaController;
    private BannerViewController bannerViewController;
    private MusicCardController activeMusicCardController;
    private boolean isMusicLoaded = false, isPlaying = false, isPlaylistSelected = false;
    private VBox activeMusicCard = null;
    private FontIcon play, pause;
    private FileChooser folderOpener;
    private List<VBox> musicCards;
    private List<MusicCardController> cardControllers;
    private String playingPlaylist = "None";
    private Integer currentPlaylistIndex = 0;
    private List<Song> songs;
    private Song loadedSong;
    private Playlist playlist;
    private final String likedList = "Liked Songs";

    public void initialize() {
        Title = new SimpleStringProperty("Ready to Amplify?");
        titleLabel.textProperty().bind(Title);
        Artist = new SimpleStringProperty("Select a track to begin");
        artistLabel.textProperty().bind(Artist);
        Playlist = new SimpleStringProperty("Select a playlist to begin");
        playlistLabel.textProperty().bind(Playlist);

        play = new FontIcon("ci-play-filled");
        play.setIconSize(35);
        play.setIconColor(Color.web("#020617"));

        pause = new FontIcon("ci-pause-outline-filled");
        pause.setIconSize(35);
        pause.setIconColor(Color.web("#020617"));

        folderOpener = new FileChooser();
        folderOpener.setTitle("Select an audio file");
        folderOpener.getExtensionFilters().addAll(new FileChooser.ExtensionFilter("Audio Files","*.mp3", "*.wav", "*.m4a", "*.aif", "*.aiff"));

        // binding
        playlistScroll.prefHeightProperty().bind(playlistView.heightProperty().multiply(0.81));
        playlistLabel.prefWidthProperty().bind(titleContainer.widthProperty());

        playlistSelectionArea.setHgap(10);
        playlistSelectionArea.setVgap(10);

        musicCards = new ArrayList<>();
        cardControllers = new ArrayList<>();

        for (int i = 0; i < 12; i++) {
            VBox dummyCard = createDummyCards();
            playlistSelectionArea.getChildren().add(dummyCard);
        }
        addSongInPlaylistBtn.setDisable(true); // disabling add song button
        addSongInPlaylistBtn.setTooltip(new Tooltip("Add song"));
    } // initialize ends

    public void setViewPaneAndBindProperties(BorderPane homePane, HBox bannerPane, VBox mediaPane) {
        this.homePane = homePane;
        this.bannerPane = bannerPane;
        this.mediaPane = mediaPane;
        playlistPane.prefWidthProperty().bind(homePane.widthProperty());
        playlistPane.prefHeightProperty().bind(homePane.heightProperty().subtract(35));
    } // method ends

    public void setMediaController(MediaController mediaController) {
        this.mediaController = mediaController;
    } // end

    public void setBannerViewController(BannerViewController bannerViewController) {
        this.bannerViewController = bannerViewController;
    } // end

    public void setMainStage(Stage mainStage) {
        this.mainStage = mainStage;
    } // end

    public void setTitleLabel(String title) {
        this.Title.set(title);
    } // end

    public void setArtistLabel(String artist) {
        this.Artist.set(artist);
    } // end

    public void setBanner(Image banner) {
        this.banner.setImage(banner);
    } // ends

    public void setMusicLoaded(boolean isMusicLoaded) {
        this.isMusicLoaded = isMusicLoaded;
    } // ends

    public void setPlaying(boolean isPlaying) {
        this.isPlaying = isPlaying;
    } // ends

    public void setPlaylistLabel(String newName) {
        this.Playlist.set(newName);
    } // ends

    public void setSong(Song song) {
        loadedSong = song;
    } // end

    public String getPlayingPlaylist() {
        return this.playingPlaylist;
    } // ends

    public boolean getPlaylistSelected() {
        return isPlaylistSelected;
    } // ends

    public int getPlaylistSize() {
        return songs.size();
    } // ends

    public List<Song> getSongs() {
        return songs;
    } // end

    public List<MusicCardController> getCardControllers() {
        return cardControllers;
    } // end

    public void setActiveMusicCard(VBox activeMusicCard) {
        this.activeMusicCard = activeMusicCard;
    } // end

    public VBox getActiveMusicCard() {
        return this.activeMusicCard;
    } // end

    @FXML
    public void handleHomeButton() {
        // remove playlist pane
        homePane.setCenter(null);

        // switching back to home scene
        homePane.setCenter(bannerPane);
        homePane.setBottom(mediaPane);
    } // method ends

    @FXML
    public void handlePlayAndPauseButton() {
        if (isMusicLoaded) {
            mediaController.handlePlayAndPause();
        } // if ends
    } // method ends

    @FXML
    public void handleForwardButton() {
        if (isPlaylistSelected) {
            if (musicCards.size() > 1) {
                int size = musicCards.size() - 1;
                if (currentPlaylistIndex == size) {
                    currentPlaylistIndex = 0;
                    iterateOnPlaylist(currentPlaylistIndex);
                } else {
                    iterateOnPlaylist(++currentPlaylistIndex);
                }
            }
        } // outer if ends
    } // method ends

    @FXML
    public void handleBackwardButton() {
        if (isPlaylistSelected) {
            if (musicCards.size() > 1) {
                if (currentPlaylistIndex == 0) {
                    currentPlaylistIndex = musicCards.size() - 1;
                    iterateOnPlaylist(currentPlaylistIndex);
                } else {
                    iterateOnPlaylist(--currentPlaylistIndex);
                }
            }
        } // outer if ends
    } // method ends

    @FXML
    public void handleCreatePlaylistButton() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/atifstudios/amplifymax/playlist-resources/create-playlist/CreatePlaylistDialog.fxml"));
            VBox root = loader.load();
            CreatePlaylistDialogController controller = loader.getController();
            Scene scene = new Scene(root);
            Stage stage = new Stage();
            stage.setTitle("Create Playlist");
            stage.initOwner(mainStage);
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initStyle(StageStyle.EXTENDED);
            HeaderBar.setSystemButtonHeight(stage, 0);
            stage.setResizable(false);
            Image icon = new Image(Objects.requireNonNull(getClass().getResourceAsStream("/assets/logo.png")));
            stage.getIcons().add(icon);
            stage.setScene(scene);
            controller.setStage(stage);
            // --- CENTERING LOGIC HERE ---
            stage.setOnShown(event -> {
                if (mainStage != null) {
                    double centerX = mainStage.getX() + (mainStage.getWidth() - stage.getWidth()) / 2;
                    double centerY = mainStage.getY() + (mainStage.getHeight() - stage.getHeight()) / 2;

                    stage.setX(centerX);
                    stage.setY(centerY);
                }
            });
            stage.showAndWait();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    } // method ends

    @FXML
    public void handleAddSongButton() {
        if (isPlaylistSelected) {
            File selectedFile = folderOpener.showOpenDialog(mainStage);
            if (selectedFile != null) {
                String userHome = System.getProperty("user.home");
                File appDataDir = new File(userHome, "AppData/Local/AtifStudios/AmplifyMax/Music");
                File songPath = new File(appDataDir, selectedFile.getName());
                String filePath = songPath.toString();

                if (!songPath.exists()) {
                    Path sourcesPath = selectedFile.toPath();
                    Path targetPath = songPath.toPath();
                    try {
                        Files.copy(sourcesPath, targetPath, StandardCopyOption.REPLACE_EXISTING);
                    } catch (IOException e) {
                        Notifications.create()
                                .owner(mainStage)
                                .title("Failed to add song")
                                .text("Please try again or report the issue if persists!")
                                .showError();
                        return;
                    }
                    PlaylistRepository.addSong(filePath); // saving song path in table
                } // if ends
                Song song = PlaylistRepository.getSong(filePath);
                assert song != null;
                boolean result = PlaylistRepository.addSongToPlaylist(playlist.id(), song.id(), mainStage); // saving song in playlist
                if (result) { // this if handles weather to add music card or not
                    VBox musicCard = loadMusicCard(song);
                    playlistSelectionArea.getChildren().add(musicCard);
                    songs.add(song);
                }
            } // if of selection ends
        }
    } // method ends

    @FXML
    public void handleSelectPlaylistButton() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/atifstudios/amplifymax/playlist-resources/select-playlist/SelectPlaylistDialog.fxml"));
            VBox root = loader.load();
            SelectPlaylistDialogController controller = loader.getController();
            controller.setPlaylistController(this);

            Scene scene = new Scene(root);
            Stage stage = new Stage();
            stage.setTitle("Playlists");
            stage.initOwner(mainStage);
            stage.setResizable(false);
            Image icon = new Image(Objects.requireNonNull(getClass().getResourceAsStream("/assets/logo.png")));
            stage.getIcons().add(icon);
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initStyle(StageStyle.EXTENDED);
            HeaderBar.setSystemButtonHeight(stage, 0);
            stage.setScene(scene);
            // --- CENTERING LOGIC HERE ---
            stage.setOnShown(event -> {
                if (mainStage != null) {
                    double centerX = mainStage.getX() + (mainStage.getWidth() - stage.getWidth()) / 2;
                    double centerY = mainStage.getY() + (mainStage.getHeight() - stage.getHeight()) / 2;

                    stage.setX(centerX);
                    stage.setY(centerY);
                }
            });
            controller.setDialogStage(stage);
            controller.loadPlaylistCards();
            stage.showAndWait();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    } // method ends

    @FXML
    public void handleManagePlaylistButton() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/atifstudios/amplifymax/playlist-resources/manage-playlist/ManagePlaylistDialog.fxml"));
            VBox root = loader.load();
            ManagePlaylistDialogController controller = loader.getController();
            Scene scene = new Scene(root);
            Stage stage = new Stage();
            stage.setTitle("Manage Playlist");
            stage.setResizable(false);
            Image icon = new Image(Objects.requireNonNull(getClass().getResourceAsStream("/assets/logo.png")));
            stage.getIcons().add(icon);
            stage.initOwner(mainStage);
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initStyle(StageStyle.EXTENDED);
            HeaderBar.setSystemButtonHeight(stage, 0);
            stage.setScene(scene);
            // --- CENTERING LOGIC HERE ---
            stage.setOnShown(event -> {
                if (mainStage != null) {
                    double centerX = mainStage.getX() + (mainStage.getWidth() - stage.getWidth()) / 2;
                    double centerY = mainStage.getY() + (mainStage.getHeight() - stage.getHeight()) / 2;

                    stage.setX(centerX);
                    stage.setY(centerY);
                }
            });
            controller.setStage(stage);
            controller.setPlaylistController(this);
            controller.loadPlaylistInView(); // this line will load all playlist cards
            stage.showAndWait();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    } // method ends

    @FXML
    public void handleHelpButton() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/atifstudios/amplifymax/playlist-resources/help/HelpCenter.fxml"));
            VBox root = loader.load();
            HelpCenterController helpCenterController = loader.getController();

            Scene scene = new Scene(root);
            Stage stage = new Stage();
            stage.setScene(scene);
            stage.setTitle("Help Center");
            stage.setResizable(false);
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initStyle(StageStyle.EXTENDED);
            HeaderBar.setSystemButtonHeight(stage, 0);
            stage.initOwner(mainStage);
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
            helpCenterController.setMainStage(mainStage);
            helpCenterController.setStage(stage);
            stage.showAndWait();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    } // method ends

    public void loadPlaylistInPlaylistViewFromPlaylistCard(Playlist playlist) {
        if (!playingPlaylist.equals(playlist.name())) {
            // clear previous music cards
            playlistSelectionArea.getChildren().clear();
            musicCards.clear();
            cardControllers.clear();
            activeMusicCard = null;
            activeMusicCardController = null;
            playingPlaylist = playlist.name();
            Playlist.set(playlist.name());
            isPlaylistSelected = true;
            addSongInPlaylistBtn.setDisable(false);

            this.playlist = playlist;

            songs = PlaylistRepository.getSongsFromPlaylist(playlist.id());

            songs.removeIf(song -> {
               File songPath = new File(song.filePath());
               boolean missing = !songPath.exists();
               if (missing) PlaylistRepository.deleteSongById(song.id());
               return missing;
            });

            songs.forEach(song -> {
                VBox musicCard = loadMusicCard(song);
                playlistSelectionArea.getChildren().add(musicCard);
            });

            iterateOnPlaylist(0); // loading and selecting first song in playlist
        } // end
    } // method ends

    public void setPayPauseGraphic() {
        if (isPlaying) {
            playPauseBtn.setGraphic(pause);
        } else {
            playPauseBtn.setGraphic(play);
        }
    } // method ends

    private VBox createDummyCards() {
        VBox card = new VBox(5);
        card.setPrefSize(157, 157);
        card.setAlignment(Pos.TOP_CENTER);
        card.getStyleClass().add("music-card");

        card.setOnMouseClicked(e -> {
            if (e.getButton() == MouseButton.PRIMARY) {
                if (activeMusicCard != null) {
                    activeMusicCard.getStyleClass().remove("music-card-selected");
                    activeMusicCard.getStyleClass().add("music-card");
                }

                card.getStyleClass().add("music-card-selected");
                activeMusicCard = card;
                currentPlaylistIndex = musicCards.indexOf(activeMusicCard);
            } // if ends
        });
        musicCards.add(card); // adding music card to list for iteration
        return  card;
    } // method ends

    private void iterateOnPlaylist(int index) {
        if (!songs.isEmpty()) {
            loadedSong = songs.get(index);
            VBox card = musicCards.get(index);
            activeMusicCardController = cardControllers.get(index);

            if (activeMusicCard != null) {
                activeMusicCard.getStyleClass().remove("music-card-selected");
                activeMusicCard.getStyleClass().add("music-card");
            }

            card.getStyleClass().add("music-card-selected");
            activeMusicCard = card;

            if (!isMusicLoaded) bannerViewController.changeArtisLabelStyle();
            isMusicLoaded = true;
            mediaController.setMusicLoaded(true);
            bannerViewController.setSongLoadedViaOpenFolder(false);
            bannerViewController.setSong(loadedSong);
            mediaController.loadMusic(loadedSong.filePath());
        } else {
            mediaController.setShuffleAndLoopOff();
            Notifications.create()
                    .owner(mainStage)
                    .title("Playlist Empty")
                    .text("Please add songs to begin playback.")
                    .showInformation();
        } // end
    } // method ends

    public VBox loadMusicCard(Song song) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/atifstudios/amplifymax/playlist-resources/MusicCard.fxml"));
            VBox musicCard = loader.load();
            MusicCardController musicCardController = loader.getController();
            musicCardController.setMainStage(mainStage);
            musicCardController.setPlaylistController(this);
            musicCardController.createMusicCard(song);
            musicCards.add(musicCard); // adding music card in list
            cardControllers.add(musicCardController); // adding controller

            return musicCard;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    } // method ends

    public void loadSelectedSong(MusicCardController controller) {
        activeMusicCardController = controller;
        currentPlaylistIndex = musicCards.indexOf(controller.getMusicCard());
        loadedSong = controller.getSong();

        // to change the style of artist label in banner view
        if (!isMusicLoaded) bannerViewController.changeArtisLabelStyle();
        isMusicLoaded = true;
        mediaController.setMusicLoaded(true);
        bannerViewController.setSongLoadedViaOpenFolder(false); // is set isSongLoaded = false so the song options can be accessed for right song
        bannerViewController.setSong(loadedSong);
        mediaController.loadMusic(loadedSong.filePath()); // loading music
    } // method ends

    public void updateUIFromMetadataEditor(SongTagData songTagData) {

        if (loadedSong == null) return;
        else if (loadedSong.isFilePathNull()) return;

        if (loadedSong.filePath().equals(songTagData.songPath())) {
            if (songTagData.albumArt() != null) {
                banner.setImage(songTagData.albumArt());
                bannerViewController.setBanner(songTagData.albumArt());
                mediaController.getMediaLoader().setAlbumArt(songTagData.albumArt());
            } // ends

            if (!songTagData.title().isBlank()) {
                Title.set(songTagData.title());
                bannerViewController.setTitleLabel(songTagData.title());
                mediaController.getMediaLoader().setTitle(songTagData.title());
            } // ends

            if (!songTagData.artist().isBlank()) {
                Artist.set(songTagData.artist());
                bannerViewController.setArtistLabel(songTagData.artist());
                mediaController.getMediaLoader().setArtist(songTagData.artist());
            } // ends

            if (!songTagData.album().isBlank()) {
                mediaController.getMediaLoader().setAlbum(songTagData.album());
            } // end
        } // if end
    } // method ends

    public void removeSongFromPlaylist(MusicCardController controller) {
        Song song = controller.getSong();
        VBox musicCard = controller.getMusicCard();

        // remove everything
        playlistSelectionArea.getChildren().remove(musicCard);
        songs.remove(song);
        musicCards.remove(musicCard);
        cardControllers.remove(controller);

        // remove the song from database
        PlaylistRepository.removeSongFromPlaylist(playlist.id(), song.id());

        if (loadedSong != null) {
            if (loadedSong.id() == song.id()) setNextSong();
        }
    } // method ends

    private void setNextSong() {
        if (musicCards.isEmpty()) {
            resetToDefault();
        }
        if (!musicCards.isEmpty()) {
            iterateOnPlaylist(0);
            currentPlaylistIndex = 0;
        }
    } // method ends

    public void deleteSong(MusicCardController controller) {
        Song song = controller.getSong();
        VBox musicCard = controller.getMusicCard();

        // remove everything
        playlistSelectionArea.getChildren().remove(musicCard);
        songs.remove(song);
        musicCards.remove(musicCard);
        cardControllers.remove(controller);

        // delete in database
        PlaylistRepository.deleteSongById(song.id());

        File songFile = new File(song.filePath());

        try {
            Files.delete(songFile.toPath());
            if (song.hasLyrics()) {
                File songLyrics = new File(song.lyricsPath());
                Files.delete(songLyrics.toPath());
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        if (loadedSong != null) {
            if (loadedSong.id() == song.id()) setNextSong();
        }
    } // method ends

    private void resetToDefault() {
        Image image = new Image(Objects.requireNonNull(getClass().getResourceAsStream("/assets/banner.png")));
        banner.setImage(image);
        bannerViewController.setBanner(image);

        Title.set("Ready to Amplify?");
        bannerViewController.setTitleLabel("Ready to Amplify?");

        Artist.set("Select a track to begin");
        bannerViewController.setArtistLabel("Select a track to begin");

        bannerViewController.setLyrics("");

        bannerViewController.resetLikeButton();
        mediaController.resetMediaSliderAndTime();

        if (mediaController.getMediaLoader().mediaPlayer != null) {
            mediaController.getMediaLoader().mediaPlayer.dispose(); // releasing audio resource and stopping music
        } // end

        playPauseBtn.setGraphic(play);
        isMusicLoaded = false;
        isPlaying = false;

        currentPlaylistIndex = 0;
        activeMusicCard = null;
        loadedSong = null;

        mediaController.setPlayIconToPlayPauseButton();
        mediaController.setMusicLoaded(false);
        mediaController.setPlaying(false);
    } // method ends

    public void setPlayIconToPlayPauseButton() {
        playPauseBtn.setGraphic(play);
    } // end

    public void removeSelectedPlaylist() {
        addSongInPlaylistBtn.setDisable(true);

        isPlaylistSelected = false;
        Playlist.set("Select a playlist to begin");
        playingPlaylist = "None";
        playlist = null;

        songs.clear();
        musicCards.clear();
        cardControllers.clear();

        playlistSelectionArea.getChildren().clear();
        resetToDefault();
        for (int i = 0; i < 12; i++) {
            VBox dummyCard = createDummyCards();
            playlistSelectionArea.getChildren().add(dummyCard);
        } // loop ends
    } // method ends

    public void addOrRemoveLikedMusicCardViaLikedButton() {
        if (playingPlaylist.equals(likedList)) {
            if (bannerViewController.getIsLiked()) {
                playlistSelectionArea.getChildren().add(activeMusicCard);
                songs.add(loadedSong);
                musicCards.add(activeMusicCard);
                cardControllers.add(activeMusicCardController);
                currentPlaylistIndex = songs.indexOf(loadedSong); // resetting the index
            } else {
                playlistSelectionArea.getChildren().remove(activeMusicCard);
                songs.remove(loadedSong);
                musicCards.remove(activeMusicCard);
                cardControllers.remove(activeMusicCardController);
            }
        } // end
    } // method ends

    public void createNewLikedMusicCard(Song song) {
        if (playingPlaylist.equals(likedList)) {
            VBox newMusicCard = loadMusicCard(song);
            if (activeMusicCard != null) {
                activeMusicCard.getStyleClass().remove("music-card-selected");
                activeMusicCard.getStyleClass().add("music-card");
            } // end

            newMusicCard.getStyleClass().add("music-card-selected");
            activeMusicCard = newMusicCard;
            songs.add(song);
            loadedSong = song;
            currentPlaylistIndex = songs.indexOf(loadedSong);
            playlistSelectionArea.getChildren().add(newMusicCard);
        }
    } // method ends

    public void playRandomSong() {

        int nextSongIndex = ThreadLocalRandom.current().nextInt(songs.size());

        while (nextSongIndex == currentPlaylistIndex) {
            nextSongIndex = ThreadLocalRandom.current().nextInt(songs.size());
        } // ends

        iterateOnPlaylist(nextSongIndex);
    } // method ends

} // class ends
