package application;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;
import javafx.scene.Node;
import java.io.*;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/*
 * This class manages all the login logic of the JavaFX application.
 * It tracks login attempts for each user and blocks users who exceed
 * the maximum number of failed attempts for a defined amount of time.
 *
 * The blocking and timing are handled using a background Thread,
 * so the GUI remains responsive while the user is waiting.
 *
 * In this Class we:
 * - Validate user input (email + password format)
 * - Check credentials in users.txt
 * - Count failed attempts per user
 * - Block users temporarily after too many failed attempts
 * - Automatically unblock users after a few seconds
 */

public class LoginController {

    @FXML
    private TextField emailField; // Text field for the user's email input

    @FXML
    private PasswordField passwordField; // Password field for the user's password input

    @FXML
    private Label errorLabel; // Label used to show messages (errors / info) on screen

    // HashMap to track how many failed attempts each user has made
    private Map<String, Integer> failedAttempts = new HashMap<>();

    // HashMap to store the time when each user was blocked
    private Map<String, LocalDateTime> blockTime = new HashMap<>();

    /*
     * This function is called whenever the "Login" button is pressed.
     * It reads the input from the text fields, validates the data,
     * and checks if the user can log in or needs to be blocked.
     */
    @FXML
    void handleLogin(ActionEvent event) {
        String email = emailField.getText().trim();
        String password = passwordField.getText().trim();

        try {
            User user = new User(email, password);

            // Step 1: Validate formats (email and password must be valid syntactically)
            if (!user.isValidEmail(email)) {
                showError("Invalid email format");
                return;
            }
            if (!user.isValidPassword(password)) {
                showError("Invalid password format");
                return;
            }

            // Step 2: Check if this user is currently blocked
            if (isUserBlocked(email)) {
                LocalDateTime releaseTime = blockTime.get(email).plusSeconds(Main.blockSeconds);
                long remaining = java.time.Duration.between(LocalDateTime.now(), releaseTime).getSeconds();

                // If block time has not passed yet → still blocked
                if (remaining > 0) {
                    showError("User blocked. Try again in " + remaining + " seconds.");
                    return;
                } else {
                    // If time passed → unblock and reset attempt counter
                    blockTime.remove(email);
                    failedAttempts.put(email, 0);
                }
            }

            // Step 3: Check if user exists in users.txt file
            if (existsInFile(user)) {
                // Successful login → reset counter and switch to Welcome screen
                failedAttempts.put(email, 0);
                FXMLLoader loader = new FXMLLoader(getClass().getResource("Welcome.fxml"));
                AnchorPane root = loader.load();
                Scene scene = new Scene(root);
                Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
                stage.setTitle("Welcome");
                stage.setScene(scene);
                stage.show();
            } else {
                // Wrong credentials → increase failed attempt counter
                int currentFails = failedAttempts.getOrDefault(email, 0) + 1;
                failedAttempts.put(email, currentFails);

                // If too many failed attempts → block user
                if (currentFails >= Main.maxAttempts) {
                    blockUser(email);
                } else {
                    // Otherwise, show how many attempts remain
                    showError("Wrong email or password. Attempt " + currentFails + "/" + Main.maxAttempts);
                }
            }

        } catch (Exception e) {
            showError(e.getMessage());
        }
    }

    /*
     * Checks whether the given user exists in the users.txt file.
     * The file contains valid email and password pairs separated by spaces.
     *
     * Returns true if the credentials match an existing user.
     */
    private boolean existsInFile(User user) {
        try (BufferedReader reader = new BufferedReader(new FileReader("src/application/users.txt"))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.trim().split("\\s+");
                if (parts.length == 2) {
                    // Compare both email (username) and password
                    if (parts[0].equals(user.getUsername()) && parts[1].equals(user.getPassword())) {
                        return true;
                    }
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return false;
    }

    /*
     * This method blocks a user for a number of seconds
     * after too many failed login attempts.
     *
     * The blocking runs in a background thread, and after the delay
     * the user is automatically unblocked.
     */
    private void blockUser(String email) {
        showError("Too many failed attempts. User blocked for " + Main.blockSeconds + " seconds.");
        blockTime.put(email, LocalDateTime.now());

        Thread unblockThread = new Thread(() -> {
            try {
                // Wait for the blocking duration (in milliseconds)
                Thread.sleep(Main.blockSeconds * 1000);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }

            // After waiting → remove block and reset counter
            blockTime.remove(email);
            failedAttempts.put(email, 0);

            // Update GUI safely from JavaFX thread
            javafx.application.Platform.runLater(() -> {
                errorLabel.setText("User unblocked. You can try again.");
                errorLabel.setStyle("-fx-text-fill: green;");
            });
        });

        unblockThread.setDaemon(true); // So the thread stops when program ends
        unblockThread.start();
    }

    /*
     * Returns true if the given user is currently blocked.
     * A user is considered blocked if their email exists in blockTime map.
     */
    private boolean isUserBlocked(String email) {
        return blockTime.containsKey(email);
    }

    /*
     * Displays an error message on the screen with red text color.
     * Used for invalid inputs, failed logins, and blocking notices.
     */
    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setStyle("-fx-text-fill: red;");
    }
}
