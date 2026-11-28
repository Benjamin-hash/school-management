package com.school.controllers;

import com.school.dao.AttendanceDAO;
import com.school.dao.ClassDAO;
import com.school.dao.TeacherDAO;
import com.school.models.AttendanceRecord;
import com.school.models.SchoolClass;
import com.school.models.User;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;

import java.time.LocalDate;

public class AttendanceController {

    @FXML private ComboBox<SchoolClass> classChoice;
    @FXML private DatePicker datePicker;
    @FXML private TableView<AttendanceRecord> attendanceTable;
    @FXML private TableColumn<AttendanceRecord, String> colId, colName, colStatus;
    @FXML private Label lblPresentCount, lblAbsentCount, lblLateCount, msgLabel;
    @FXML private TextArea notesArea;

    private User currentUser;
    private final ObservableList<AttendanceRecord> roster = FXCollections.observableArrayList();

    public void setCurrentUser(User user) {
        this.currentUser = user;
        loadClasses();
    }

    @FXML
    private void initialize() {
        datePicker.setValue(LocalDate.now());

        colId.setCellValueFactory(cd -> new javafx.beans.property.SimpleStringProperty(String.format("ADM-2026-%03d", cd.getValue().getStudentId())));
        colName.setCellValueFactory(cd -> new javafx.beans.property.SimpleStringProperty(cd.getValue().getStudentName()));

        // --- CUSTOM STATUS TOGGLE COLUMN ---
        colStatus.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || getTableRow() == null || getTableRow().getItem() == null) {
                    setGraphic(null); setText(null);
                } else {
                    AttendanceRecord record = (AttendanceRecord) getTableRow().getItem();

                    Button btnPresent = createToggleBtn("Present", "#10b981", "PRESENT", record);
                    Button btnAbsent = createToggleBtn("Absent", "#ef4444", "ABSENT", record);
                    Button btnLate = createToggleBtn("Late", "#eab308", "LATE", record);

                    HBox box = new HBox(5, btnPresent, btnAbsent, btnLate);
                    box.setAlignment(Pos.CENTER_LEFT);
                    setGraphic(box);
                    setText(null);
                }
            }
        });

        attendanceTable.setItems(roster);

        classChoice.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> loadRoster());
        datePicker.valueProperty().addListener((obs, oldVal, newVal) -> loadRoster());
    }

    private Button createToggleBtn(String text, String color, String statusValue, AttendanceRecord record) {
        Button btn = new Button(text);
        boolean isActive = statusValue.equals(record.getStatus());
        btn.setStyle("-fx-font-size: 11px; -fx-padding: 4 12; -fx-cursor: hand; -fx-background-radius: 15; " +
                (isActive ? "-fx-background-color: " + color + "; -fx-text-fill: white; -fx-font-weight: bold;" :
                        "-fx-background-color: #f1f5f9; -fx-text-fill: #64748b;"));

        btn.setOnAction(e -> {
            record.setStatus(statusValue);
            attendanceTable.refresh(); // Redraw table to update button colors
            updateTotals();
        });
        return btn;
    }

    private void loadClasses() {
        if ("ADMIN".equals(currentUser.getRole())) {
            classChoice.setItems(FXCollections.observableArrayList(ClassDAO.getAll()));
        } else {
            classChoice.setItems(FXCollections.observableArrayList(TeacherDAO.getClassesForTeacher(currentUser.getTeacherId())));
        }
        // Auto-select first class
        if (!classChoice.getItems().isEmpty()) {
            classChoice.getSelectionModel().selectFirst();
        }
    }

    private void loadRoster() {
        SchoolClass selectedClass = classChoice.getValue();
        if (selectedClass == null || datePicker.getValue() == null) {
            roster.clear(); updateTotals(); return;
        }

        String date = datePicker.getValue().toString();
        roster.setAll(AttendanceDAO.getRoster(selectedClass.getId(), date));
        msgLabel.setText("");
        updateTotals();
    }

    private void updateTotals() {
        int present = 0, absent = 0, late = 0;
        for (AttendanceRecord r : roster) {
            if ("PRESENT".equals(r.getStatus())) present++;
            else if ("ABSENT".equals(r.getStatus())) absent++;
            else if ("LATE".equals(r.getStatus())) late++;
        }
        lblPresentCount.setText(String.valueOf(present));
        lblAbsentCount.setText(String.valueOf(absent));
        lblLateCount.setText(String.valueOf(late));
    }

    @FXML
    private void handleSave() {
        if (roster.isEmpty() || datePicker.getValue() == null) return;

        String date = datePicker.getValue().toString();
        int markedBy = currentUser.getId();

        for (AttendanceRecord record : roster) {
            AttendanceDAO.saveAttendance(record.getStudentId(), date, record.getStatus(), markedBy);
        }

        msgLabel.setText("Saved successfully!");
        msgLabel.setStyle("-fx-text-fill: #10b981; -fx-font-weight: bold;");
    }

    @FXML
    private void handleMarkAllPresent() {
        for (AttendanceRecord record : roster) {
            record.setStatus("PRESENT");
        }
        attendanceTable.refresh();
        updateTotals();
    }
}