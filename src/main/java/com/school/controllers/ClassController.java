package com.school.controllers;

import com.school.dao.ClassDAO;
import com.school.dao.TeacherDAO;
import com.school.models.SchoolClass;
import com.school.models.Teacher;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;

public class ClassController {

    @FXML private TableView<SchoolClass> classTable;
    @FXML private TableColumn<SchoolClass, String> colName, colLevel, colTeacher, colActions;
    @FXML private TableColumn<SchoolClass, Integer> colCount;

    @FXML private TextField nameField, levelField, sectionField, orderField;
    @FXML private ChoiceBox<Teacher> homeroomChoice;

    private ObservableList<SchoolClass> classList = FXCollections.observableArrayList();

    @FXML
    private void initialize() {
        classTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        colName.setCellValueFactory(cd -> new javafx.beans.property.SimpleStringProperty(cd.getValue().getName()));
        colLevel.setCellValueFactory(cd -> new javafx.beans.property.SimpleStringProperty(cd.getValue().getLevel()));
        colTeacher.setCellValueFactory(cd -> new javafx.beans.property.SimpleStringProperty(cd.getValue().getHomeroomTeacherName()));
        colCount.setCellValueFactory(cd -> new javafx.beans.property.SimpleIntegerProperty(cd.getValue().getStudentCount()).asObject());

        // Action Buttons Column
        colActions.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) { setGraphic(null); setText(null); }
                else {
                    Button btnEdit = new Button("Edit");
                    btnEdit.setStyle("-fx-background-color: #3b82f6; -fx-text-fill: white; -fx-font-size: 11px; -fx-padding: 4 8;");
                    btnEdit.setOnAction(e -> System.out.println("Edit clicked"));

                    Button btnDel = new Button("🗑");
                    btnDel.setStyle("-fx-background-color: #ef4444; -fx-text-fill: white; -fx-font-size: 11px; -fx-padding: 4 8;");
                    btnDel.setOnAction(e -> {
                        ClassDAO.delete(getTableView().getItems().get(getIndex()).getId());
                        refreshTable();
                    });

                    HBox actions = new HBox(5, btnEdit, btnDel);
                    actions.setAlignment(Pos.CENTER);
                    setGraphic(actions); setText(null);
                }
            }
        });

        classTable.setItems(classList);
        refreshTable();
    }

    private void refreshTable() {
        classList.setAll(ClassDAO.getAll());
    }

    @FXML
    private void handleAdd() {
        // Quick prompt for adding a class
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Add New Class");
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        javafx.scene.layout.GridPane grid = new javafx.scene.layout.GridPane();
        grid.setHgap(10); grid.setVgap(10);
        TextField name = new TextField();
        TextField level = new TextField();
        TextField section = new TextField();
        TextField order = new TextField();

        grid.add(new Label("Class Name:"), 0, 0); grid.add(name, 1, 0);
        grid.add(new Label("Level:"), 0, 1); grid.add(level, 1, 1);
        grid.add(new Label("Section:"), 0, 2); grid.add(section, 1, 2);
        grid.add(new Label("Level Order:"), 0, 3); grid.add(order, 1, 3);

        dialog.getDialogPane().setContent(grid);

        dialog.showAndWait().ifPresent(res -> {
            if (res == ButtonType.OK) {
                SchoolClass c = new SchoolClass(0, name.getText(), level.getText(), section.getText(), Integer.parseInt(order.getText()), 0, null);
                ClassDAO.insert(c);
                refreshTable();
            }
        });
    }
}