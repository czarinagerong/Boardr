package com.boardr.controller;

import com.boardr.model.User;
import com.boardr.util.DataManager;
import com.boardr.util.SceneManager;
import com.boardr.util.Session;
import javafx.fxml.FXML;
import javafx.scene.control.*;

public class RegisterController {

    @FXML private TextField nameField;
    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private ToggleButton tenantBtn;
    @FXML private ToggleButton landlordBtn;
    @FXML private Label errorLabel;

    private ToggleGroup roleGroup;

    @FXML
    public void initialize() {
        roleGroup = new ToggleGroup();
        tenantBtn.setToggleGroup(roleGroup);
        landlordBtn.setToggleGroup(roleGroup);
        tenantBtn.setSelected(true);
    }

    @FXML
    private void handleRegister() {
        String name = nameField.getText().trim();
        String email = emailField.getText().trim();
        String password = passwordField.getText();

        if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
            showError("Please fill in all fields.");
            return;
        }

        if (!email.contains("@")) {
            showError("Please enter a valid email address.");
            return;
        }

        if (password.length() < 6) {
            showError("Password must be at least 6 characters.");
            return;
        }

        if (DataManager.emailExists(email)) {
            showError("An account with this email already exists.");
            return;
        }

        Toggle selected = roleGroup.getSelectedToggle();
        String role = (selected == landlordBtn) ? "Landlord" : "Tenant";

        User user = new User(name, email, password, role, "");
        DataManager.registerUser(user);
        Session.setCurrentUser(user);

        if (role.equals("Landlord")) {
            SceneManager.switchTo("/fxml/LandlordDashboard.fxml");
        } else {
            SceneManager.switchTo("/fxml/TenantDashboard.fxml");
        }
    }

    @FXML
    private void goToLogin() {
        SceneManager.switchTo("/fxml/Login.fxml");
    }

    private void showError(String msg) {
        errorLabel.setText(msg);
    }
}
