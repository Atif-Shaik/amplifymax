package com.atifstudios.amplifymax.banner.lyrics;

import com.atifstudios.amplifymax.banner.BannerViewController;
import javafx.fxml.FXML;

public class LyricsMenuController {
    private BannerViewController controller;

    public void setController(BannerViewController controller) {
        this.controller = controller;
    } // end

    @FXML
    public void handleViewButton() {
        controller.viewLyrics();
    } // end

    @FXML
    public void handleReplaceButton() {
        controller.replaceLyrics();
    } // end

    @FXML
    public void handleDeleteButton() {
        controller.showDeleteLyricsConfirmation();
    } // end
} // class ends
