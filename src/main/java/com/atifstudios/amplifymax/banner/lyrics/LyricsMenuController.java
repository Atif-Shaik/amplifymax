package com.atifstudios.amplifymax.banner.lyrics;

import com.atifstudios.amplifymax.banner.BannerViewController;
import io.github.palexdev.materialfx.controls.MFXButton;
import javafx.fxml.FXML;
import javafx.scene.paint.Paint;
import org.kordamp.ikonli.javafx.FontIcon;

public class LyricsMenuController {
    @FXML
    private MFXButton reloadBtn, viewBtn, deleteBtn;

    @FXML
    private FontIcon reloadIcon, viewIcon, deleteIcon;

    private BannerViewController controller;

    public void initialize() {
        viewBtn.setOnMouseEntered(e -> viewIcon.setIconColor(Paint.valueOf("white")));
        viewBtn.setOnMouseExited(e -> viewIcon.setIconColor(Paint.valueOf("black")));

        reloadBtn.setOnMouseEntered(e -> reloadIcon.setIconColor(Paint.valueOf("white")));
        reloadBtn.setOnMouseExited(e -> reloadIcon.setIconColor(Paint.valueOf("black")));

        deleteBtn.setOnMouseEntered(e -> deleteIcon.setIconColor(Paint.valueOf("white")));
        deleteBtn.setOnMouseExited(e -> deleteIcon.setIconColor(Paint.valueOf("black")));
    } // ends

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
