package banking;

import java.sql.SQLException;

import banking.controller.LoginController;
import banking.database.DatabaseInitializer;
import banking.view.LoginView;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage stage) {

        try {
            // Initialize database tables
            DatabaseInitializer.initialize();

            // Create login screen
            LoginView loginView = new LoginView();

            // Build screen
            VBox layout = loginView.createView();

            // Connect login button to controller
            new LoginController(loginView);

            // Display window
            Scene scene = new Scene(layout, 500, 400);

            stage.setTitle("Banking System - Login");
            stage.setScene(scene);
            stage.show();

        } catch (SQLException exception) {

            exception.printStackTrace();

            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Database Initialization Error");
            alert.setHeaderText("Unable to start Banking System");
            alert.setContentText(
                "The database could not be initialized. Check the database connection."
            );
            alert.showAndWait();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
