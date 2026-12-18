package com.atifstudios.amplifymax.banner;

import com.atifstudios.amplifymax.banner.lyrics.DeleteLyricsController;
import com.atifstudios.amplifymax.banner.lyrics.LyricsLine;
import com.atifstudios.amplifymax.banner.lyrics.LyricsMenuController;
import com.atifstudios.amplifymax.banner.lyrics.LyricsViewController;
import com.atifstudios.amplifymax.media.MediaController;
import com.atifstudios.amplifymax.playlist.MusicCardController;
import com.atifstudios.amplifymax.playlist.PlaylistController;
import com.atifstudios.amplifymax.playlist.PlaylistRepository;
import com.atifstudios.amplifymax.playlist.Song;
import io.github.palexdev.materialfx.controls.MFXButton;
import javafx.animation.PauseTransition;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.HeaderBar;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.FileChooser;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.util.Duration;
import org.controlsfx.control.PopOver;
import org.kordamp.ikonli.javafx.FontIcon;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class BannerViewController {
    @FXML
    private HBox bannerPane;

    @FXML
    private ImageView banner;

    @FXML
    private Label titleLabel, artistLabel, lyricsLabel;

    @FXML
    private MFXButton lyricsButton, likeButton;

    private MediaController mediaController;
    private PlaylistController playlistController;

    // local variables
    private BorderPane homePane, playlistPane;
    private Stage mainStage;
    private VBox mediaPane;
    private FileChooser folderOpener, lyricsChooser;
    private SimpleStringProperty Title, Artist, Lyrics;
    private File songFile, newSongFile, lyricsFile;
    private boolean isPlaylistPaneCreated = false;
    private boolean isSongLoadedViaOpenFolder = false;
    private boolean isLiked = false;
    private boolean isReplace = false;
    private boolean isLyricsHas = false;
    private FontIcon like, unlike;
    private Song song;
    private List<LyricsLine> lyrics;

    public void initialize() {
        banner.fitHeightProperty().bind(bannerPane.heightProperty().multiply(0.70));

        // setting file chooser
        folderOpener = new FileChooser();
        folderOpener.setTitle("Select an audio file");
        folderOpener.getExtensionFilters().addAll(new FileChooser.ExtensionFilter("Audio Files","*.mp3", "*.wav", "*.m4a", "*.aif", "*.aiff"));

        lyricsChooser = new FileChooser();
        lyricsChooser.setTitle("Select a lyrics file");
        lyricsChooser.getExtensionFilters().addAll(new FileChooser.ExtensionFilter("Lyrics Files", "*.lrc"));

        // binding labels
        Title = new SimpleStringProperty("Ready to Amplify?");
        titleLabel.textProperty().bind(Title);
        Artist = new SimpleStringProperty("Select a track to begin");
        artistLabel.textProperty().bind(Artist);
        Lyrics = new SimpleStringProperty("");
        lyricsLabel.textProperty().bind(Lyrics);

        unlike = new FontIcon("bi-star");
        unlike.setIconSize(20);
        unlike.setIconColor(Color.web("#ffffff"));

        like = new FontIcon("bi-star-fill");
        like.setIconSize(20);
        like.setIconColor(Color.web("#ffffff"));

        lyrics = new ArrayList<>();
    } // ends

    public void setTitleLabel(String title) {
        Title.set(title);
    }

    public void setArtistLabel(String artist) {
        Artist.set(artist);
    }

    public void setBanner(Image image) {
        banner.setImage(image);
    }

    public void setHomePaneAndMediaPaneBindProperties(BorderPane homePane, VBox mediaPane) {
        this.homePane = homePane;
        this.mediaPane = mediaPane;
        bannerPane.prefHeightProperty().bind(homePane.heightProperty().multiply(0.35));
    } // method ends

    public void setMediaController(MediaController mediaController) {
        this.mediaController = mediaController;
    } // end

    public void setMainStage(Stage mainStage) {
        this.mainStage = mainStage;
    } // end

    public void setSongLoadedViaOpenFolder(boolean isSongLoaded) {
        this.isSongLoadedViaOpenFolder = isSongLoaded;
    } // end

    public void setSong(Song song) {
        this.song = song;
        checkIfSongInLikedSongs();
        checkLyrics();
    } // end

    public void setLyrics(String text) {
        Lyrics.set(text);
    } // end

    public boolean getIsLiked() {
        return this.isLiked;
    } // end

    public boolean getIsLyricsHas() {
        return this.isLyricsHas;
    } // end

    public List<LyricsLine> getLyrics() {
        return lyrics;
    } // end

    public void setSongFile(File songFile) {
        this.songFile = songFile;
    } // end

    @FXML
    public void handleFolderButton() {
        File selectedFile = folderOpener.showOpenDialog(mainStage);

        if (selectedFile != null) {
            if (!mediaController.getMusicLoaded()) changeArtisLabelStyle();
            mediaController.loadMusicFromOpenFolderButton(selectedFile.toString());
            isSongLoadedViaOpenFolder = true;
            songFile = selectedFile;

            lookForSongAndLoadIt(selectedFile);
            Lyrics.set(""); // clear lyrics text
        } // if ends

    } // method ends

    @FXML
    public void handlePlaylistButton() {
        if (!isPlaylistPaneCreated) {
            try {
                FXMLLoader loader = new FXMLLoader(BannerViewController.class.getResource("/com/atifstudios/amplifymax/playlist-resources/PlaylistScene.fxml"));
                playlistPane = loader.load();
                playlistController = loader.getController();
                mediaController.setPlaylistController(playlistController);

                playlistController.setViewPaneAndBindProperties(homePane, bannerPane, mediaPane);
                playlistController.setBannerViewController(this);
                playlistController.setMediaController(mediaController);

                // set music loaded boolean (useful when the song loaded via folder button).
                playlistController.setMusicLoaded(mediaController.getMusicLoaded());

                // updating playlist view
                mediaController.updatePlaylistView();
                mediaController.updatePlayPauseForPlaylistView();

                isPlaylistPaneCreated = true;
                playlistController.setMainStage(mainStage);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        } // ends

        // switch to playlist scene
        homePane.setCenter(null);
        homePane.setBottom(null);
        homePane.setCenter(playlistPane);
    } // method ends

    @FXML
    public void handleLikeButton() {
        if (mediaController.getMusicLoaded()) {
            if (isSongLoadedViaOpenFolder) {
                if (!newSongFile.exists()) {
                    Path sourcePath = songFile.toPath();
                    Path targetPath = newSongFile.toPath();

                    try {
                        Files.copy(sourcePath, targetPath, StandardCopyOption.REPLACE_EXISTING);
                        PlaylistRepository.addSong(newSongFile.toString());
                        song = PlaylistRepository.getSong(newSongFile.toString());
                        if (playlistController != null) playlistController.createNewLikedMusicCard(song);
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                } // ends
                addOrRemoveLikedSong(); // this will always add the song because isLike = false
                isSongLoadedViaOpenFolder = false;
                return;
            } // end

            addOrRemoveLikedSong();
            if (playlistController != null) playlistController.addOrRemoveLikedMusicCardViaLikedButton();
        } // end
    } // method ends

    @FXML
    public void handleLyricsButton() {
        if (mediaController.getMusicLoaded()) {
            if (!isLyricsHas && !isSongLoadedViaOpenFolder) {
                openLyricsFile();
            } else if (isLyricsHas){
                showLyricsMenu();
            }
        } // end
    } // method ends

    private void openLyricsFile() {
        File selectedLyricsFile = lyricsChooser.showOpenDialog(mainStage);

        if (selectedLyricsFile != null) {
            String userHome = System.getProperty("user.home");
            File appDataDir = new File(userHome, "AppData/Local/AtifStudios/AmplifyMax/Lyrics");
            lyricsFile = new File(appDataDir, selectedLyricsFile.getName());

            if (!lyricsFile.exists()) {
                try {
                    Path sourcePath = selectedLyricsFile.toPath();
                    Path targetPath = lyricsFile.toPath();

                    Files.copy(sourcePath, targetPath, StandardCopyOption.REPLACE_EXISTING);
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
                PlaylistRepository.updateLyricsPath(song.id(), lyricsFile.toString());
            } // end

            if (isReplace) { // this will delete the old lyrics file
                File oldLyricsFile = new File(song.lyricsPath());
                try {
                    Files.delete(oldLyricsFile.toPath());
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            } // end

            Song songWithLyrics = new Song(song.id(), song.filePath(), lyricsFile.toString());
            List<Song> songs = playlistController.getSongs();
            List<MusicCardController> cardControllers = playlistController.getCardControllers();
            if (songs.contains(song)) { // changing the song in songs
                int index = songs.indexOf(song);
                songs.set(index, songWithLyrics);
                song = songWithLyrics;
                MusicCardController controller = cardControllers.get(index);
                controller.setSong(songWithLyrics);
            } // end

            loadLyric(lyricsFile);
        } // end
        isReplace = false; // important
    } // method ends

    private void loadLyric(File lyricsFile) {
        lyrics.clear();
        Lyrics.set("");
        isLyricsHas = true;
        try (BufferedReader reader = new BufferedReader(new FileReader(lyricsFile))){
            String line;
            Pattern pattern = Pattern.compile("\\[(\\d{1,2}):(\\d{2})(?:\\.(\\d{1,3}))?\\](.*)");

            while ((line = reader.readLine()) != null) {
                Matcher matcher = pattern.matcher(line);

                if (matcher.matches()) {
                    int minutes = Integer.parseInt(matcher.group(1));
                    int seconds = Integer.parseInt(matcher.group(2));
                    String fractionPart = matcher.group(3);
                    String text = matcher.group(4).trim();

                    double fraction = 0.0;
                    if (fractionPart != null) {
                        fraction = Double.parseDouble("0." + fractionPart);
                    }

                    double totalSeconds = minutes * 60 + seconds + fraction;
                    lyrics.add(new LyricsLine(totalSeconds, text));
                } // end
            } // loop

            lyrics.sort(Comparator.comparingDouble(LyricsLine::time));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    } // method ends

    public void checkLyrics() {
        isLyricsHas = song.hasLyrics();

        if (isLyricsHas) {
            lyricsFile = new File(song.lyricsPath());
            loadLyric(lyricsFile);
        } else {
            Lyrics.set("");
        }
    } // method ends

    private void addOrRemoveLikedSong() {
        if (isLiked) {
            PlaylistRepository.removeSongFromPlaylist(1, song.id());
            likeButton.setGraphic(unlike);
            isLiked = false;
        } else {
            PlaylistRepository.addLikedSong(song.id());
            likeButton.setGraphic(like);
            isLiked = true;
        }
    } // end

    public void changeArtisLabelStyle() {
        artistLabel.getStyleClass().removeAll(Collections.singleton("subtitle"));
        artistLabel.getStyleClass().add("artist-label");
    } // end

    public void checkIfSongInLikedSongs() {
        isLiked = PlaylistRepository.findSongInLikedSongs(song.id());
        
        if (isLiked) {
            likeButton.setGraphic(like);
            isSongLoadedViaOpenFolder = false;
        } else {
            likeButton.setGraphic(unlike);
        }
    } // method ends

    private void showLyricsMenu() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/atifstudios/amplifymax/banner-resources/lyrics-resources/LyricsMenu.fxml"));
            VBox content = loader.load();
            LyricsMenuController controller = loader.getController();
            controller.setController(this);

            PopOver lyricsMenu = new PopOver(content);
            lyricsMenu.setTitle("Lyrics Menu");
            lyricsMenu.setArrowLocation(PopOver.ArrowLocation.RIGHT_CENTER);
            lyricsMenu.setArrowSize(0);

            PauseTransition transition = new PauseTransition(Duration.seconds(3));
            transition.setOnFinished( e -> lyricsMenu.hide());

            PauseTransition exitDelay = new PauseTransition(Duration.millis(500));
            exitDelay.setOnFinished(e -> lyricsMenu.hide());

            lyricsMenu.setOnShown(e -> {
                transition.playFromStart();
                lyricsButton.setDisable(true);
            });

            lyricsMenu.setOnHidden(e ->  lyricsButton.setDisable(false));

            lyricsMenu.getRoot().setOnMouseEntered(e -> {
                transition.stop();
                exitDelay.stop();
            });

            lyricsMenu.getRoot().setOnMouseMoved(e -> transition.stop());
            lyricsMenu.getRoot().setOnMouseExited(e -> exitDelay.playFromStart());

            lyricsMenu.show(lyricsButton);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    } // method ends

    public void replaceLyrics() {
        isReplace = true;
        openLyricsFile();
    } // end

    public void showDeleteLyricsConfirmation() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/atifstudios/amplifymax/banner-resources/lyrics-resources/DeleteLyricsDialog.fxml"));
            VBox root = loader.load();
            DeleteLyricsController controller = loader.getController();

            Scene scene = new Scene(root);
            Stage stage = new Stage();
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initStyle(StageStyle.EXTENDED);
            HeaderBar.setSystemButtonHeight(stage, 0);
            stage.initOwner(mainStage);
            stage.setResizable(false);
            stage.setTitle("Delete Lyrics");
            Image icon = new Image(Objects.requireNonNull(getClass().getResourceAsStream("/assets/logo.png")));
            stage.getIcons().add(icon);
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
            controller.setController(this);
            controller.setStage(stage);

            stage.show();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    } // method ends

    public void deleteLyrics() {
        isLyricsHas = false;
        lyrics.clear();
        Lyrics.set("");
        PlaylistRepository.updateLyricsPath(song.id(), null);

        try {
            File file = new File(song.lyricsPath());
            Files.delete(file.toPath());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        Song newSong = new Song(song.id(), song.filePath(), null);
        List<Song> songs = playlistController.getSongs();
        List<MusicCardController> cardControllers = playlistController.getCardControllers();
        if (songs.contains(song)) {
            int index = songs.indexOf(song);
            songs.set(index, newSong);
            song = newSong;
            MusicCardController controller = cardControllers.get(index);
            controller.setSong(newSong);
        } // end

    } // method ends

    public void viewLyrics() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/atifstudios/amplifymax/banner-resources/lyrics-resources/LyricsView.fxml"));
            VBox root = loader.load();
            LyricsViewController controller = loader.getController();

            Scene scene = new Scene(root);
            Stage stage = new Stage();
            stage.setTitle("Lyrics");
            stage.setResizable(false);
            stage.initOwner(mainStage);
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initStyle(StageStyle.EXTENDED);
            HeaderBar.setSystemButtonHeight(stage, 0);
            Image icon = new Image(Objects.requireNonNull(getClass().getResourceAsStream("/assets/logo.png")));
            stage.getIcons().add(icon);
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
            controller.setVisuals(banner.getImage(), Title.get(), Artist.get());
            controller.setFileName(song.lyricsPath());
            controller.setLyrics(lyrics);
            stage.show();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    } // end

    public void resetLikeButton() {
        likeButton.setGraphic(unlike);
        isLiked = false;
    } // end

    public void lookForSongAndLoadIt(File audioFile) {
        String userHome = System.getProperty("user.home");
        File appDataDir = new File(userHome, "AppData/Local/AtifStudios/AmplifyMax/Music");
        newSongFile = new File(appDataDir, audioFile.getName());

        song = PlaylistRepository.getSong(newSongFile.toString());

        if (song != null) {
            checkIfSongInLikedSongs();
            checkLyrics();
        } else {
            isLyricsHas = false;
            likeButton.setGraphic(unlike);
            isLiked = false;
        }
    } // method ends

} // class ends
