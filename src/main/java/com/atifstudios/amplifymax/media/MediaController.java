package com.atifstudios.amplifymax.media;

import com.atifstudios.amplifymax.banner.BannerViewController;
import com.atifstudios.amplifymax.media.timer.SleepTimerController;
import com.atifstudios.amplifymax.media.timer.TimeUpController;
import com.atifstudios.amplifymax.playlist.PlaylistController;
import com.jfoenix.controls.JFXSlider;
import io.github.palexdev.materialfx.controls.MFXButton;
import javafx.animation.PauseTransition;
import javafx.beans.binding.Bindings;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.image.Image;
import javafx.scene.layout.*;
import javafx.scene.media.MediaPlayer;
import javafx.scene.paint.Color;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.util.Duration;
import org.controlsfx.control.Notifications;
import org.controlsfx.control.PopOver;
import org.kordamp.ikonli.javafx.FontIcon;

import java.io.File;
import java.io.IOException;
import java.util.Objects;

public class MediaController {
    @FXML
    private VBox mediaPane;

    @FXML
    private JFXSlider musicSlider;

    @FXML
    private Label liveMinute, totalMinute;

    @FXML
    private Button shuffleBtn, playPauseBtn, loopBtn, volumeBtn;

    @FXML
    private Region regionOfLabel;

    @FXML
    private HBox sliderHbox;

    @FXML
    private FontIcon timer;

    private BannerViewController bannerViewController;
    private PlaylistController playlistController;
    private SimpleStringProperty Live, Length;
    private Slider volumeSlider;
    private MFXButton miniVolumeBtn;
    private Stage mainStage;
    private Stage sleepTimerStage;

    private MediaLoader mediaLoader;
    private FontIcon play, pause, loopOff, loopOn, shuffle, volume, mute, volume1, mute1, medium, low;
    private Label volumePercentage;

    private boolean isMusicLoaded = false, isPlaying = false, isDragging = false, isLooped = false;
    private boolean isShuffled = false;
    private boolean isMute = false, muteViaSlider = false;
    private boolean isSleepTimerStageCreated = false;
    private SimpleDoubleProperty volumeValue;

    public void initialize() {
        mediaLoader = new MediaLoader();

        /* initializing icons */
        play = new FontIcon("ci-play-filled");
        play.setIconSize(50);
        play.setIconColor(Color.web("#020617"));

        pause = new FontIcon("ci-pause-outline-filled");
        pause.setIconSize(50);
        pause.setIconColor(Color.web("#020617"));

        loopOff = new FontIcon("ci-repeat");
        loopOff.setIconSize(20);
        loopOff.setIconColor(Color.web("#ffffff"));

        loopOn = new FontIcon("ci-repeat-one");
        loopOn.setIconSize(20);
        loopOn.setIconColor(Color.web("#4d4dff"));

        shuffle = new FontIcon("ci-shuffle");
        shuffle.setIconSize(20);
        shuffle.setIconColor(Color.web("#ffffff"));
        shuffleBtn.setGraphic(shuffle);

        volume = new FontIcon("mdi-volume-high");
        volume.setIconSize(20);
        volume.setIconColor(Color.web("#ffffff"));
        volumeBtn.setGraphic(volume);

        volume1 = new FontIcon("mdi-volume-high");
        volume1.setIconSize(20);
        volume1.setIconColor(Color.web("#000000"));

        mute = new FontIcon("mdi-volume-off");
        mute.setIconSize(20);
        mute.setIconColor(Color.web("#ffffff"));

        mute1 = new FontIcon("mdi-volume-off");
        mute1.setIconSize(20);
        mute1.setIconColor(Color.web("#000000"));

        medium = new FontIcon("mdi-volume-medium");
        medium.setIconSize(20);
        medium.setIconColor(Color.web("#000000"));

        low = new FontIcon("mdi-volume-low");
        low.setIconSize(20);
        low.setIconColor(Color.web("#000000"));
        /* ends */

        /* binding labels */
        Live = new SimpleStringProperty("00:00");
        liveMinute.textProperty().bind(Live);

        Length = new SimpleStringProperty("00:00");
        totalMinute.textProperty().bind(Length);
        /* ends */

        musicSlider.setMin(0);
        musicSlider.setMax(100);
        musicSlider.setLabelFormatter(new DurationStringConverter());

        miniVolumeBtn = new MFXButton("");
        miniVolumeBtn.setStyle("-fx-background-color: transparent");
        miniVolumeBtn.setPrefSize(30, 30);
        miniVolumeBtn.setGraphic(medium);
        miniVolumeBtn.setOnAction(e -> handleMiniVolumeButton());

        volumeValue = new SimpleDoubleProperty();
        volumeValue.set(0.5);

        volumeSlider = new Slider();
        volumeSlider.setPrefWidth(120);
        volumeSlider.setPrefHeight(30);
        volumeSlider.setMin(0.0);
        volumeSlider.setMax(1.0);
        volumeSlider.setValue(0.5);
        volumePercentage = new Label();
        volumePercentage.setStyle("-fx-font-weight: bold");
        volumePercentage.textProperty().bind(Bindings.format("%.0f%%", volumeSlider.valueProperty().multiply(100)));

        volumeSlider.setOnMouseDragged(e -> {
            double value = volumeSlider.getValue();
            setVolume(value);
        });
    } // initialize ends

