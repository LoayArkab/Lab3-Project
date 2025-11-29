package application;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.scene.Parent;

/*

 * This program starts the JavaFX application and reads
 * two command-line arguments:
 *   n = max number of allowed login attempts
 *   t = number of seconds to block a user after too many failed logins.
 *
 * Example:
 *   java Main 3 10
 *   allows 3 login attempts, blocks for 10 seconds
 */

public class Main extends Application {

    public static int maxAttempts = 3;    // default value
    public static int blockSeconds = 10;  // default value

    @Override
    public void start(Stage primaryStage) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("Login.fxml"));
            Scene scene = new Scene(root);
            primaryStage.setTitle("Login");
            primaryStage.setScene(scene);
            primaryStage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        // Read parameters from command line
        if (args.length == 2) {
            try {
                maxAttempts = Integer.parseInt(args[0]);
                blockSeconds = Integer.parseInt(args[1]);
                System.out.println("Parameters loaded: maxAttempts=" + maxAttempts + ", blockSeconds=" + blockSeconds);
            } catch (NumberFormatException e) {
                System.out.println("Invalid arguments. Using default: 3 attempts, 10 seconds block.");
            }
        } else {
            System.out.println("Usage: java Main <maxAttempts> <blockSeconds>");
            System.out.println("Using default: 3 attempts, 10 seconds block.");
        }

        launch(args);
    }
}
