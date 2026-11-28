package com.school.controllers;

import com.school.dao.ClassDAO;
import com.school.dao.StudentDAO;
import com.school.models.SchoolClass;
import com.school.models.Student;
import com.school.models.User;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;

import java.util.List;

public class StudentsController {

    @FXML private TableView<Student> studentTable;
    @FXML private TableColumn<Student, String> colId, colName, colLevel, colClass, colStatus, colActions;
    @FXML private TextField searchField;
    @FXML private Label lblTotalStudents, lblActiveJhs, lblActivePrimary, lblOwingFees, lblPagination;

    private User currentUser;
    public void setCurrentUser(User user) { this.currentUser = user; }

    private final ObservableList<Student> studentList = FXCollections.observableArrayList();
    private FilteredList<Student> filteredList;

    @FXML
    private void initialize() {
        colId.setCellValueFactory(cd -> new SimpleStringProperty(String.format("ADM-%d-%03d", 2026, cd.getValue().getId())));
        colName.setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().getFirstName() + " " + cd.getValue().getLastName()));

        colLevel.setCellValueFactory(cd -> {
            String className = cd.getValue().getClassName() != null ? cd.getValue().getClassName() : "";
            return new SimpleStringProperty(className.contains("JHS") || className.contains("SS") ? "JHS / Secondary" : "Primary");
        });

        colClass.setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().getClassName() != null ? cd.getValue().getClassName() : "N/A"));

        // Status Badge
        colStatus.setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().getStatus() != null ? cd.getValue().getStatus() : "active"));
        colStatus.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null); setText(null);
                } else {
                    Label badge = new Label(item.toUpperCase());
                    if (item.equalsIgnoreCase("active")) badge.getStyleClass().add("badge-active");
                    else if (item.equalsIgnoreCase("suspended")) badge.getStyleClass().add("badge-suspended");
                    else badge.getStyleClass().add("badge-inactive");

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
                    Student student = getTableView().getItems().get(getIndex());

                    Button btnEdit = new Button("Edit");
                    btnEdit.setStyle("-fx-background-color: #3b82f6; -fx-text-fill: white; -fx-font-size: 11px; -fx-padding: 4 8; -fx-cursor: hand;");
                    btnEdit.setOnAction(e -> handleEdit(student));

                    Button btnView = new Button("View");
                    btnView.setStyle("-fx-background-color: #475569; -fx-text-fill: white; -fx-font-size: 11px; -fx-padding: 4 8; -fx-cursor: hand;");
                    btnView.setOnAction(e -> showStudentDetails(student));

                    // TRANSFER BUTTON
                    Button btnTransfer = new Button("Transfer");
                    btnTransfer.setStyle("-fx-background-color: #f59e0b; -fx-text-fill: white; -fx-font-size: 11px; -fx-padding: 4 8; -fx-cursor: hand;");
                    btnTransfer.setOnAction(e -> handleTransfer(student));

                    Button btnDel = new Button("🗑");
                    btnDel.setStyle("-fx-background-color: #ef4444; -fx-text-fill: white; -fx-font-size: 11px; -fx-padding: 4 8; -fx-cursor: hand;");
                    btnDel.setOnAction(e -> {
                        StudentDAO.delete(student.getId());
                        refreshTable();
                    });

                    HBox actions = new HBox(5, btnEdit, btnView, btnTransfer, btnDel);
                    actions.setAlignment(Pos.CENTER);
                    setGraphic(actions); setText(null);
                }
            }
        });

        filteredList = new FilteredList<>(studentList, p -> true);
        searchField.textProperty().addListener((obs, oldV, newV) -> {
            filteredList.setPredicate(s -> {
                if (newV == null || newV.isEmpty()) return true;
                String lower = newV.toLowerCase();
                return s.getFirstName().toLowerCase().contains(lower) ||
                        s.getLastName().toLowerCase().contains(lower) ||
                        String.valueOf(s.getId()).contains(lower);
            });
        });

        studentTable.setItems(filteredList);
        refreshTable();
    }

    private void refreshTable() {
        studentList.setAll(StudentDAO.getAll());

        int total = studentList.size();
        int jhs = (int) studentList.stream().filter(s -> s.getClassName() != null && s.getClassName().contains("JHS")).count();
        int primary = total - jhs;
        int owing = StudentDAO.getStudentsOwingFees();

        lblTotalStudents.setText(String.valueOf(total));
        lblActiveJhs.setText(String.valueOf(jhs));
        lblActivePrimary.setText(String.valueOf(primary));
        lblOwingFees.setText(String.valueOf(owing));
        lblPagination.setText("Showing 1 to " + total + " of " + total + " students");
    }

    private void showStudentDetails(Student student) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Student Details");
        dialog.setHeaderText("Information for " + student.getFirstName() + " " + student.getLastName());
        dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        grid.add(new Label("Student ID:"), 0, 0);
        grid.add(new Label(String.format("ADM-2026-%03d", student.getId())), 1, 0);

        grid.add(new Label("Full Name:"), 0, 1);
        grid.add(new Label(student.getFirstName() + " " + student.getLastName()), 1, 1);

        grid.add(new Label("Class:"), 0, 2);
        grid.add(new Label(student.getClassName() != null ? student.getClassName() : "Not Assigned"), 1, 2);

        grid.add(new Label("Email:"), 0, 3);
        grid.add(new Label(student.getEmail() != null ? student.getEmail() : "N/A"), 1, 3);

        grid.add(new Label("Phone:"), 0, 4);
        grid.add(new Label(student.getPhone() != null ? student.getPhone() : "N/A"), 1, 4);

        grid.add(new Label("Status:"), 0, 5);
        grid.add(new Label(student.getStatus()), 1, 5);

        dialog.getDialogPane().setContent(grid);
        dialog.showAndWait();
    }

    // --- TRANSFER METHOD ---
    private void handleTransfer(Student student) {
        List<SchoolClass> allClasses = ClassDAO.getAll();
        if (allClasses.isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.WARNING, "No classes available in the system.");
            alert.showAndWait();
            return;
        }

        SchoolClass currentClass = null;
        for (SchoolClass c : allClasses) {
            if (c.getId() == student.getClassId()) {
                currentClass = c;
                break;
            }
        }

        ChoiceDialog<SchoolClass> dialog = new ChoiceDialog<>(
                currentClass != null ? currentClass : allClasses.get(0),
                allClasses
        );
        dialog.setTitle("Transfer Student");
        dialog.setHeaderText("Transferring: " + student.getFirstName() + " " + student.getLastName() +
                "\nCurrent Class: " + student.getClassName());
        dialog.setContentText("Select New Class:");

        dialog.showAndWait().ifPresent(newClass -> {
            if (newClass.getId() != student.getClassId()) {
                StudentDAO.transferClass(student.getId(), newClass.getId());
                refreshTable();
                Alert alert = new Alert(Alert.AlertType.INFORMATION, "Student successfully transferred to " + newClass.getName() + "!");
                alert.showAndWait();
            }
        });
    }

    private void handleEdit(Student student) {
        try {
            javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(getClass().getResource("/fxml/student_dialog.fxml"));
            javafx.scene.Parent root = loader.load();

            StudentDialogController controller = loader.getController();
            controller.setStudentForEdit(student);

            javafx.stage.Stage stage = new javafx.stage.Stage();
            stage.setTitle("Edit Student");
            stage.setScene(new javafx.scene.Scene(root));
            stage.initModality(javafx.stage.Modality.APPLICATION_MODAL);
            stage.showAndWait();

            if (controller.isSaved()) {
                refreshTable();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleAdd() {
        try {
            javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(getClass().getResource("/fxml/student_dialog.fxml"));
            javafx.scene.Parent root = loader.load();

            StudentDialogController controller = loader.getController();

            javafx.stage.Stage stage = new javafx.stage.Stage();
            stage.setTitle("Admit Student");
            stage.setScene(new javafx.scene.Scene(root));
            stage.initModality(javafx.stage.Modality.APPLICATION_MODAL);
            stage.showAndWait();

            if (controller.isSaved()) {
                refreshTable();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}