package com.school.controllers;

import com.school.dao.SettingsDAO;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;

public class SettingsController {

    @FXML private TextField yearField;
    @FXML private ComboBox<Integer> termChoice;
    @FXML private Label msgLabel;
    @FXML private TextField schoolNameField, schoolEmailField, schoolAddressField;
    @FXML private javafx.scene.control.DatePicker termStartDate, termEndDate;

    @FXML
    private void initialize() {
        termChoice.setItems(FXCollections.observableArrayList(1, 2, 3));
        yearField.setText(SettingsDAO.getActiveYear());
        termChoice.setValue(SettingsDAO.getActiveTerm());

        termStartDate.setValue(java.time.LocalDate.parse(SettingsDAO.getActiveYear().split("/")[0] + "-09-01"));
        // Load Profile Data
        schoolNameField.setText(SettingsDAO.getSchoolName());
        schoolEmailField.setText(SettingsDAO.getSchoolEmail());
        schoolAddressField.setText(SettingsDAO.getSchoolAddress());

        // Load Term Dates (If you don't have this in DB yet, just set to today)
        termStartDate.setValue(java.time.LocalDate.now());
        termEndDate.setValue(java.time.LocalDate.now().plusMonths(3));
    }

    @FXML
    private void handleSaveProfile() {
        String name = schoolNameField.getText().trim();
        String email = schoolEmailField.getText().trim();
        String address = schoolAddressField.getText().trim();

        if (name.isEmpty()) {
            msgLabel.setText("School Name cannot be empty.");
            msgLabel.setStyle("-fx-text-fill: red;");
            return;
        }

        SettingsDAO.updateProfile(name, email, address);

        // REFRESH THE TOP BAR INSTANTLY
        if (DashboardController.getInstance() != null) {
            DashboardController.getInstance().loadSchoolProfile();
        }

        msgLabel.setText("School Profile updated successfully!");
        msgLabel.setStyle("-fx-text-fill: #10b981; -fx-font-weight: bold;");
    }

    @FXML
    private void handleUploadLogo() {
        javafx.stage.FileChooser fileChooser = new javafx.stage.FileChooser();
        fileChooser.setTitle("Select School Logo");
        fileChooser.getExtensionFilters().add(new javafx.stage.FileChooser.ExtensionFilter("Images", "*.png", "*.jpg", "*.jpeg"));

        java.io.File selectedFile = fileChooser.showOpenDialog(schoolNameField.getScene().getWindow());

        if (selectedFile != null) {
            try {
                // Create a hidden folder in the user's home directory to store the logo
                String appFolder = System.getProperty("user.home") + java.io.File.separator + ".school_mgmt";
                java.io.File folder = new java.io.File(appFolder);
                if (!folder.exists()) folder.mkdirs();

                // Copy the image to that folder
                java.io.File destFile = new java.io.File(appFolder + java.io.File.separator + "logo" + getFileExtension(selectedFile));
                java.nio.file.Files.copy(selectedFile.toPath(), destFile.toPath(), java.nio.file.StandardCopyOption.REPLACE_EXISTING);

                // Save path to DB
                SettingsDAO.updateLogoPath(destFile.getAbsolutePath());

                // Refresh the top bar
                if (DashboardController.getInstance() != null) {
                    DashboardController.getInstance().loadSchoolProfile();
                }

                msgLabel.setText("Logo uploaded and updated successfully!");
                msgLabel.setStyle("-fx-text-fill: #10b981; -fx-font-weight: bold;");

            } catch (Exception e) {
                msgLabel.setText("Error uploading logo: " + e.getMessage());
                msgLabel.setStyle("-fx-text-fill: red;");
            }
        }
    }

    // Helper to get file extension
    private String getFileExtension(java.io.File file) {
        String name = file.getName();
        int lastIndexOf = name.lastIndexOf(".");
        if (lastIndexOf == -1) return "";
        return name.substring(lastIndexOf);
    }

    @FXML
    private void handleUpdateRules() {
        msgLabel.setText("Billing rules updated successfully! (Demo)");
        msgLabel.setStyle("-fx-text-fill: #10b981; -fx-font-weight: bold;");
    }

    @FXML
    private void handleSave() {
        String year = yearField.getText().trim();
        Integer term = termChoice.getValue();

        if (year.isEmpty() || term == null) {
            msgLabel.setText("Please fill in all fields.");
            msgLabel.setStyle("-fx-text-fill: red;");
            return;
        }

        SettingsDAO.updateSettings(year, term);

        msgLabel.setText("Global settings updated successfully! Teachers will now see Term " + term + " (" + year + ").");
        msgLabel.setStyle("-fx-text-fill: #10b981; -fx-font-weight: bold;");
    }

    @FXML
    private void handleBackup() {
        File sourceFile = new File(System.getProperty("user.home") + File.separator + "school.db");
        if (!sourceFile.exists()) {
            sourceFile = new File("school.db"); // Fallback for dev
        }

        if (!sourceFile.exists()) {
            msgLabel.setText("Database file not found.");
            msgLabel.setStyle("-fx-text-fill: red;");
            return;
        }

        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Save Database Backup");
        fileChooser.setInitialFileName("school_backup_" + LocalDate.now() + ".db");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("SQLite Database", "*.db"));

        File destFile = fileChooser.showSaveDialog(new Stage());

        if (destFile != null) {
            try {
                Files.copy(sourceFile.toPath(), destFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
                msgLabel.setText("Backup saved successfully to: " + destFile.getName());
                msgLabel.setStyle("-fx-text-fill: #10b981; -fx-font-weight: bold;");
            } catch (Exception e) {
                msgLabel.setText("Error saving backup: " + e.getMessage());
                msgLabel.setStyle("-fx-text-fill: red;");
                e.printStackTrace();
            }
        }
    }

    @FXML
    private void handleRestoreBackup() {
        javafx.stage.FileChooser fileChooser = new javafx.stage.FileChooser();
        fileChooser.setTitle("Select Database Backup");
        fileChooser.getExtensionFilters().add(new javafx.stage.FileChooser.ExtensionFilter("SQLite Database", "*.db"));

        java.io.File sourceFile = fileChooser.showOpenDialog(new javafx.stage.Stage());

        if (sourceFile != null) {
            try {
                java.io.File destFile = new java.io.File(System.getProperty("user.home") + java.io.File.separator + "school.db");
                java.nio.file.Files.copy(sourceFile.toPath(), destFile.toPath(), java.nio.file.StandardCopyOption.REPLACE_EXISTING);

                Alert alert = new Alert(Alert.AlertType.INFORMATION, "Backup restored successfully!\nThe app will now close so the changes can take effect. Please restart the app.");
                alert.showAndWait();
                System.exit(0); // Force close to reload DB
            } catch (Exception e) {
                msgLabel.setText("Error restoring backup: " + e.getMessage());
                msgLabel.setStyle("-fx-text-fill: red;");
            }
        }
    }

    // --- THIS FIXES THE MISSING ADMIN BUTTONS ---

    @FXML
    private void handleUserAccounts() {
        DashboardController.getInstance().loadView("/fxml/user_accounts.fxml", controller -> {
            if (controller instanceof UserAccountController) {
                ((UserAccountController) controller).setCurrentUser(DashboardController.getInstance().getCurrentUser());
            }
        });
    }

    @FXML
    private void handleFeeSetup() {
        DashboardController.getInstance().loadView("/fxml/fee_structures.fxml", null);
    }
}