package com.school.controllers;

import com.school.dao.TeacherDAO;
import com.school.models.SchoolClass;
import com.school.models.User;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.stage.FileChooser;

public class TeacherClassesController {

    @FXML private TableView<SchoolClass> classTable;
    @FXML private TableColumn<SchoolClass, String> colClass, colSubjects, colActions;
    @FXML private TableColumn<SchoolClass, Integer> colStudents;
    @FXML private Label lblTotalClasses, lblTotalStudents;

    private User currentUser;
    private final ObservableList<SchoolClass> classList = FXCollections.observableArrayList();

    public void setCurrentUser(User user) {
        this.currentUser = user;
        loadData();
    }

    @FXML
    private void initialize() {
        colClass.setCellValueFactory(cd -> new javafx.beans.property.SimpleStringProperty(cd.getValue().getName()));
        colStudents.setCellValueFactory(cd -> new javafx.beans.property.SimpleIntegerProperty(cd.getValue().getStudentCount()).asObject());

        colSubjects.setCellValueFactory(cd -> {
            String subjects = TeacherDAO.getSubjectsTaughtString(currentUser != null ? currentUser.getTeacherId() : 0);
            return new javafx.beans.property.SimpleStringProperty(subjects);
        });

        // Action Buttons in Table
        colActions.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) { setGraphic(null); setText(null); }
                else {
                    SchoolClass sc = getTableView().getItems().get(getIndex());

                    Button btnAttend = new Button("Mark Attendance");
                    btnAttend.setStyle("-fx-background-color: #10b981; -fx-text-fill: white; -fx-font-size: 11px; -fx-padding: 4 8; -fx-cursor: hand;");
                    btnAttend.setOnAction(e -> {
                        DashboardController.getInstance().loadView("/fxml/attendance.fxml", c -> {
                            if (c instanceof AttendanceController) ((AttendanceController) c).setCurrentUser(currentUser);
                        });
                    });

                    Button btnRoster = new Button("View Roster");
                    btnRoster.setStyle("-fx-background-color: #1e293b; -fx-text-fill: white; -fx-font-size: 11px; -fx-padding: 4 8; -fx-cursor: hand;");
                    btnRoster.setOnAction(e -> {
                        DashboardController.getInstance().loadView("/fxml/my_students.fxml", c -> {
                            if (c instanceof MyStudentsController) ((MyStudentsController) c).setCurrentUser(currentUser);
                        });
                    });

                    HBox actions = new HBox(5, btnAttend, btnRoster);
                    actions.setAlignment(Pos.CENTER);
                    setGraphic(actions); setText(null);
                }
            }
        });

        classTable.setItems(classList);
    }

    private void loadData() {
        if (currentUser == null) return;

        var classes = TeacherDAO.getClassesForTeacher(currentUser.getTeacherId());
        classList.setAll(classes);

        int totalStudents = 0;
        for (SchoolClass c : classes) totalStudents += c.getStudentCount();

        lblTotalClasses.setText(String.valueOf(classes.size()));
        lblTotalStudents.setText(String.valueOf(totalStudents));
    }

    @FXML
    private void handleViewRoster() {
        DashboardController.getInstance().loadView("/fxml/my_students.fxml", c -> {
            if (c instanceof MyStudentsController) {
                ((MyStudentsController) c).setCurrentUser(currentUser);
            }
        });
    }

    @FXML
    private void handleAttendanceReport() {
        DashboardController.getInstance().loadView("/fxml/attendance.fxml", c -> {
            if (c instanceof AttendanceController) {
                ((AttendanceController) c).setCurrentUser(currentUser);
            }
        });
    }

    @FXML
    private void handleExportPdf() {
        if (classTable.getItems().isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.WARNING, "No classes to export.");
            alert.showAndWait();
            return;
        }

        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Save Class Roster PDF");
        fileChooser.setInitialFileName("Roster_" + currentUser.getUsername() + ".pdf");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("PDF Files", "*.pdf"));

        java.io.File destFile = fileChooser.showSaveDialog(classTable.getScene().getWindow());

        if (destFile != null) {
            com.school.utils.PDFGenerator.exportClassRoster(
                    com.school.dao.SettingsDAO.getSchoolName(),
                    currentUser.getUsername(),
                    classTable.getItems(),
                    destFile
            );

            Alert alert = new Alert(Alert.AlertType.INFORMATION, "PDF exported successfully to:\n" + destFile.getAbsolutePath());
            alert.showAndWait();
        }
    }
}