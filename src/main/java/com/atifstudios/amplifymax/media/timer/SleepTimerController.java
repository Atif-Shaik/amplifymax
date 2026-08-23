package com.atifstudios.amplifymax.media.timer;

import com.atifstudios.amplifymax.media.MediaController;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleGroup;
import javafx.stage.Stage;
import javafx.util.Duration;

public class SleepTimerController {
    @FXML
    private ToggleGroup time;

    @FXML
    private Label timerLabel;

    private Stage stage;
    private MediaController controller;
    private SimpleStringProperty Timer;
    private boolean isTimerSet = false;
    private Timeline timeline;
    private int totalSeconds, timeInMinutes, counting = 0;

    public void initialize() {
        Timer = new SimpleStringProperty("Timer has not set");
        timerLabel.textProperty().bind(Timer);

        time.selectedToggleProperty().addListener((obs, oldToggle, newToggle) -> {
            if (!isTimerSet) {
                if (newToggle != null) {
                    var timer = newToggle.getUserData();
                    int value = (int) timer;
                    Timer.set(String.format("%dm left", value));
                }
            }
        });
    } // ends

    public void setStage(Stage stage) {
        this.stage = stage;
        this.stage.setOnCloseRequest(e->{
            if (!isTimerSet) {
                Timer.set("Timer has not set");
                time.selectToggle(null);
            }
        });
    } // end

    public void setController(MediaController controller) {
        this.controller = controller;
    } // end

    @FXML
    public void handleCancelButton() {
        if (!isTimerSet) {
            Timer.set("Timer has not set");
            time.selectToggle(null);
        }
        stage.close();
    } // end

    @FXML
    public void handleSetTimerButton() {
        stopLastTimer();
        var selectedTime = time.getSelectedToggle();
        if (selectedTime != null) {
            isTimerSet = true;
            timeInMinutes = (int) selectedTime.getUserData();
            totalSeconds = timeInMinutes * 60;
            Timer.set(String.format("%dm left", timeInMinutes));

            startTimer();
            controller.setTimerIconColor("#4d4dff");
            controller.showSleepTimerConfirmation(timeInMinutes);
            stage.close();
        } // end
    } // end

    @FXML
    public void handleStopTimerButton() {
        if (isTimerSet) {
            stopLastTimer();
            Timer.set("Timer has not set");
            time.selectToggle(null);
            controller.setTimerIconColor("#ffffff");
            isTimerSet = false;
        }
    } // method ends

    private void startTimer() {
        timeline = new Timeline(new KeyFrame(Duration.seconds(1), event -> {
            counting++;
            if (counting % 60 == 0) {
                timeInMinutes--;
                Timer.set(String.format("%dm left", timeInMinutes));
            }
        }));

        timeline.setOnFinished(event -> {
            Timer.set("Timer has not set");
            isTimerSet = false;
            controller.setTimerIconColor("#ffffff");
            controller.stopMusic(); // stops music
        });

        timeline.setCycleCount(totalSeconds);
        timeline.play();
    } // method ends

    private void stopLastTimer() {
        if (timeline != null) {
            timeline.stop();
            timeline.getKeyFrames().clear();
            timeline = null;
        }
    } // method ends

} // class ends
