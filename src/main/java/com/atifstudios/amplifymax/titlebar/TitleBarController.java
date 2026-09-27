package com.atifstudios.amplifymax.titlebar;

import javafx.application.Platform;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.css.PseudoClass;
import javafx.fxml.FXML;
import javafx.geometry.Rectangle2D;
import javafx.scene.control.Button;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.paint.Paint;
import javafx.stage.Screen;
import javafx.stage.Stage;
import org.kordamp.ikonli.javafx.FontIcon;

public class TitleBarController {
    @FXML
    Button maximizeBtn, closeBtn;

    @FXML
    HBox titleBarPane;

    private Stage mainStage;
    private BorderPane homePane;
    private final DoubleProperty xOffset = new SimpleDoubleProperty();
    private final DoubleProperty yOffset = new SimpleDoubleProperty();

    private boolean isMaximized = false;
    private double prevX;
    private double prevY;
    private double prevWidth;
    private double prevHeight;

    private static final PseudoClass MAXIMIZED_PSEUDO = PseudoClass.getPseudoClass("maximized");
    private static final PseudoClass MAXIMIZED_PSEUDO_BUTTON = PseudoClass.getPseudoClass("maximizedButton");
    private static final PseudoClass MAXIMIZED_PSEUDO_TITLE_BAR = PseudoClass.getPseudoClass("maximizedTitleBar");

    public void setStage(Stage mainStage) {
        this.mainStage = mainStage;
        storeStageSize();
    } // method ends

    public void setHomePane(BorderPane homePane) {
        this.homePane = homePane;
    }

    @FXML
    public void handleMinimizeButton() {
        Minimize.customMinimizeAnimation(mainStage);
    } // method ends

    @FXML
    public void handleMaximize() {
        // Toggle the stage state
        resizeScreen(isMaximized);

        // Update icons based on new state
        String iconString = isMaximized ? "far-window-maximize" : "far-window-restore";
        FontIcon maximize = new FontIcon(iconString);
        maximize.setIconSize(12);
        maximize.setIconColor(Paint.valueOf("#ffffff"));
        maximizeBtn.setGraphic(maximize);

        // Smoothly apply the CSS pseudo-class state
        homePane.pseudoClassStateChanged(MAXIMIZED_PSEUDO, !isMaximized); // trouble
        closeBtn.pseudoClassStateChanged(MAXIMIZED_PSEUDO_BUTTON, !isMaximized);
        titleBarPane.pseudoClassStateChanged(MAXIMIZED_PSEUDO_TITLE_BAR, !isMaximized);

        isMaximized = !isMaximized; // Reassign the inverted value back to the variable for UI update
    } // method ends

    @FXML
    public void handleCloseButton() {
        mainStage.close();
    } // method ends

    @FXML
    public void handleMousePressed(MouseEvent event) {
        xOffset.set(event.getSceneX());
        yOffset.set(event.getSceneY());
    } // method ends

    @FXML
    public void handleMouseDragged(MouseEvent event) {
        mainStage.setX(event.getScreenX() - xOffset.get());
        mainStage.setY(event.getScreenY() - yOffset.get());
    } // method ends

    private void resizeScreen(boolean maximized) {
        if (!maximized) {
            Screen screen = Screen.getPrimary();
            Rectangle2D bounds = screen.getVisualBounds();
            mainStage.setX(bounds.getMinX());
            mainStage.setY(bounds.getMinY());
            mainStage.setWidth(bounds.getWidth());
            mainStage.setHeight(bounds.getHeight());
        } else {
            mainStage.setX(prevX);
            mainStage.setY(prevY);
            mainStage.setWidth(prevWidth);
            mainStage.setHeight(prevHeight);
        }
    } // method ends

    private void storeStageSize() {
        // store the stage size
        Platform.runLater(() -> {
            prevX = mainStage.getX();
            prevY = mainStage.getY();
            prevWidth = mainStage.getWidth();
            prevHeight = mainStage.getHeight();
        });
    } // method ends

} // class ends