    public void setHomePaneAndBindProperties(BorderPane homePane) {
        // bind properties
        mediaPane.prefHeightProperty().bind(homePane.heightProperty().multiply(0.35));
        musicSlider.prefWidthProperty().bind(sliderHbox.widthProperty().multiply(0.90));
        regionOfLabel.prefWidthProperty().bind(musicSlider.widthProperty().subtract(80.0));
    } // end

    public VBox getMediaPane() {
        return mediaPane;
    } // end

    public void setMainStage(Stage stage) {
        mainStage = stage;
    } // end

    public boolean getMusicLoaded() {
        return isMusicLoaded;
    } // end

    public MediaLoader getMediaLoader() {
        return this.mediaLoader;
    } // end

    public void setBannerViewController(BannerViewController bannerViewController) {
        this.bannerViewController = bannerViewController;
    } // ends

    public void setPlaylistController(PlaylistController playlistController) {
        this.playlistController = playlistController;
    } // ends

    public void setMusicLoaded(boolean isMusicLoaded) {
        this.isMusicLoaded = isMusicLoaded;
    } // ends

    public void setPlaying(boolean isPlaying) {
        this.isPlaying = isPlaying;
    } // ends

    // this method gets called from other Controllers
    public void loadMusicFromOpenFolderButton(String filePath) {
        isMusicLoaded = true; // set to true
        loadMusic(filePath);
    } // end

    public void loadMusicFromCLI(File audioFile) {
        bannerViewController.setSongLoadedViaOpenFolder(true);
        isMusicLoaded = true; // set to true
        loadMusic(audioFile.toString());
        bannerViewController.changeArtisLabelStyle();
        bannerViewController.setSongFile(audioFile);
        bannerViewController.lookForSongAndLoadIt(audioFile);
    } // end

    public void setTimerIconColor(String colorCode) {
        timer.setIconColor(Color.web(colorCode));
    } // end

    @FXML
    public void handleShuffle() {
        if (playlistController != null && playlistController.getPlaylistSelected() && playlistController.getPlaylistSize() > 1) {
            if (isShuffled) {
                shuffle.setIconColor(Color.web("#ffffff"));
                isShuffled = false;
            } else {
                shuffle.setIconColor(Color.web("#4d4dff"));
                isShuffled = true;
                isLooped = false;
                loopBtn.setGraphic(loopOff);
            }
        } // if ends
    } // method ends

    @FXML
    public void handleBackward() {
        if (playlistController != null) playlistController.handleBackwardButton();
    } // method ends

    @FXML
    public void handlePlayAndPause() {
        if (isMusicLoaded) {
            if (isPlaying) {
                mediaLoader.mediaPlayer.pause();
                playPauseBtn.setGraphic(play);
                isPlaying = false;
            } else {
                mediaLoader.mediaPlayer.play();
                playPauseBtn.setGraphic(pause);
                isPlaying = true;
            }
            updatePlayPauseForPlaylistView();
        } // if ends
    } // method ends

