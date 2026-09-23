package com.atifstudios.amplifymax;

import com.atifstudios.amplifymax.database.DatabaseManager;
import com.atifstudios.amplifymax.titlebar.TitleBarController;
import io.github.palexdev.materialfx.theming.JavaFXThemes;
import io.github.palexdev.materialfx.theming.MaterialFXStylesheets;
import io.github.palexdev.materialfx.theming.UserAgentBuilder;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Objects;
import java.util.logging.LogManager;

public class Main extends Application {
    protected HomeController homeController;
    protected TitleBarController titleBarController;

    @Override
    public void start(Stage stage) throws IOException {
        // Initialize the database
        DatabaseManager.initializeDatabase();

        UserAgentBuilder.builder()
                .themes(JavaFXThemes.MODENA)
                .themes(MaterialFXStylesheets.forAssemble(true))
                .setDeploy(true)
                .setResolveAssets(true)
                .build()
                .setGlobal();

        // Load FXML file
        FXMLLoader fxmlLoader = new FXMLLoader(Main.class.getResource("HomeScene.fxml"));
        Parent root = fxmlLoader.load();

        // Get controllers
        homeController = fxmlLoader.getController();
        titleBarController = homeController.getTitleBarController();

        Image icon = new Image(Objects.requireNonNull(getClass().getResourceAsStream("/assets/logo.png")));
        stage.getIcons().add(icon);
        stage.setTitle("AmplifyMax");

        Scene scene = new Scene(root);
        scene.setFill(Color.TRANSPARENT);
        stage.initStyle(StageStyle.TRANSPARENT);
        stage.setScene(scene);
        stage.show();

        titleBarController.setStage(stage);
        homeController.setMainStage(stage);

        // Check command-line arguments
        List<String> rawArgs = getParameters().getRaw();
        if (!rawArgs.isEmpty()) {
            String filePath = rawArgs.getFirst();
            File musicFile = new File(filePath);

            if (musicFile.exists() && musicFile.isFile()) {
                homeController.cliMusicLoader(musicFile);
            }
        } // if ends

    } // method ends

    public static void main(String[] args) {
        try (InputStream is = Main.class.getResourceAsStream("/logging.properties")){
            if (is != null) LogManager.getLogManager().readConfiguration(is);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        launch(args);
    }
} // class ends