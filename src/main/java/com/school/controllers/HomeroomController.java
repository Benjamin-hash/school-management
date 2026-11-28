package com.school.controllers;

import com.school.dao.ClassDAO;
import com.school.dao.SubjectDAO;
import com.school.models.SchoolClass;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;

public class HomeroomController {

    // Primary Section
    @FXML private Label lblPrimaryStudents, lblPrimarySubjects;
    @FXML private TableView<SchoolClass> primaryTable;
    @FXML private TableColumn<SchoolClass, String> colPriClass, colPriTeacher, colPriAction;
    @FXML private TableColumn<SchoolClass, Integer> colPriCount;

    // JHS Section
    @FXML private Label lblJhsStudents, lblJhsSubjects;
    @FXML private TableView<SchoolClass> jhsTable;
    @FXML private TableColumn<SchoolClass, String> colJhsClass, colJhsTeacher, colJhsAction;
    @FXML private TableColumn<SchoolClass, Integer> colJhsCount;

    private final ObservableList<SchoolClass> primaryList = FXCollections.observableArrayList();
    private final ObservableList<SchoolClass> jhsList = FXCollections.observableArrayList();

    @FXML
    private void initialize() {
        // --- Setup Primary Table ---
        colPriClass.setCellValueFactory(cd -> new javafx.beans.property.SimpleStringProperty(cd.getValue().getName()));
        colPriCount.setCellValueFactory(cd -> new javafx.beans.property.SimpleIntegerProperty(cd.getValue().getStudentCount()).asObject());
        colPriTeacher.setCellValueFactory(cd -> new javafx.beans.property.SimpleStringProperty(
                cd.getValue().getHomeroomTeacherName() != null ? cd.getValue().getHomeroomTeacherName() : "Not Assigned"));
        setupActionColumn(colPriAction, primaryTable);
        primaryTable.setItems(primaryList);

        // --- Setup JHS Table ---
        colJhsClass.setCellValueFactory(cd -> new javafx.beans.property.SimpleStringProperty(cd.getValue().getName()));
        colJhsCount.setCellValueFactory(cd -> new javafx.beans.property.SimpleIntegerProperty(cd.getValue().getStudentCount()).asObject());
        colJhsTeacher.setCellValueFactory(cd -> new javafx.beans.property.SimpleStringProperty(
                cd.getValue().getHomeroomTeacherName() != null ? cd.getValue().getHomeroomTeacherName() : "Not Assigned"));
        setupActionColumn(colJhsAction, jhsTable);
        jhsTable.setItems(jhsList);

        loadData();
    }

    private void loadData() {
        primaryList.clear();
        jhsList.clear();

        int priStudents = 0;
        int jhsStudents = 0;

        for (SchoolClass c : ClassDAO.getAll()) {
            if (c.getLevel().contains("JHS") || c.getLevel().contains("SS")) {
                jhsList.add(c);
                jhsStudents += c.getStudentCount();
            } else {
                primaryList.add(c);
                priStudents += c.getStudentCount();
            }
        }

        lblPrimaryStudents.setText(String.valueOf(priStudents));
        lblJhsStudents.setText(String.valueOf(jhsStudents));

        // Using SubjectDAO count for the total subjects
        int totalSubjects = SubjectDAO.getAll().size();
        lblPrimarySubjects.setText(String.valueOf(totalSubjects));
        lblJhsSubjects.setText(String.valueOf(totalSubjects));
    }

    // Helper to create the Edit button in the table
    private void setupActionColumn(TableColumn<SchoolClass, String> column, TableView<SchoolClass> table) {
        column.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) { setGraphic(null); setText(null); }
                else {
                    SchoolClass sc = table.getItems().get(getIndex());
                    Button btnEdit = new Button("✎");
                    btnEdit.setStyle("-fx-background-color: transparent; -fx-text-fill: #3b82f6; -fx-font-size: 16px; -fx-cursor: hand;");
                    btnEdit.setOnAction(e -> {
                        // This will trigger the edit class dialog from our AcademicSetupController
                        System.out.println("Edit homeroom for " + sc.getName());
                    });
                    HBox box = new HBox(btnEdit);
                    box.setAlignment(Pos.CENTER);
                    setGraphic(box); setText(null);
                }
            }
        });
    }

    @FXML
    private void handlePrimarySetup() {
        // Can be wired to open the Class dialog or navigate to specific assignment
        System.out.println("Navigate to Primary setup");
    }

    @FXML
    private void handleJhsSetup() {
        // Can be wired to open the Class dialog or navigate to specific assignment
        System.out.println("Navigate to JHS setup");
    }
}