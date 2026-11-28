package com.school.controllers;

import com.school.dao.TeacherDAO;
import com.school.models.Teacher;
import com.school.models.User;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;

public class TeacherController {

    @FXML private TableView<Teacher> teacherTable;
    @FXML private TableColumn<Teacher, String> colId, colName, colDepartment, colClasses, colStatus, colActions;
    @FXML private TextField searchField;
    @FXML private Label lblTotalTeachers, lblActiveTeachers, lblJhsTeachers, lblPrimaryTeachers, lblPagination;

    private User currentUser;
    public void setCurrentUser(User user) { this.currentUser = user; }

    private final ObservableList<Teacher> teacherList = FXCollections.observableArrayList();
    private FilteredList<Teacher> filteredList;

    @FXML
    private void initialize() {
        // Adjust column widths so they look balanced
        colId.setPrefWidth(100);
        colName.setPrefWidth(150);
        colDepartment.setPrefWidth(250);
        colClasses.setPrefWidth(200);
        colStatus.setPrefWidth(100);
        colActions.setPrefWidth(150);

        colId.setCellValueFactory(cd -> new javafx.beans.property.SimpleStringProperty(String.format("T-2026-%03d", cd.getValue().getId())));
        colName.setCellValueFactory(cd -> new javafx.beans.property.SimpleStringProperty(cd.getValue().getFirstName() + " " + cd.getValue().getLastName()));

        // Fetch dynamic subjects and classes
        colDepartment.setCellValueFactory(cd -> new javafx.beans.property.SimpleStringProperty(TeacherDAO.getSubjectsTaughtString(cd.getValue().getId())));
        colClasses.setCellValueFactory(cd -> new javafx.beans.property.SimpleStringProperty(TeacherDAO.getClassesTaughtString(cd.getValue().getId())));

        // --- ADD TOOLTIPS TO SHOW TRUNCATED TEXT ---
        colDepartment.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty ? null : item);
                if (!empty && item != null) {
                    Tooltip tooltip = new Tooltip(item);
                    tooltip.setWrapText(true);
                    tooltip.setMaxWidth(300);
                    setTooltip(tooltip);
                } else {
                    setTooltip(null);
                }
            }
        });

        colClasses.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty ? null : item);
                if (!empty && item != null) {
                    Tooltip tooltip = new Tooltip(item);
                    tooltip.setWrapText(true);
                    tooltip.setMaxWidth(300);
                    setTooltip(tooltip);
                } else {
                    setTooltip(null);
                }
            }
        });

        // Status Badge
        colStatus.setCellValueFactory(cd -> new javafx.beans.property.SimpleStringProperty("Active"));
        colStatus.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null); setText(null);
                } else {
                    Label badge = new Label(item.toUpperCase());
                    badge.getStyleClass().add("badge-active");
                    setGraphic(badge);
                    setText(null);
                    setAlignment(Pos.CENTER);
                }
            }
        });

        // Action Buttons
        colActions.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null); setText(null);
                } else {
                    Teacher teacher = getTableView().getItems().get(getIndex());

                    Button btnEdit = new Button("Edit");
                    btnEdit.setStyle("-fx-background-color: #3b82f6; -fx-text-fill: white; -fx-font-size: 11px; -fx-padding: 4 8; -fx-cursor: hand;");
                    btnEdit.setOnAction(e -> showTeacherDialog(teacher, true));

                    Button btnView = new Button("View");
                    btnView.setStyle("-fx-background-color: #475569; -fx-text-fill: white; -fx-font-size: 11px; -fx-padding: 4 8; -fx-cursor: hand;");
                    btnView.setOnAction(e -> showTeacherDialog(teacher, false));

                    Button btnDel = new Button("🗑");
                    btnDel.setStyle("-fx-background-color: #ef4444; -fx-text-fill: white; -fx-font-size: 11px; -fx-padding: 4 8; -fx-cursor: hand;");
                    btnDel.setOnAction(e -> {
                        TeacherDAO.delete(teacher.getId());
                        refreshTable();
                    });

                    HBox actions = new HBox(5, btnEdit, btnView, btnDel);
                    actions.setAlignment(Pos.CENTER);
                    setGraphic(actions); setText(null);
                }
            }
        });

        // Search
        filteredList = new FilteredList<>(teacherList, p -> true);
        searchField.textProperty().addListener((obs, oldV, newV) -> {
            filteredList.setPredicate(t -> {
                if (newV == null || newV.isEmpty()) return true;
                String lower = newV.toLowerCase();
                return t.getFirstName().toLowerCase().contains(lower) ||
                        t.getLastName().toLowerCase().contains(lower) ||
                        t.getEmail().toLowerCase().contains(lower);
            });
        });

        teacherTable.setItems(filteredList);
        refreshTable();
    }

    private void refreshTable() {
        teacherList.setAll(TeacherDAO.getAll());

        int total = teacherList.size();
        int jhs = 0, primary = 0;

        for (Teacher t : teacherList) {
            String classes = TeacherDAO.getClassesTaughtString(t.getId());
            if (classes.contains("JHS") || classes.contains("SS")) jhs++;
            else if (!classes.equals("None")) primary++;
        }

        lblTotalTeachers.setText(String.valueOf(total));
        lblActiveTeachers.setText(String.valueOf(total));
        lblJhsTeachers.setText(String.valueOf(jhs));
        lblPrimaryTeachers.setText(String.valueOf(primary));
        lblPagination.setText("Showing 1 to " + total + " of " + total + " teachers");
    }

    @FXML
    private void handleAdd() {
        showTeacherDialog(null, true);
    }

    private void showTeacherDialog(Teacher teacher, boolean isEditable) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle(teacher == null ? "Add New Teacher" : (isEditable ? "Edit Teacher" : "Teacher Details"));
        dialog.setHeaderText(teacher != null ? teacher.getFirstName() + " " + teacher.getLastName() : "Create New Teacher");

        if (isEditable) {
            ButtonType saveBtn = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
            dialog.getDialogPane().getButtonTypes().addAll(saveBtn, ButtonType.CANCEL);
        } else {
            dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
        }

        GridPane grid = new GridPane();
        grid.setHgap(10); grid.setVgap(10);
        grid.setPadding(new Insets(20));

        TextField fnField = new TextField(teacher != null ? teacher.getFirstName() : "");
        TextField lnField = new TextField(teacher != null ? teacher.getLastName() : "");
        TextField emailField = new TextField(teacher != null ? teacher.getEmail() : "");
        TextField phoneField = new TextField(teacher != null ? teacher.getPhone() : "");

        TextField userField = new TextField();
        PasswordField passField = new PasswordField();

        if (!isEditable) {
            fnField.setEditable(false); lnField.setEditable(false);
            emailField.setEditable(false); phoneField.setEditable(false);
        }

        int row = 0;
        grid.add(new Label("First Name:"), 0, row); grid.add(fnField, 1, row++);
        grid.add(new Label("Last Name:"), 0, row); grid.add(lnField, 1, row++);
        grid.add(new Label("Email:"), 0, row); grid.add(emailField, 1, row++);
        grid.add(new Label("Phone:"), 0, row); grid.add(phoneField, 1, row++);

        if (teacher == null) {
            grid.add(new Label("Username:"), 0, row); grid.add(userField, 1, row++);
            grid.add(new Label("Password:"), 0, row); grid.add(passField, 1, row++);
        } else {
            // Show Subjects and Classes inside the dialog as read-only text boxes
            String subjects = TeacherDAO.getSubjectsTaughtString(teacher.getId());
            String classes = TeacherDAO.getClassesTaughtString(teacher.getId());

            TextArea subjArea = new TextArea(subjects);
            subjArea.setWrapText(true);
            subjArea.setEditable(false);
            subjArea.setPrefRowCount(2);

            TextArea classArea = new TextArea(classes);
            classArea.setWrapText(true);
            classArea.setEditable(false);
            classArea.setPrefRowCount(2);

            grid.add(new Label("Subjects:"), 0, row); grid.add(subjArea, 1, row++);
            grid.add(new Label("Classes:"), 0, row); grid.add(classArea, 1, row++);
        }

        dialog.getDialogPane().setContent(grid);

        dialog.showAndWait().ifPresent(res -> {
            if (res.getButtonData() == ButtonBar.ButtonData.OK_DONE) {
                if (teacher == null) {
                    TeacherDAO.insertTeacherWithUser(fnField.getText(), lnField.getText(), emailField.getText(), phoneField.getText(), userField.getText(), passField.getText());
                } else {
                    Teacher updated = new Teacher(teacher.getId(), fnField.getText(), lnField.getText(), emailField.getText(), phoneField.getText());
                    TeacherDAO.update(updated);
                }
                refreshTable();
            }
        });
    }
}