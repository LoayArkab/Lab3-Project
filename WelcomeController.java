package application;

import javafx.fxml.FXML;
import javafx.scene.control.Label;

/*
 * This controller manages the Welcome screen.
 * It simply displays a "Welcome" message when the user logs in successfully.
 *
 */
public class WelcomeController {

    @FXML
    private Label welcomeLabel;  // label in the Welcome.fxml

    public void initialize() {
        // Set the text of the label when the scene loads
        welcomeLabel.setText("Welcome");
    }
}
