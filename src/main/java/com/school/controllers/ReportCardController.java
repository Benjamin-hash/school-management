package com.school.controllers;

import com.school.dao.*;
import com.school.models.*;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.print.PrinterJob;
import javafx.scene.control.*;
import javafx.util.StringConverter;

import java.util.List;

public class ReportCardController {

    @FXML private ComboBox<SchoolClass> classChoice;
    @FXML private ComboBox<Student> studentChoice;
    @FXML private ComboBox<Integer> termChoice;
    @FXML private Label studentNameLabel, studentIdLabel;
    @FXML private Label averageLabel, totalGradedLabel, overallGradeLabel;
    @FXML private Label attendancePresent, attendanceAbsent;
    @FXML private Label schoolNameLabel;
    // THESE ARE THE TEXTAREAS FROM FXML
    @FXML private TextArea teacherRemarkField, headmasterRemarkField;

    @FXML private TableView<ReportCardRow> reportTable;
    @FXML private TableColumn<ReportCardRow, String> colSubject, colGrade;
    @FXML private TableColumn<ReportCardRow, String> colClassScore, colExamScore, colTotal;

    private User currentUser;
    private final ObservableList<ReportCardRow> reportList = FXCollections.observableArrayList();

    public void setCurrentUser(User user) {
        this.currentUser = user;
        Platform.runLater(this::loadClasses);
    }

    @FXML
    private void initialize() {
        termChoice.setItems(FXCollections.observableArrayList(1, 2, 3));
        termChoice.setValue(SettingsDAO.getActiveTerm());
        schoolNameLabel.setText(com.school.dao.SettingsDAO.getSchoolName().toUpperCase());

        // Format to exactly 1 decimal place
        colSubject.setCellValueFactory(cd -> new javafx.beans.property.SimpleStringProperty(cd.getValue().getSubjectName()));
        colClassScore.setCellValueFactory(cd -> new javafx.beans.property.SimpleStringProperty(String.format("%.1f", cd.getValue().getClassScore())));
        colExamScore.setCellValueFactory(cd -> new javafx.beans.property.SimpleStringProperty(String.format("%.1f", cd.getValue().getExamScore())));
        colTotal.setCellValueFactory(cd -> new javafx.beans.property.SimpleStringProperty(String.format("%.1f", cd.getValue().getTotalScore())));
        colGrade.setCellValueFactory(cd -> new javafx.beans.property.SimpleStringProperty(cd.getValue().getGradeLetter()));
        reportTable.setItems(reportList);

        classChoice.setConverter(new StringConverter<SchoolClass>() {
            @Override
            public String toString(SchoolClass sc) { return sc == null ? "" : sc.getName(); }
            @Override
            public SchoolClass fromString(String string) { return null; }
        });

        studentChoice.setConverter(new StringConverter<Student>() {
            @Override
            public String toString(Student s) { return s == null ? "" : s.getFirstName() + " " + s.getLastName(); }
            @Override
            public Student fromString(String string) { return null; }
        });

        classChoice.getSelectionModel().selectedItemProperty().addListener((obs, oldV, newV) -> loadStudents());
        studentChoice.getSelectionModel().selectedItemProperty().addListener((obs, oldV, newV) -> loadReport());
        termChoice.getSelectionModel().selectedItemProperty().addListener((obs, oldV, newV) -> loadReport());

        calculateTotals();
    }

    private void loadClasses() {
        if (currentUser == null) return;
        List<SchoolClass> classes = "ADMIN".equals(currentUser.getRole()) ? ClassDAO.getAll() : TeacherDAO.getClassesForTeacher(currentUser.getTeacherId());
        classChoice.setItems(FXCollections.observableArrayList(classes));
        if (!classChoice.getItems().isEmpty()) classChoice.getSelectionModel().selectFirst();
    }

    private void loadStudents() {
        SchoolClass c = classChoice.getValue();
        if (c == null) { studentChoice.getItems().clear(); return; }
        List<Student> students = StudentDAO.getAll().stream().filter(s -> s.getClassId() != null && s.getClassId() == c.getId()).toList();
        studentChoice.setItems(FXCollections.observableArrayList(students));
        if (!studentChoice.getItems().isEmpty()) studentChoice.getSelectionModel().selectFirst();
    }