    @FXML
    public void handleForward() {
        if (playlistController != null) playlistController.handleForwardButton();
    } // method ends

    @FXML
    public void handleLoop() {
        if (isMusicLoaded) {
            if (isLooped) {
                loopBtn.setGraphic(loopOff);
                isLooped = false;
            } else {
                loopBtn.setGraphic(loopOn);
                isLooped = true;
                isShuffled = false;
                shuffle.setIconColor(Color.web("#ffffff"));
            }
        } // ends
    } // method ends

    @FXML
    public void handleVolumeButton() {
        HBox content = new HBox();
        content.setAlignment(Pos.CENTER);
        content.setPrefWidth(220);
        content.setMinHeight(20);
        content.setPrefHeight(30);
        HBox.setMargin(volumePercentage, new Insets(0, 10, 0, 10));
        content.getChildren().addAll(miniVolumeBtn, volumeSlider, volumePercentage);

        PopOver volumePop = new PopOver(content);
        volumePop.setTitle("Adjust Volume");
        volumePop.setArrowSize(7);
        volumePop.getRoot().setMinHeight(20);
        volumePop.setArrowLocation(PopOver.ArrowLocation.BOTTOM_LEFT);

        PauseTransition transition = new PauseTransition(Duration.seconds(3));
        transition.setOnFinished(e -> {
            volumePop.hide();
            if (isMute || muteViaSlider) volumeBtn.setGraphic(mute);
            else volumeBtn.setGraphic(volume);
        });

        PauseTransition exitDelay = new PauseTransition(Duration.millis(500));
        exitDelay.setOnFinished(e -> {
            volumePop.hide();
            if (isMute || muteViaSlider) volumeBtn.setGraphic(mute);
            else volumeBtn.setGraphic(volume);
        });

        volumePop.setOnShown(e -> transition.playFromStart());
        volumePop.getRoot().setOnMouseEntered(e -> {
            transition.stop();
            exitDelay.stop();
        });
        volumePop.getRoot().setOnMouseExited(e -> exitDelay.playFromStart());
        volumePop.show(volumeBtn);
    } // method ends

    @FXML
    public void handleSleepTimerButton() {
        if (!isSleepTimerStageCreated) {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/atifstudios/amplifymax/media-control-resources/sleep-timer/SleepTimer.fxml"));
                VBox root = loader.load();
                SleepTimerController sleepTimerController = loader.getController();
                Scene scene = new Scene(root);
                sleepTimerStage = new Stage();
                sleepTimerStage.initOwner(mainStage);
                sleepTimerStage.setTitle("Timer");
                sleepTimerStage.setResizable(false);

                sleepTimerStage.initModality(Modality.APPLICATION_MODAL);
                sleepTimerStage.initStyle(StageStyle.EXTENDED);
                HeaderBar.setSystemButtonHeight(sleepTimerStage, 0);

                Image icon = new Image(Objects.requireNonNull(getClass().getResourceAsStream("/assets/logo.png")));
                sleepTimerStage.getIcons().add(icon);
                sleepTimerStage.setScene(scene);
                // --- CENTERING LOGIC HERE ---
                sleepTimerStage.setOnShown(event -> {
                    if (mainStage != null) {
                        double centerX = mainStage.getX() + (mainStage.getWidth() - sleepTimerStage.getWidth()) / 2;
                        double centerY = mainStage.getY() + (mainStage.getHeight() - sleepTimerStage.getHeight()) / 2;

                        sleepTimerStage.setX(centerX);
                        sleepTimerStage.setY(centerY);
                    }
                });
                sleepTimerController.setStage(sleepTimerStage);
                sleepTimerController.setController(this);
                isSleepTimerStageCreated = true;
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        } // end
        sleepTimerStage.show();
    } // method ends

    @FXML
    public void handleSliderDragging() {
        isDragging = true;
    } // method ends

