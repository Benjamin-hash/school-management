package com.school.controllers;

import com.school.dao.ClassDAO;
import com.school.dao.ClassSubjectDAO;
import com.school.dao.SubjectDAO;
import com.school.dao.TeacherDAO;
import com.school.models.ClassSubject;
import com.school.models.SchoolClass;
import com.school.models.Subject;
import com.school.models.Teacher;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.geometry.Insets;

public class AcademicSetupController {

    // --- Left Side ---
    @FXML private TextField searchClassField;
    @FXML private TableView<SchoolClass> classTable;
    @FXML private TableColumn<SchoolClass, String> colClassName, colGradeLevel, colHomeroom, colClassActions;
    private final ObservableList<SchoolClass> classList = FXCollections.observableArrayList();

    // --- Right Side ---
    @FXML private ComboBox<SchoolClass> classSelector;
    @FXML private TableView<ClassSubject> subjectTable;
    @FXML private TableColumn<ClassSubject, String> colSubjectName, colAssignedTeacher, colSubjectActions;
    private final ObservableList<ClassSubject> subjectList = FXCollections.observableArrayList();

    @FXML
    private void initialize() {
        setupLeftTable();
        setupRightTable();
        refreshLeftTable();

        // When a class is selected in the dropdown, load its subjects
        classSelector.getSelectionModel().selectedItemProperty().addListener((obs, oldV, newV) -> {
            if (newV != null) {
                loadSubjectsForClass(newV.getId());
            } else {
                subjectList.clear();
            }
        });
    }

