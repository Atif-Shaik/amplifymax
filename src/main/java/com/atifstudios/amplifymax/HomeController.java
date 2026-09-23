package com.atifstudios.amplifymax;

import com.atifstudios.amplifymax.banner.BannerViewController;
import com.atifstudios.amplifymax.media.MediaController;
import com.atifstudios.amplifymax.titlebar.TitleBarController;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;

public class HomeController {
    @FXML
    BorderPane homePane;

    @FXML
    private TitleBarController titleBarController;

    private BannerViewController bannerViewController;
    private MediaController mediaController;

    public void initialize() {
        initializeHomeLayout();
    } // end

    private void initializeHomeLayout() {
        // all controllers
        VBox mediaPane;
        try {
            // load BannerPane (custom node)
            FXMLLoader bannerPaneLoader = new FXMLLoader(HomeController.class.getResource("banner-resources/Banner.fxml"));
            // all nodes
            HBox bannerPane = bannerPaneLoader.load();
            bannerViewController = bannerPaneLoader.getController();
            BorderPane.setMargin(bannerPane, new Insets(20, 20, 50, 20));
            homePane.setCenter(bannerPane);

            // load MediaPane (custom node)
            FXMLLoader mediaPaneLoader = new FXMLLoader(HomeController.class.getResource("media-control-resources/MediaScene.fxml"));
            mediaPane = mediaPaneLoader.load();
            mediaController = mediaPaneLoader.getController();
            homePane.setBottom(mediaPane);
        } catch (RuntimeException | IOException e) {
            throw new RuntimeException(e);
        }

        // set initials (we need these instances)
        titleBarController.setHomePane(homePane);

        mediaController.setHomePaneAndBindProperties(homePane);
        mediaController.setBannerViewController(bannerViewController);

        bannerViewController.setHomePaneAndMediaPaneBindProperties(homePane, mediaPane);
        bannerViewController.setMediaController(mediaController);
    } // method ends

    public TitleBarController getTitleBarController() {
        return titleBarController;
    }

    public void setMainStage(Stage mainStage) {
        bannerViewController.setMainStage(mainStage);
        mediaController.setMainStage(mainStage);
    } // end

    public void cliMusicLoader(File audioFile) {
        mediaController.loadMusicFromCLI(audioFile);
    } // ends

} // class ends