    @FXML
    public void handleSliderReleased() {
        isDragging = false;
        if (isMusicLoaded) {
            double newDuration = musicSlider.getValue();
            mediaLoader.mediaPlayer.seek(javafx.util.Duration.seconds(newDuration));
            int sliderValue = (int) musicSlider.getValue();
            int minutes = sliderValue / 60;
            int seconds = sliderValue % 60;
            Live.set(String.format("%02d:%02d", minutes, seconds));
        }
    } // method ends

    private void handleMiniVolumeButton() {
        if (isMute || muteViaSlider) {
            isMute = false;
            double value = volumeSlider.getValue();
            if (muteViaSlider) miniVolumeBtn.setGraphic(low);
            else setVolume(value);
        } else {
            miniVolumeBtn.setGraphic(mute1);
            volumeValue.set(0.0);
            isMute = true;
        }
    } // method ends

    private void setVolume(double value) {
        if (!isMute) {
            double percentage = value * 100;
            if (percentage == 0.0) {
                miniVolumeBtn.setGraphic(mute1);
                muteViaSlider = true;
            }
            else if (percentage > 0.0 && percentage <= 39.0) {
                miniVolumeBtn.setGraphic(low);
                muteViaSlider = false;
            }
            else if (percentage >= 40.0 && percentage <= 69.0) {
                miniVolumeBtn.setGraphic(medium);
                muteViaSlider = false;
            }
            else {
                miniVolumeBtn.setGraphic(volume1);
                muteViaSlider = false;
            }
            volumeValue.set(value);
        } // end
    } // method ends

    public void loadMusic(String filePath) {
        if (isMusicLoaded && mediaLoader.mediaPlayer != null) mediaLoader.mediaPlayer.dispose(); // dispose last song
        mediaLoader.loadMusic(filePath); // loading new song
        updateBannerView(); // load metadata on Banner View
        updatePlaylistView(); // load metadata on Playlist View
        setSliderAndLabelProperties();
        invokeMediaFunctionalities();
        if (isPlaying) mediaLoader.mediaPlayer.play();
    } // method ends

    public void updateBannerView() {
        bannerViewController.setTitleLabel(mediaLoader.getTitle());
        bannerViewController.setArtistLabel(mediaLoader.getArtist());
        bannerViewController.setBanner(mediaLoader.getAlbumArt());
    } // method ends

    public void updatePlaylistView() {
        if (playlistController != null && isMusicLoaded) {
            playlistController.setTitleLabel(mediaLoader.getTitle());
            playlistController.setArtistLabel(mediaLoader.getArtist());
            playlistController.setBanner(mediaLoader.getAlbumArt());
        } // end
    } // method ends

    public void updatePlayPauseForPlaylistView() {
        if (playlistController != null) {
            playlistController.setMusicLoaded(isMusicLoaded);
            playlistController.setPlaying(isPlaying);
            playlistController.setPayPauseGraphic();
        }
    } // method ends

    public void setSliderAndLabelProperties() {
        musicSlider.setMin(0);
        musicSlider.setMax(mediaLoader.getDuration());
        musicSlider.setValue(0);
        int musicDuration = (int) mediaLoader.getDuration();
        int remainedSeconds = musicDuration % 60; // e.g., 211 % 60 = 31
        int finalMinutes = musicDuration / 60; // e.g., 211 / 60 = 3
        Live.set(String.format("%02d:%02d", 0, 0));
        Length.set(String.format("%02d:%02d", finalMinutes, remainedSeconds));
    } // method ends

