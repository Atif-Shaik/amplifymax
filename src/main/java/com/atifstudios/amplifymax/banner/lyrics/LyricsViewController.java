package com.atifstudios.amplifymax.banner.lyrics;

import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.File;
import java.util.List;

public class LyricsViewController {
    @FXML
    private ImageView banner;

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
            line.setStyle("-fx-font-weight: bold; -fx-font-style: italic;");
            content.getChildren().add(line);
        });
    } // end

    @FXML
    public void handleCloseButton() {
        stage.close();
    } // end

} // class ends
