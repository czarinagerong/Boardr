package com.boardr.controller;

import com.boardr.model.User;
import com.boardr.util.DataManager;
import com.boardr.util.SceneManager;
import com.boardr.util.Session;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class LoginController {

    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private Label errorLabel;

    @FXML
    public void initialize() {
        Stage stage = null;
        // Will be set after scene loads
    }

    @FXML
    private void handleLogin() {
        String email = emailField.getText().trim();
        String password = passwordField.getText();

        if (email.isEmpty() || password.isEmpty()) {
            showError("Please fill in all fields.");
            return;
        }

        User user = DataManager.findUser(email, password);
        if (user == null) {
            showError("Invalid email or password. Try: oni@boardr.com / password123");
            return;
        }

        Session.setCurrentUser(user);

        if (user.getRole().equals("Landlord")) {
            SceneManager.switchTo("/fxml/LandlordDashboard.fxml");
        } else {
            SceneManager.switchTo("/fxml/TenantDashboard.fxml");
        }
    }

    @FXML
    private void goToRegister() {
        SceneManager.switchTo("/fxml/Register.fxml");
    }

    private void showError(String msg) {
        errorLabel.setText(msg);
    }
}