    public void invokeMediaFunctionalities() {
        mediaLoader.mediaPlayer.currentTimeProperty().addListener((observable, oldValue, newValue) -> {
            MediaPlayer.Status status = mediaLoader.mediaPlayer.getStatus();
            // updating slider
            if (!isDragging && status == MediaPlayer.Status.PLAYING) {
                musicSlider.setValue(newValue.toSeconds());
            } // end

            // Convert both values to whole seconds
            int oldSecond = (int) oldValue.toSeconds();
            int newSecond = (int) newValue.toSeconds();
            // Trigger only when the second digit changes
            if (newSecond > oldSecond) {
                int currentSeconds = (int) newValue.toSeconds();
                int minutes = currentSeconds / 60;
                int seconds = currentSeconds % 60;
                Live.set(String.format("%02d:%02d", minutes, seconds));
            } // end

            if (isMusicLoaded && bannerViewController.getIsLyricsHas()) {
                double currentSeconds = newValue.toSeconds();
                var lyrics = bannerViewController.getLyrics();

                for (int i = 0; i < lyrics.size(); i++) {
                    double start = lyrics.get(i).time();
                    double next = 0.0;

                    if (i == (lyrics.size() - 1)) next = lyrics.getLast().time();
                    else next = lyrics.get(i + 1).time();

                    if (currentSeconds >= start && currentSeconds < next) {
                        bannerViewController.setLyrics(lyrics.get(i).text());
                        break;
                    }
                } // loop end

                if (currentSeconds >= lyrics.getLast().time()) {
                    bannerViewController.setLyrics(lyrics.getLast().text());
                }
            } // end
        });

        mediaLoader.mediaPlayer.setOnEndOfMedia(() -> {
            if (isShuffled) {
                int size = playlistController.getPlaylistSize();
                if (size == 1) {
                    mediaLoader.mediaPlayer.seek(Duration.ZERO);
                    Live.set(String.format("%02d:%02d", 0, 0));
                    mediaLoader.mediaPlayer.play();
                }
                if (size > 1) playlistController.playRandomSong();
            } // end

            if (isLooped) {
                mediaLoader.mediaPlayer.seek(Duration.ZERO);
                Live.set(String.format("%02d:%02d", 0, 0));
                mediaLoader.mediaPlayer.play();
            } // end

            if (!isLooped && !isShuffled){
                mediaLoader.mediaPlayer.seek(Duration.ZERO);
                musicSlider.setValue(0);
                mediaLoader.mediaPlayer.pause();
                playPauseBtn.setGraphic(play);
                Live.set(String.format("%02d:%02d", 0, 0));
                isPlaying = false;
                updatePlayPauseForPlaylistView();
                bannerViewController.setLyrics("");
            } // end
        });

        mediaLoader.mediaPlayer.volumeProperty().bind(volumeValue);
    } // method ends

    public void setPlayIconToPlayPauseButton() {
        playPauseBtn.setGraphic(play);
    } // end

    public void setShuffleAndLoopOff() {
        shuffle.setIconColor(Color.web("#ffffff"));
        isShuffled = false;

        loopBtn.setGraphic(loopOff);
        isLooped = false;
    } // method ends

    public void showSleepTimerConfirmation(int time) {
        String text;
        if (time == 60) text = "1 hour.";
        else text = time + " minutes.";
        Notifications.create()
                .owner(mainStage)
                .title("Sleep Timer")
                .text("Sleep timer set to " + text)
                .showInformation();
    } // method ends

    public void stopMusic() {
        if (mediaLoader.mediaPlayer != null) mediaLoader.mediaPlayer.stop();

        Live.set("00:00");
        playPauseBtn.setGraphic(play);
        isPlaying = false;

        if (playlistController != null) {
            playlistController.setPlayIconToPlayPauseButton();
            playlistController.setPlaying(false);
        } // end
        showTimeUp(); // this shows time's up dialog
    } // method ends

    private void showTimeUp() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/atifstudios/amplifymax/media-control-resources/sleep-timer/TimeUp.fxml"));
            VBox root = loader.load();
            TimeUpController controller = loader.getController();
            Scene scene = new Scene(root);
            Stage stage = new Stage();
            stage.setTitle("Sleep Timer");
            stage.initOwner(mainStage);
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initStyle(StageStyle.EXTENDED);
            HeaderBar.setSystemButtonHeight(stage, 0);
            stage.setResizable(false);
            stage.setScene(scene);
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
            controller.setStage(stage);
            stage.show();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    } // method ends

    public void resetMediaSliderAndTime() {
        musicSlider.setMax(100);
        musicSlider.setValue(50);

        Live.set("00:00");
        Length.set("00:00");
    } // method ends

} // class ends
