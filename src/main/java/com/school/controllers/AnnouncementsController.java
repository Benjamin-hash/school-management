package com.school.controllers;

import com.school.dao.AnnouncementDAO;
import com.school.dao.ClassDAO;
import com.school.models.Announcement;
import com.school.models.SchoolClass;
import com.school.models.User;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

public class AnnouncementsController {

    @FXML private TextField titleField;
    @FXML private ComboBox<String> classChoice, priorityChoice;
    @FXML private TextArea messageField;
    @FXML private Label msgLabel;
    @FXML private VBox noticesBox;

    private User currentUser;

    public void setCurrentUser(User user) {
        this.currentUser = user;
        loadNotices();
    }

    @FXML
    private void initialize() {
        priorityChoice.setItems(FXCollections.observableArrayList("Normal", "Important", "Urgent"));
        priorityChoice.setValue("Normal");

        // Load classes for the dropdown
        javafx.collections.ObservableList<String> classes = FXCollections.observableArrayList("School-wide");
        for (SchoolClass c : ClassDAO.getAll()) {
            classes.add(c.getName());
        }
        classChoice.setItems(classes);
        classChoice.setValue("School-wide");
    }

    @FXML
    private void handlePost() {

        if (currentUser == null) {
            msgLabel.setText("Session Error: Please log out and log back in.");
            msgLabel.setStyle("-fx-text-fill: red;");
            return;
        }

        String title = titleField.getText().trim();
        String message = messageField.getText().trim();
        String target = classChoice.getValue();
        String priority = priorityChoice.getValue();

        if (title.isEmpty() || message.isEmpty()) {
            msgLabel.setText("Title and Message are required.");
            msgLabel.setStyle("-fx-text-fill: red;");
            return;
        }

        AnnouncementDAO.insert(title, message, target, priority, currentUser.getId());

        titleField.clear();
        messageField.clear();
        msgLabel.setText("Notice posted successfully!");
        msgLabel.setStyle("-fx-text-fill: #10b981; -fx-font-weight: bold;");

        loadNotices();
    }

    private void loadNotices() {
        noticesBox.getChildren().clear();

        for (Announcement a : AnnouncementDAO.getAll()) {
            VBox card = new VBox(5);
            card.setStyle("-fx-padding: 15; -fx-border-color: #e2e8f0; -fx-border-width: 0 0 0 4; -fx-background-color: #f8fafc; -fx-background-radius: 8;");

            // Top Row: Title and Badges
            HBox topRow = new HBox(10);
            topRow.setAlignment(javafx.geometry.Pos.CENTER_LEFT);

            Label title = new Label(a.getTitle());
            title.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

            Label priority = new Label(a.getPriority());
            if (a.getPriority().equals("Urgent")) priority.setStyle("-fx-background-color: #991b1b; -fx-text-fill: white; -fx-background-radius: 10; -fx-padding: 2 8; -fx-font-size: 10px;");
            else if (a.getPriority().equals("Important")) priority.setStyle("-fx-background-color: #854d0e; -fx-text-fill: white; -fx-background-radius: 10; -fx-padding: 2 8; -fx-font-size: 10px;");
            else priority.setStyle("-fx-background-color: #475569; -fx-text-fill: white; -fx-background-radius: 10; -fx-padding: 2 8; -fx-font-size: 10px;");

            Label target = new Label(a.getTargetClass());
            target.setStyle("-fx-background-color: #e2e8f0; -fx-text-fill: #1e293b; -fx-background-radius: 10; -fx-padding: 2 8; -fx-font-size: 10px;");

            topRow.getChildren().addAll(title, priority, target);

            // Author & Date
            Label meta = new Label(a.getAuthorName() + " • " + a.getTimestamp());
            meta.setStyle("-fx-text-fill: #64748b; -fx-font-size: 12px;");

            // Message
            Label msg = new Label(a.getMessage());
            msg.setStyle("-fx-text-fill: #334155;");
            msg.setWrapText(true);

            card.getChildren().addAll(topRow, meta, msg);
            noticesBox.getChildren().add(card);
        }
    }
}