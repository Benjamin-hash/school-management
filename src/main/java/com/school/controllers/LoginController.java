package com.school.controllers;

import com.school.dao.UserDAO;
import com.school.models.User;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;

public class LoginController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Label errorLabel;

    @FXML private Label schoolNameLabel;

    @FXML private javafx.scene.image.ImageView schoolLogoView;


    @FXML
    private void initialize() {
        // Load dynamic school name
        String schoolName = com.school.dao.SettingsDAO.getSchoolName();
        if (schoolName != null && !schoolName.isEmpty()) {
            schoolNameLabel.setText(schoolName.toUpperCase());
        }

        // Load dynamic school logo
        String logoPath = com.school.dao.SettingsDAO.getSchoolLogoPath();
        if (logoPath != null && new java.io.File(logoPath).exists()) {
            schoolLogoView.setImage(new javafx.scene.image.Image(new java.io.File(logoPath).toURI().toString()));
        } else {
            // Optional: Hide the logo view if no logo is uploaded
            schoolLogoView.setVisible(false);
            schoolLogoView.setManaged(false);
        }
    }

    @FXML
    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText();

        if (username.isEmpty() || password.isEmpty()) {
            errorLabel.setText("Please enter username and password.");
            return;
        }

        User user = UserDAO.findByCredentials(username, password);
        if (user != null) {
            openDashboard(user);
        } else {
            errorLabel.setText("Invalid username or password.");
        }
    }

    private void openDashboard(User user) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/dashboard.fxml"));
            Parent root = loader.load();

            DashboardController controller = loader.getController();
            controller.setCurrentUser(user);   // the whole app branches on this object

            Stage stage = (Stage) usernameField.getScene().getWindow();
            stage.setScene(new Scene(root, 1200, 800));
            stage.setTitle("School Management System");
            stage.setResizable(true);
            stage.centerOnScreen();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }


}