    private void loadReport() {
        Student s = studentChoice.getValue();
        Integer term = termChoice.getValue();

        if (s == null || term == null) {
            reportList.clear();
            studentNameLabel.setText("Student Name");
            studentIdLabel.setText("Student ID: -");
            teacherRemarkField.clear();
            headmasterRemarkField.clear();
            calculateTotals();
            return;
        }

        studentNameLabel.setText(s.getFirstName() + " " + s.getLastName());
        studentIdLabel.setText("Student ID: ADM-2026-" + String.format("%03d", s.getId()));

        String year = SettingsDAO.getActiveYear();
        reportList.setAll(ReportCardDAO.getReportCard(s.getId(), term, year));
        calculateTotals();
        loadAttendance(s.getId());

        // Load Remarks
        String[] remarks = ReportCardDAO.getRemarks(s.getId(), term, year);
        teacherRemarkField.setText(remarks[0]);
        headmasterRemarkField.setText(remarks[1]);

        // Role Locking
        if ("ADMIN".equals(currentUser.getRole())) {
            teacherRemarkField.setEditable(false);
            teacherRemarkField.setStyle("-fx-control-inner-background: #f1f5f9;");
            headmasterRemarkField.setEditable(true);
            headmasterRemarkField.setStyle("");
        } else {
            teacherRemarkField.setEditable(true);
            teacherRemarkField.setStyle("");
            headmasterRemarkField.setEditable(false);
            headmasterRemarkField.setStyle("-fx-control-inner-background: #f1f5f9;");
        }
    }

    private void calculateTotals() {
        if (reportList.isEmpty()) {
            averageLabel.setText("0%");
            totalGradedLabel.setText("0");
            overallGradeLabel.setText("-");
            return;
        }
        double total = 0;
        for (ReportCardRow row : reportList) total += row.getTotalScore();
        double average = total / reportList.size();

        averageLabel.setText(String.format("%.0f%%", average));
        totalGradedLabel.setText(String.valueOf(reportList.size()));

        if (average >= 80) overallGradeLabel.setText("A+");
        else if (average >= 70) overallGradeLabel.setText("A");
        else if (average >= 60) overallGradeLabel.setText("B");
        else if (average >= 50) overallGradeLabel.setText("C");
        else if (average >= 40) overallGradeLabel.setText("D");
        else overallGradeLabel.setText("F");
    }

    private void loadAttendance(int studentId) {
        String summary = AttendanceDAO.getStudentAttendanceSummary(studentId);
        attendancePresent.setText("Present: " + extractValue(summary, "Present:"));
        attendanceAbsent.setText("Absent: " + extractValue(summary, "Absent:"));
    }

    private String extractValue(String summary, String key) {
        try {
            String[] parts = summary.split("\\|");
            for (String p : parts) { if (p.trim().startsWith(key)) return p.trim().replace(key, "").trim(); }
        } catch (Exception e) {}
        return "0";
    }

    @FXML
    private void handlePrint() {
        if (reportList.isEmpty()) return;
        PrinterJob job = PrinterJob.createPrinterJob();
        if (job != null && job.showPrintDialog(reportTable.getScene().getWindow())) {
            boolean success = job.printPage(reportTable);
            if (success) job.endJob();
        }
    }

    @FXML
    private void handleSaveRemarks() {
        Student s = studentChoice.getValue();
        Integer term = termChoice.getValue();

        if (s == null || term == null) {
            Alert alert = new Alert(Alert.AlertType.WARNING, "Please select a student first.");
            alert.showAndWait();
            return;
        }

        String year = SettingsDAO.getActiveYear();
        ReportCardDAO.saveRemarks(s.getId(), term, year, teacherRemarkField.getText(), headmasterRemarkField.getText());

        Alert alert = new Alert(Alert.AlertType.INFORMATION, "Remarks saved successfully!");
        alert.showAndWait();
    }

    @FXML
    private void handleExportPdf() {
        Student s = studentChoice.getValue();
        if (s == null || reportList.isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.WARNING, "Please select a student with valid grades first.");
            alert.showAndWait();
            return;
        }

        javafx.stage.FileChooser fileChooser = new javafx.stage.FileChooser();
        fileChooser.setTitle("Save Report Card PDF");
        fileChooser.setInitialFileName("ReportCard_" + s.getFirstName() + "_" + s.getLastName() + ".pdf");
        fileChooser.getExtensionFilters().add(new javafx.stage.FileChooser.ExtensionFilter("PDF Files", "*.pdf"));

        java.io.File destFile = fileChooser.showSaveDialog(reportTable.getScene().getWindow());

        if (destFile != null) {
            String studentName = s.getFirstName() + " " + s.getLastName();
            String studentId = String.format("ADM-2026-%03d", s.getId());
            String className = classChoice.getValue() != null ? classChoice.getValue().getName() : "N/A";
            int term = termChoice.getValue();
            String year = SettingsDAO.getActiveYear();
            String attendance = "Present: " + attendancePresent.getText().replace("Present: ", "") + " | " + attendanceAbsent.getText();
            String average = averageLabel.getText();
            String overall = overallGradeLabel.getText();

            // PASSES REMARKS TO PDF GENERATOR NOW
            com.school.utils.PDFGenerator.exportReportCard(
                    com.school.dao.SettingsDAO.getSchoolName(),
                    studentName, studentId, className, term, year,
                    reportList, attendance, average, overall,
                    teacherRemarkField.getText(), headmasterRemarkField.getText(), destFile
            );

            Alert alert = new Alert(Alert.AlertType.INFORMATION, "Report Card exported successfully to:\n" + destFile.getAbsolutePath());
            alert.showAndWait();
        }
    }
}