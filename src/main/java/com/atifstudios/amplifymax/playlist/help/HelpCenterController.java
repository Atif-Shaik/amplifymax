package com.atifstudios.amplifymax.playlist.help;

import io.github.palexdev.materialfx.controls.MFXTextField;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Side;
import javafx.scene.control.*;
import javafx.scene.control.Label;
import javafx.scene.control.MenuItem;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCombination;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Paint;
import javafx.stage.Stage;
import javafx.util.Duration;
import org.controlsfx.control.Notifications;
import org.kordamp.ikonli.javafx.FontIcon;

import java.awt.*;
import java.net.URI;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class HelpCenterController {
    @FXML
    private VBox content;

    @FXML
    private MFXTextField searchField;

    @FXML
    private HBox textFieldBox;

    @FXML
    private ImageView appIcon;

    private Stage mainStage, stage;
    private final ContextMenu searchMenu = new ContextMenu();
    private Map<String, VBox> helpTopics;

    private final List<String> topicNames = List.of(
            "How to play a song",
            "How to play a playlist",
            "How to create a playlist",
            "How to rename or delete a playlist",
            "How to add a song to playlist",
            "How to add lyrics",
            "How to view, replace or delete lyrics",
            "How to remove a song from playlist",
            "How to edit song details",
            "How to delete a song"
    );

    public void initialize() {
        helpTopics = new HashMap<>();

        searchField.textProperty().addListener((obs, oldText, newText) -> {
            if (newText == null || newText.trim().isEmpty()) {
               searchMenu.hide();
            } else {
                populateSuggestions(newText.trim().toLowerCase());
            }
        });
        loadTopics();
    } // end

    public void setMainStage(Stage mainStage) {
        this.mainStage = mainStage;
    } // end

    public void setStage(Stage stage) {
        this.stage = stage;
    } // end

    @FXML
    public void handleSearchButton() {
        String topic = searchField.getText().trim();

        if (!topic.isBlank()) {
            Set<String> keys = helpTopics.keySet();
            for (String key: keys) {
                if (key.toLowerCase().equals(topic)) {
                    topic = key;
                    break;
                }
            } // loop ends

            showHelpTopic(topic);
        } // end
    } // method ends

    @FXML
    public void linkedIn() {
        String linkedInUrl = "https://www.linkedin.com/in/shaik-atif-05a965355";
        openLinks(linkedInUrl);
    } // end

    @FXML
    public void instagram() {
        String instagramUrl = "https://www.instagram.com/atif_sk_92";
        openLinks(instagramUrl);
    } // end

    @FXML
    public void handleEmailLink() {
        String emailUrl = "mailto:assist.atifstudios@gmail.com";
        openLinks(emailUrl);
    } // method ends

    @FXML
    public void handleEnterButtonClick(KeyEvent event) {
        if (event.getCode() == KeyCode.ENTER) {
            handleSearchButton();
        }
    } // method ends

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



    private void populateSuggestions(String query) {
        searchMenu.getItems().clear();

        List<String> matches = topicNames.stream()
                .filter(topic -> topic.toLowerCase().contains(query))
                .limit(5)
                .toList();

        if (matches.isEmpty()) {
            searchMenu.hide();
            return;
        }

        for (String match : matches) {
            Label topic = new Label(match);
            topic.getStyleClass().add("search-item");
            topic.setPrefWidth(400);
            CustomMenuItem item = new CustomMenuItem(topic, true);

            item.setOnAction(e -> {
                showHelpTopic(match);
            });

            searchMenu.getItems().add(item);
        } // loop ends

        if (!searchMenu.isShowing()) {
            searchMenu.show(textFieldBox, Side.BOTTOM, 40, 0);
        }
    } // method ends

    private void showHelpTopic(String topic) {
        VBox view = helpTopics.get(topic);
        if (view != null) {
            searchField.setText(topic);
            searchField.positionCaret(topic.length());
            content.getChildren().remove(1);
            content.getChildren().add(1, view);
            searchMenu.hide();
        }
    } // method ends

    private void loadTopics() {
        String root = "/com/atifstudios/amplifymax/playlist-resources/help/topics/";
        String fileName = "Topic";
        String extension = ".fxml";

        for (int i = 1; i <= 10; i++) {
            try {
                String url = root + fileName + i + extension;
                FXMLLoader loader = new FXMLLoader(getClass().getResource(url));
                VBox view = loader.load();

                helpTopics.put(topicNames.get(i - 1), view);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        } // end

    } // method ends

    private void openLinks(String url) {
        try {
            Desktop.getDesktop().browse(new URI(url));
        } catch (Exception e) {
            Notifications.create()
                    .owner(mainStage)
                    .title("Unable to open browser!")
                    .hideAfter(Duration.seconds(5))
                    .text("Please verify your default browser settings.")
                    .showError();
        }
    } // method ends


} // class end
