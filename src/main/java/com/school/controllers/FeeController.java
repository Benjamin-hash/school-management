package com.school.controllers;

import com.school.dao.ClassDAO;
import com.school.dao.FeeDAO;
import com.school.dao.SettingsDAO;
import com.school.models.FeeRecord;
import com.school.models.SchoolClass;
import com.school.models.User;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.print.PrinterJob;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

import java.util.Locale;

public class FeeController {

    @FXML private Label lblTotalBilled, lblCollected, lblOutstanding, lblRate;
    @FXML private ComboBox<SchoolClass> classChoice;
    @FXML private Label activeSessionLabel, msgLabel;
    @FXML private TableView<FeeRecord> feeTable;
    @FXML private TableColumn<FeeRecord, String> colName, colStatus;
    @FXML private TableColumn<FeeRecord, Double> colDue, colPaid, colBalance;

    private User currentUser;
    private final ObservableList<FeeRecord> feeList = FXCollections.observableArrayList();

    public void setCurrentUser(User user) { this.currentUser = user; }

    @FXML
    private void initialize() {
        feeTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        String activeYear = SettingsDAO.getActiveYear();
        int activeTerm = SettingsDAO.getActiveTerm();
        activeSessionLabel.setText("Session: " + activeYear + " (Term " + activeTerm + ")");

        colName.setCellValueFactory(cd -> new javafx.beans.property.SimpleStringProperty(cd.getValue().getStudentName()));
        colDue.setCellValueFactory(cd -> new javafx.beans.property.SimpleObjectProperty<>(cd.getValue().getAmountDue()));
        colPaid.setCellValueFactory(cd -> new javafx.beans.property.SimpleObjectProperty<>(cd.getValue().getAmountPaid()));
        colBalance.setCellValueFactory(cd -> new javafx.beans.property.SimpleObjectProperty<>(cd.getValue().getBalance()));

        // Status Badge (Paid vs Unpaid)
        colStatus.setCellValueFactory(cd -> new javafx.beans.property.SimpleStringProperty(cd.getValue().getStatus()));
        colStatus.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setGraphic(null); setText(null); }
                else {
                    Label badge = new Label(item.toUpperCase());
                    if (item.equalsIgnoreCase("PAID")) {
                        badge.setStyle("-fx-background-color: #d1fae5; -fx-text-fill: #065f46; -fx-background-radius: 15; -fx-padding: 4 12; -fx-font-weight: bold; -fx-font-size: 11px;");
                    } else if (item.equalsIgnoreCase("PARTIAL")) {
                        badge.setStyle("-fx-background-color: #fef3c7; -fx-text-fill: #92400e; -fx-background-radius: 15; -fx-padding: 4 12; -fx-font-weight: bold; -fx-font-size: 11px;");
                    } else {
                        badge.setStyle("-fx-background-color: #fee2e2; -fx-text-fill: #991b1b; -fx-background-radius: 15; -fx-padding: 4 12; -fx-font-weight: bold; -fx-font-size: 11px;");
                    }
                    setGraphic(badge);
                    setText(null);
                }
            }
        });

        feeTable.setItems(feeList);

        // Load classes into the dropdown
        classChoice.setItems(FXCollections.observableArrayList(ClassDAO.getAll()));
        classChoice.getSelectionModel().selectedItemProperty().addListener((obs, oldV, newV) -> loadFees());

        updateDashboardStats();
    }

    private void updateDashboardStats() {
        int term = SettingsDAO.getActiveTerm();
        String year = SettingsDAO.getActiveYear();

        double billed = FeeDAO.getTotalBilled(term, year);
        double collected = FeeDAO.getTotalCollected(term, year);
        double outstanding = FeeDAO.getTotalOutstanding(term, year);
        double rate = (billed > 0) ? (collected / billed) * 100 : 0;

        lblTotalBilled.setText("GH₵" + String.format("%.2f", billed));
        lblCollected.setText("GH₵" + String.format("%.2f", collected));
        lblOutstanding.setText("GH₵" + String.format("%.2f", outstanding));
        lblRate.setText(String.format("%.1f%%", rate));
    }

    private void loadFees() {
        SchoolClass c = classChoice.getValue();
        if (c == null) { feeList.clear(); return; }

        int term = SettingsDAO.getActiveTerm();
        String year = SettingsDAO.getActiveYear();
        feeList.setAll(FeeDAO.getFeesForClass(c.getId(), term, year));
        msgLabel.setText("");
        updateDashboardStats();
    }

    @FXML
    private void handleGenerateBills() {
        SchoolClass c = classChoice.getValue();
        if (c == null) return;

        int term = SettingsDAO.getActiveTerm();
        String year = SettingsDAO.getActiveYear();

        FeeDAO.generateBillsForClass(c.getId(), term, year);

        loadFees(); // Refresh the table and stats

        msgLabel.setText("Bills synchronized with Fee Setup!");
        msgLabel.setStyle("-fx-text-fill: #27ae60; -fx-font-weight: bold;");
    }

    @FXML
    private void handleRecordPayment() {
        FeeRecord selected = feeTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            msgLabel.setText("Please select a student from the table.");
            msgLabel.setStyle("-fx-text-fill: red;");
            return;
        }
        if (selected.getBalance() <= 0) {
            msgLabel.setText("This student's fees are fully paid.");
            msgLabel.setStyle("-fx-text-fill: red;");
            return;
        }
        if (currentUser == null) {
            Alert alert = new Alert(Alert.AlertType.ERROR, "Session Error: Current user is null. Please logout and login again.");
            alert.showAndWait();
            return;
        }

        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Record Payment");
        dialog.setHeaderText("Recording payment for: " + selected.getStudentName() + "\nOutstanding Balance: GH₵" + selected.getBalance());
        dialog.setContentText("Enter Amount Paid (GH₵):");

        dialog.showAndWait().ifPresent(input -> {
            try {
                double amount = Double.parseDouble(input);
                if (amount <= 0) throw new NumberFormatException();
                if (amount > selected.getBalance()) amount = selected.getBalance();

                FeeDAO.recordPayment(selected.getFeeId(), amount, currentUser.getId());
                loadFees();
                msgLabel.setText("Payment of GH₵" + amount + " recorded!");
                msgLabel.setStyle("-fx-text-fill: #27ae60; -fx-font-weight: bold;");
                showReceipt(selected, amount);
            } catch (NumberFormatException e) {
                msgLabel.setText("Invalid amount entered.");
                msgLabel.setStyle("-fx-text-fill: red;");
            } catch (Exception e) {
                Alert alert = new Alert(Alert.AlertType.ERROR, "Failed to save payment: " + e.getMessage());
                alert.showAndWait();
            }
        });
    }

    @FXML
    private void handleFeeSetup() {
        // This now actually takes you to the Fee Setup screen
        DashboardController.getInstance().loadView("/fxml/fee_structures.fxml", null);
    }

    private void showReceipt(FeeRecord fee, double amountPaid) {
        Dialog<ButtonType> receiptDialog = new Dialog<>();
        receiptDialog.setTitle("Payment Receipt");
        receiptDialog.setHeaderText("Payment Successful");

        ButtonType printButton = new ButtonType("Print Receipt", ButtonBar.ButtonData.LEFT);
        ButtonType pdfButton = new ButtonType("Download PDF", ButtonBar.ButtonData.OK_DONE);
        receiptDialog.getDialogPane().getButtonTypes().addAll(printButton, pdfButton, ButtonType.CLOSE);

        int activeTerm = SettingsDAO.getActiveTerm();
        String activeYear = SettingsDAO.getActiveYear();

        VBox receiptBox = new VBox(10);
        receiptBox.setStyle("-fx-padding: 20; -fx-background-color: white; -fx-font-family: 'Courier New';");

        Label title = new Label(SettingsDAO.getSchoolName().toUpperCase());
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        Label date = new Label("Date: " + java.time.LocalDate.now());

        // ADDED TERM HERE
        Label termLabel = new Label("Term: " + activeTerm + " (" + activeYear + ")");
        termLabel.setStyle("-fx-font-weight: bold;");

        Label student = new Label("Student: " + fee.getStudentName());
        Label item = new Label("Term Fee Payment");
        Label amount = new Label("Amount Paid: GH₵" + String.format("%.2f", amountPaid));
        amount.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");
        Label balance = new Label("Remaining Balance: GH₵" + String.format("%.2f", (fee.getBalance() - amountPaid)));

        receiptBox.getChildren().addAll(title, new Separator(), date, termLabel, student, item, amount, balance);
        receiptDialog.getDialogPane().setContent(receiptBox);

        receiptDialog.showAndWait().ifPresent(response -> {
            if (response == printButton) {
                PrinterJob job = PrinterJob.createPrinterJob();
                if (job != null && job.showPrintDialog(receiptDialog.getOwner())) {
                    job.printPage(receiptBox);
                    job.endJob();
                }
            } else if (response == pdfButton) {
                javafx.stage.FileChooser fileChooser = new javafx.stage.FileChooser();
                fileChooser.setTitle("Save Receipt PDF");
                fileChooser.setInitialFileName("Receipt_" + fee.getStudentName().replace(" ", "_") + ".pdf");
                fileChooser.getExtensionFilters().add(new javafx.stage.FileChooser.ExtensionFilter("PDF Files", "*.pdf"));

                java.io.File destFile = fileChooser.showSaveDialog(receiptDialog.getOwner());

                if (destFile != null) {
                    // Check if it actually worked
                    boolean success = com.school.utils.PDFGenerator.exportFeeReceipt(
                            com.school.dao.SettingsDAO.getSchoolName(), // <--- ADD THIS
                            fee.getStudentName(),
                            String.format("%.2f", amountPaid),
                            String.format("%.2f", (fee.getBalance() - amountPaid)),
                            activeTerm,
                            activeYear,
                            destFile
                    );

                    if (success) {
                        Alert alert = new Alert(Alert.AlertType.INFORMATION, "Receipt PDF saved to:\n" + destFile.getAbsolutePath());
                        alert.showAndWait();
                    } else {
                        Alert alert = new Alert(Alert.AlertType.ERROR, "Failed to save PDF. Check the console for errors.");
                        alert.showAndWait();
                    }
                }
            }
        });
    }
}