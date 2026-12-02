package com.school.controllers;

import com.school.dao.ClassDAO;
import com.school.dao.ClassSubjectDAO;
import com.school.dao.GradeDAO;
import com.school.dao.SettingsDAO;
import com.school.dao.SubjectDAO;
import com.school.dao.TeacherDAO;
import com.school.models.GradeRecord;
import com.school.models.SchoolClass;
import com.school.models.Subject;
import com.school.models.User;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.TextFieldTableCell;
import javafx.util.converter.DoubleStringConverter;

public class GradeController {

    @FXML private ComboBox<SchoolClass> classChoice;
    @FXML private ComboBox<Subject> subjectChoice;
    @FXML private ComboBox<Integer> termChoice;
    @FXML private Label msgLabel;

    @FXML private TableView<GradeRecord> gradeTable;
    @FXML private TableColumn<GradeRecord, String> colId, colName, colGrade;
    @FXML private TableColumn<GradeRecord, Double> colClassScore, colExamScore;
    @FXML private TableColumn<GradeRecord, String> colTotal;

    private User currentUser;
    private final ObservableList<GradeRecord> gradeList = FXCollections.observableArrayList();

    public void setCurrentUser(User user) {
        this.currentUser = user;
        loadClasses();
    }

    @FXML
    private void initialize() {
        termChoice.setItems(FXCollections.observableArrayList(1, 2, 3));
        termChoice.setValue(SettingsDAO.getActiveTerm());

        // Create a custom converter that formats to 1 decimal place
        javafx.util.StringConverter<Double> formattedConverter = new javafx.util.StringConverter<>() {
            @Override
            public String toString(Double value) {
                return value == null ? "" : String.format("%.1f", value);
            }
            @Override
            public Double fromString(String string) {
                try {
                    return Double.parseDouble(string);
                } catch (NumberFormatException e) {
                    return 0.0;
                }
            }
        };

        // Setup Table Columns
        colId.setCellValueFactory(cd -> new SimpleStringProperty(String.format("ADM-2026-%03d", cd.getValue().getStudentId())));
        colName.setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().getStudentName()));

        // Editable Class Score
        colClassScore.setCellValueFactory(cd -> new SimpleObjectProperty<>(cd.getValue().getClassScore()));
        colClassScore.setCellFactory(TextFieldTableCell.forTableColumn(formattedConverter)); // <-- Use custom converter
        colClassScore.setOnEditCommit(event -> {
            event.getRowValue().setClassScore(event.getNewValue());
            gradeTable.refresh();
        });

        // Editable Exam Score
        colExamScore.setCellValueFactory(cd -> new SimpleObjectProperty<>(cd.getValue().getExamScore()));
        colExamScore.setCellFactory(TextFieldTableCell.forTableColumn(formattedConverter)); // <-- Use custom converter
        colExamScore.setOnEditCommit(event -> {
            event.getRowValue().setExamScore(event.getNewValue());
            gradeTable.refresh();
        });

        // Format the Total Score column as well so it looks clean
        colTotal.setCellValueFactory(cd -> new SimpleStringProperty(String.format("%.1f", cd.getValue().getTotalScore())));
        colGrade.setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().getGradeLetter()));

        gradeTable.setItems(gradeList);

        // Listeners
        classChoice.getSelectionModel().selectedItemProperty().addListener((obs, oldV, newV) -> {
            loadSubjects();
            loadGrades();
        });
        subjectChoice.getSelectionModel().selectedItemProperty().addListener((obs, oldV, newV) -> loadGrades());
        termChoice.getSelectionModel().selectedItemProperty().addListener((obs, oldV, newV) -> loadGrades());
    }

    private void loadClasses() {
        if ("ADMIN".equals(currentUser.getRole())) {
            classChoice.setItems(FXCollections.observableArrayList(ClassDAO.getAll()));
        } else {
            classChoice.setItems(FXCollections.observableArrayList(TeacherDAO.getClassesForTeacher(currentUser.getTeacherId())));
        }
        if (!classChoice.getItems().isEmpty()) classChoice.getSelectionModel().selectFirst();
    }

    private void loadSubjects() {
        SchoolClass selectedClass = classChoice.getValue();
        if (selectedClass == null) { subjectChoice.getItems().clear(); return; }

        if ("ADMIN".equals(currentUser.getRole())) {
            subjectChoice.setItems(FXCollections.observableArrayList(SubjectDAO.getAll()));
        } else {
            subjectChoice.setItems(FXCollections.observableArrayList(
                    ClassSubjectDAO.getSubjectsForTeacherInClass(currentUser.getTeacherId(), selectedClass.getId())
            ));
        }
        if (!subjectChoice.getItems().isEmpty()) subjectChoice.getSelectionModel().selectFirst();
    }

    private void loadGrades() {
        SchoolClass c = classChoice.getValue();
        Subject s = subjectChoice.getValue();
        Integer t = termChoice.getValue();

        if (c == null || s == null || t == null) { gradeList.clear(); return; }

        String year = SettingsDAO.getActiveYear();
        gradeList.setAll(GradeDAO.getGradesForClass(c.getId(), s.getId(), t, year));
        msgLabel.setText("");
    }

    @FXML
    private void handleSave() {
        if (gradeList.isEmpty() || subjectChoice.getValue() == null) return;

        Subject s = subjectChoice.getValue();
        int term = termChoice.getValue();
        String year = SettingsDAO.getActiveYear();

        for (GradeRecord record : gradeList) {
            // Save the TOTAL score to the database
            GradeDAO.saveGrade(record.getStudentId(), s.getId(), term, year, record.getClassScore(), record.getExamScore(), record.getTotalScore(), currentUser.getId());

            com.school.dao.AuditDAO.log(currentUser.getId(), "GRADE_UPDATE",
                    "Updated " + s.getName() + " total score for " + record.getStudentName() + " to " + record.getTotalScore());
        }

        msgLabel.setText("Grades saved successfully!");
        msgLabel.setStyle("-fx-text-fill: #10b981; -fx-font-weight: bold;");
    }
}