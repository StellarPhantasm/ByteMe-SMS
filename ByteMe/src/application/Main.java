package application;

import database.DatabaseInitializer;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Rectangle2D;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Screen;
import javafx.stage.Stage;

public class Main extends Application {
    @Override
    public void start(Stage primaryStage) {
        try {
            // Run automatic preloading database migrations
            DatabaseInitializer.initialize();

            Parent root = FXMLLoader.load(getClass().getResource("/view/Login.fxml"));
            Scene scene = new Scene(root);

            primaryStage.setTitle("ByteMe Student Management Desktop App v1.2 - UI Update");
            primaryStage.setScene(scene);

            // Keep the false/true toggle
            primaryStage.setMaximized(false);
            primaryStage.setMaximized(true);

            // Ensure centered even after maximize
            primaryStage.centerOnScreen();

            primaryStage.show();
        } catch(Exception e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