    // ==========================================
    // LEFT SIDE: Classes Logic
    // ==========================================
    private void setupLeftTable() {
        colClassName.setCellValueFactory(cd -> new javafx.beans.property.SimpleStringProperty(cd.getValue().getName()));
        colGradeLevel.setCellValueFactory(cd -> new javafx.beans.property.SimpleStringProperty(cd.getValue().getLevel()));
        colHomeroom.setCellValueFactory(cd -> new javafx.beans.property.SimpleStringProperty(cd.getValue().getHomeroomTeacherName() != null ? cd.getValue().getHomeroomTeacherName() : "Not Assigned"));

        // Actions (Edit/Delete Class)
        colClassActions.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) { setGraphic(null); setText(null); }
                else {
                    SchoolClass sc = getTableView().getItems().get(getIndex());
                    Button btnEdit = new Button("✎");
                    btnEdit.setStyle("-fx-background-color: #3b82f6; -fx-text-fill: white; -fx-cursor: hand;");
                    btnEdit.setOnAction(e -> handleEditClass(sc));

                    Button btnDel = new Button("🗑");
                    btnDel.setStyle("-fx-background-color: #ef4444; -fx-text-fill: white; -fx-cursor: hand;");
                    btnDel.setOnAction(e -> {
                        ClassDAO.delete(sc.getId());
                        refreshLeftTable();
                    });
                    HBox box = new HBox(5, btnEdit, btnDel);
                    box.setAlignment(Pos.CENTER);
                    setGraphic(box); setText(null);
                }
            }
        });

        // Search Filter
        FilteredList<SchoolClass> filtered = new FilteredList<>(classList, p -> true);
        searchClassField.textProperty().addListener((obs, oldV, newV) -> {
            filtered.setPredicate(c -> {
                if (newV == null || newV.isEmpty()) return true;
                return c.getName().toLowerCase().contains(newV.toLowerCase());
            });
        });
        classTable.setItems(filtered);

        // Selection Listener (Clicking a row in the left table selects it in the dropdown)
        classTable.getSelectionModel().selectedItemProperty().addListener((obs, oldV, newV) -> {
            if (newV != null) {
                classSelector.setValue(newV);
            }
        });
    }

    private void refreshLeftTable() {
        classList.setAll(ClassDAO.getAllHomeroomAssignments());
        classSelector.setItems(FXCollections.observableArrayList(classList));
    }

    @FXML
    private void handleAddClass() {
        showClassDialog(null); // Passing null opens it in "Add" mode
    }

    private void handleEditClass(SchoolClass existingClass) {
        showClassDialog(existingClass); // Passing the class opens it in "Edit" mode
    }

    // The reusable Dialog method for both Add and Edit
    private void showClassDialog(SchoolClass existingClass) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle(existingClass == null ? "Add New Class" : "Edit Class");
        dialog.setHeaderText(existingClass == null ? "Create a new class" : "Edit details for " + existingClass.getName());

        ButtonType saveBtn = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveBtn, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10); grid.setVgap(10);
        grid.setPadding(new Insets(20));

        TextField nameField = new TextField(existingClass != null ? existingClass.getName() : "");
        nameField.setPromptText("e.g. JHS 1A");

        TextField levelField = new TextField(existingClass != null ? existingClass.getLevel() : "");
        levelField.setPromptText("e.g. JHS 1");

        TextField sectionField = new TextField(existingClass != null ? existingClass.getSection() : "");
        sectionField.setPromptText("e.g. A");

        TextField orderField = new TextField(existingClass != null ? String.valueOf(existingClass.getLevelOrder()) : "");
        orderField.setPromptText("e.g. 1 (for JHS 1)");

        // Homeroom Teacher Dropdown
        ComboBox<Teacher> teacherBox = new ComboBox<>(FXCollections.observableArrayList(TeacherDAO.getAll()));
        teacherBox.setPromptText("Select Homeroom Teacher");

        if (existingClass != null && existingClass.getHomeroomTeacherId() != null) {
            for (Teacher t : teacherBox.getItems()) {
                if (t.getId() == existingClass.getHomeroomTeacherId()) {
                    teacherBox.setValue(t);
                    break;
                }
            }
        }

        grid.add(new Label("Class Name:"), 0, 0); grid.add(nameField, 1, 0);
        grid.add(new Label("Level:"), 0, 1); grid.add(levelField, 1, 1);
        grid.add(new Label("Section:"), 0, 2); grid.add(sectionField, 1, 2);
        grid.add(new Label("Level Order:"), 0, 3); grid.add(orderField, 1, 3);
        grid.add(new Label("Homeroom Teacher:"), 0, 4); grid.add(teacherBox, 1, 4);

        dialog.getDialogPane().setContent(grid);

        dialog.showAndWait().ifPresent(res -> {
            if (res == saveBtn) {
                try {
                    String name = nameField.getText().trim();
                    String level = levelField.getText().trim();
                    String section = sectionField.getText().trim();
                    int order = Integer.parseInt(orderField.getText().trim());
                    Integer teacherId = teacherBox.getValue() != null ? teacherBox.getValue().getId() : null;

                    if (name.isEmpty() || level.isEmpty() || section.isEmpty()) {
                        Alert alert = new Alert(Alert.AlertType.WARNING, "Name, Level, and Section are required.");
                        alert.showAndWait();
                        return;
                    }

                    if (existingClass == null) {
                        // CREATE NEW
                        SchoolClass c = new SchoolClass(0, name, level, section, order, 0, teacherId);
                        ClassDAO.insert(c);
                    } else {
                        // UPDATE EXISTING
                        SchoolClass c = new SchoolClass(existingClass.getId(), name, level, section, order, existingClass.getStudentCount(), teacherId);
                        ClassDAO.update(c);
                    }

                    // Refresh the table and the dropdown
                    refreshLeftTable();

                } catch (NumberFormatException e) {
                    Alert alert = new Alert(Alert.AlertType.ERROR, "Level Order must be a valid number (e.g. 1).");
                    alert.showAndWait();
                }
            }
        });
    }

    // ==========================================
    // RIGHT SIDE: Subjects Logic
    // ==========================================
    private void setupRightTable() {
        colSubjectName.setCellValueFactory(cd -> new javafx.beans.property.SimpleStringProperty(cd.getValue().getSubjectName()));
        colAssignedTeacher.setCellValueFactory(cd -> new javafx.beans.property.SimpleStringProperty(cd.getValue().getTeacherName()));

        // Actions (Remove Subject Assignment)
        colSubjectActions.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) { setGraphic(null); setText(null); }
                else {
                    ClassSubject cs = getTableView().getItems().get(getIndex());
                    Button btnDel = new Button("🗑");
                    btnDel.setStyle("-fx-background-color: #ef4444; -fx-text-fill: white; -fx-cursor: hand;");
                    btnDel.setOnAction(e -> {
                        ClassSubjectDAO.removeAssignment(cs.getId());
                        loadSubjectsForClass(cs.getClassId()); // Refresh
                    });
                    HBox box = new HBox(btnDel);
                    box.setAlignment(Pos.CENTER);
                    setGraphic(box); setText(null);
                }
            }
        });
        subjectTable.setItems(subjectList);
    }

    private void loadSubjectsForClass(int classId) {
        subjectList.setAll(ClassSubjectDAO.getSubjectsForClass(classId)); // We need a DAO method for this
    }

    @FXML
    private void handleAssignSubject() {
        SchoolClass selectedClass = classSelector.getValue();
        if (selectedClass == null) {
            Alert alert = new Alert(Alert.AlertType.WARNING, "Please select a class first.");
            alert.showAndWait();
            return;
        }

        // Quick Dialog to pick a Subject and Teacher
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Assign Subject");
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        ComboBox<Subject> subjBox = new ComboBox<>(FXCollections.observableArrayList(SubjectDAO.getAll()));
        subjBox.setPromptText("Select Subject");
        ComboBox<Teacher> teachBox = new ComboBox<>(FXCollections.observableArrayList(TeacherDAO.getAll()));
        teachBox.setPromptText("Select Teacher");

        GridPane grid = new GridPane();
        grid.setHgap(10); grid.setVgap(10);
        grid.add(new Label("Subject:"), 0, 0); grid.add(subjBox, 1, 0);
        grid.add(new Label("Teacher:"), 0, 1); grid.add(teachBox, 1, 1);
        dialog.getDialogPane().setContent(grid);

        dialog.showAndWait().ifPresent(res -> {
            if (res == ButtonType.OK && subjBox.getValue() != null && teachBox.getValue() != null) {
                ClassSubjectDAO.assign(selectedClass.getId(), subjBox.getValue().getId(), teachBox.getValue().getId());
                loadSubjectsForClass(selectedClass.getId());
            }
        });
    }
    @FXML
    private void handleAddSubject() {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Add New Subject");
        dialog.setHeaderText("Create a new subject");
        dialog.setContentText("Subject Name:");

        dialog.showAndWait().ifPresent(name -> {
            String trimmedName = name.trim();
            if (!trimmedName.isEmpty()) {
                try {
                    com.school.dao.SubjectDAO.insert(trimmedName);
                    Alert alert = new Alert(Alert.AlertType.INFORMATION, "Subject '" + trimmedName + "' added successfully!");
                    alert.showAndWait();
                } catch (Exception e) {
                    Alert alert = new Alert(Alert.AlertType.ERROR, "Failed to add subject. It might already exist.");
                    alert.showAndWait();
                }
            }
        });
    }
}