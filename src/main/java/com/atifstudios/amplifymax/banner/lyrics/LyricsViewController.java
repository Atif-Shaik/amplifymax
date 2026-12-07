package com.atifstudios.amplifymax.banner.lyrics;

import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.geometry.Side;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.Label;
import javafx.scene.control.MenuItem;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCombination;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Paint;
import javafx.stage.Stage;
import org.kordamp.ikonli.javafx.FontIcon;

import java.io.File;
import java.util.List;

public class LyricsViewController {
    @FXML
    private ImageView banner, appIcon;

    @FXML
    private Label title, artist, file;

    @FXML
    private VBox content;

    private SimpleStringProperty Title, Artist, FileName;
    private Stage stage;

    public void initialize() {
        Title = new SimpleStringProperty();
        title.textProperty().bind(Title);

        Artist = new SimpleStringProperty();
        artist.textProperty().bind(Artist);

        FileName = new SimpleStringProperty();
        file.textProperty().bind(FileName);
    } // end

    public void setVisuals(Image banner, String title, String artist) {
        this.banner.setImage(banner);
        Title.set(title);
        Artist.set(artist);
    } // end

    public void setFileName(String fileName) {
        File file1 = new File(fileName);
        this.FileName.set(file1.getName());
    } // end

    public void setStage(Stage stage) {
        this.stage = stage;
    } // end

    public void setLyrics(List<LyricsLine> lyrics) {
        lyrics.forEach( lyricsLine -> {
            Label line = new Label(lyricsLine.text());
            VBox.setVgrow(line, Priority.ALWAYS);
            line.setWrapText(true);
            line.setStyle("-fx-font-size: 14px; -fx-font-style: italic; -fx-text-fill: white;");
            content.getChildren().add(line);
        });
    } // end

    @FXML
    public void handleCloseButton() {
        stage.close();
    } // end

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

} // class ends
