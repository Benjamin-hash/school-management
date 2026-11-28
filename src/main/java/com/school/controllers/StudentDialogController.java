package com.school.controllers;

import com.school.dao.ClassDAO;
import com.school.dao.StudentDAO;
import com.school.models.SchoolClass;
import com.school.models.Student;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import java.time.LocalDate;
import java.util.List;

public class StudentDialogController {
    @FXML private Label dialogTitle, errorLabel;
    @FXML private TextField idField, firstNameField, lastNameField, emailField, phoneField;
    @FXML private DatePicker dobField;
    @FXML private ComboBox<String> levelChoice, statusChoice;
    @FXML private ComboBox<SchoolClass> classChoice;

    private boolean isSaved = false;
    private Student existingStudent = null;

    @FXML
    private void initialize() {
        levelChoice.setItems(FXCollections.observableArrayList("JHS", "Primary"));
        statusChoice.setItems(FXCollections.observableArrayList("Active", "Suspended", "Inactive"));
        statusChoice.setValue("Active");

        // DYNAMIC ID GENERATION
        String activeYear = com.school.dao.SettingsDAO.getActiveYear(); // e.g., "2026/2027"
        String startYear = activeYear.split("/")[0]; // Extracts "2026"

        // Get the next available ID from the database
        int nextId = com.school.dao.StudentDAO.getNextId();
        idField.setText("ADM-" + startYear + "-" + String.format("%03d", nextId));
        idField.setEditable(false);

        // Filter classes when level changes
        levelChoice.getSelectionModel().selectedItemProperty().addListener((obs, oldV, newV) -> {
            if (newV != null) {
                List<SchoolClass> allClasses = ClassDAO.getAll();
                if (newV.equals("JHS")) {
                    classChoice.setItems(FXCollections.observableArrayList(
                            allClasses.stream().filter(c -> c.getLevel().contains("JHS")).toList()
                    ));
                } else {
                    classChoice.setItems(FXCollections.observableArrayList(
                            allClasses.stream().filter(c -> !c.getLevel().contains("JHS")).toList()
                    ));
                }
            }
        });
    }

    public void setStudentForEdit(Student student) {
        this.existingStudent = student;
        dialogTitle.setText("Edit Student Details");

        idField.setText(String.format("ADM-2026-%03d", student.getId()));
        firstNameField.setText(student.getFirstName());
        lastNameField.setText(student.getLastName());
        emailField.setText(student.getEmail() != null ? student.getEmail() : "");
        phoneField.setText(student.getPhone() != null ? student.getPhone() : "");

        if (student.getDateOfBirth() != null && !student.getDateOfBirth().isEmpty()) {
            dobField.setValue(LocalDate.parse(student.getDateOfBirth()));
        }

        // Set Level & Class
        String className = student.getClassName() != null ? student.getClassName() : "";
        if (className.contains("JHS")) levelChoice.setValue("JHS");
        else levelChoice.setValue("Primary");

        for (SchoolClass c : classChoice.getItems()) {
            if (c.getId() == student.getClassId()) {
                classChoice.setValue(c);
                break;
            }
        }

        // Set Status
        if (student.getStatus() != null) {
            statusChoice.setValue(student.getStatus().substring(0, 1).toUpperCase() + student.getStatus().substring(1).toLowerCase());
        }
    }

    @FXML
    private void handleSave() {
        if (firstNameField.getText().isEmpty() || lastNameField.getText().isEmpty() || classChoice.getValue() == null) {
            errorLabel.setText("First Name, Last Name, and Class are required.");
            return;
        }

        String dob = dobField.getValue() != null ? dobField.getValue().toString() : "";
        String status = statusChoice.getValue().toLowerCase();

        if (existingStudent == null) {
            // CREATE NEW
            idField.setText("ADM-2026-" + String.format("%03d", StudentDAO.getAll().size() + 1));
            Student newStudent = new Student(0, firstNameField.getText(), lastNameField.getText(),
                    emailField.getText(), phoneField.getText(), dob,
                    classChoice.getValue().getId(), null, null, status);
            StudentDAO.insert(newStudent);
        } else {
            // UPDATE EXISTING
            existingStudent.setFirstName(firstNameField.getText());
            existingStudent.setLastName(lastNameField.getText());
            existingStudent.setEmail(emailField.getText());
            existingStudent.setPhone(phoneField.getText());
            existingStudent.setDateOfBirth(dob);
            existingStudent.setClassId(classChoice.getValue().getId());
            existingStudent.setStatus(status);
            StudentDAO.update(existingStudent);
        }

        isSaved = true;
        ((Stage) firstNameField.getScene().getWindow()).close();
    }

    @FXML
    private void handleCancel() {
        ((Stage) firstNameField.getScene().getWindow()).close();
    }

    public boolean isSaved() { return isSaved; }
}