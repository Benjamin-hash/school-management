package com.school.controllers;

import com.school.dao.TeacherDAO;
import com.school.models.SchoolClass;
import com.school.models.User;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.XYChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;

import java.io.IOException;

public class DashboardController {

    @FXML private BorderPane contentArea;
    @FXML private Label welcomeLabel;
    @FXML private HBox menuBox;
    @FXML private Label sessionLabel; // Global Top Bar Label
    @FXML private Label schoolNameLabel;
    @FXML private javafx.scene.image.ImageView schoolLogoView;

    private User currentUser;
    public User getCurrentUser() {
        return currentUser;
    }
    @FXML
    private void initialize() {
        instance = this;
    }
    public static DashboardController getInstance() {
        return instance;
    }
    private static DashboardController instance;

    public void setCurrentUser(User user) {
        this.currentUser = user;
        welcomeLabel.setText(user.getUsername() + " (" + user.getRole() + ")");

        loadSchoolProfile();

        String year = com.school.dao.SettingsDAO.getActiveYear();
        int term = com.school.dao.SettingsDAO.getActiveTerm();
        sessionLabel.setText("Session: " + year + " (Term " + term + ") • " + java.time.LocalDate.now());

        buildMenu();
        showDashboard();
    }
    public void loadSchoolProfile() {
        schoolNameLabel.setText(com.school.dao.SettingsDAO.getSchoolName());

        String logoPath = com.school.dao.SettingsDAO.getSchoolLogoPath();
        if (logoPath != null && new java.io.File(logoPath).exists()) {
            schoolLogoView.setImage(new javafx.scene.image.Image(new java.io.File(logoPath).toURI().toString()));
        } else {
            // Fallback to no image or a default icon if you want
            schoolLogoView.setImage(null);
        }
    }

    private boolean isAdmin() { return "ADMIN".equals(currentUser.getRole()); }

    private void buildMenu() {
        menuBox.getChildren().clear();
        addMenuItem("Dashboard", this::showDashboard);

        if (isAdmin()) {
            addMenuItem("Students", () -> loadView("/fxml/students.fxml", null));
            addMenuItem("Teachers", () -> loadView("/fxml/teachers.fxml", null));
            addMenuItem("Classes & Subjects", () -> loadView("/fxml/academic_setup.fxml", null));
            addMenuItem("Fees & Billing", () -> loadView("/fxml/fees.fxml", c -> {
                if (c instanceof FeeController) {
                    ((FeeController) c).setCurrentUser(currentUser);
                }
            }));
            addMenuItem("Report Cards", () -> loadView("/fxml/report_card.fxml", c -> {
                if (c instanceof ReportCardController) {
                    ((ReportCardController) c).setCurrentUser(currentUser); // <--- Must be here
                }
            }));
            addMenuItem("Settings", () -> loadView("/fxml/settings.fxml", null));
            addMenuItem("Audit Logs", () -> loadView("/fxml/audit_logs.fxml", null));
        } else {
            // TEACHER PORTAL MENU
            //addMenuItem("Dashboard", this::showDashboard);
            addMenuItem("My Classes", () -> loadView("/fxml/teacher_classes.fxml", c -> {
                if (c instanceof TeacherClassesController) {
                    ((TeacherClassesController) c).setCurrentUser(currentUser);
                }
            }));
            addMenuItem("Mark Attendance", this::showAttendance);
            addMenuItem("Enter Grades", this::showGrades);
            addMenuItem("Report Cards", () -> loadView("/fxml/report_card.fxml", c -> {
                if (c instanceof ReportCardController) {
                    ((ReportCardController) c).setCurrentUser(currentUser); // <--- Must be here
                }
            }));
            addMenuItem("Teaching Schedule", () -> loadView("/fxml/teaching_schedule.fxml", null));
            addMenuItem("Announcements", () -> loadView("/fxml/announcements.fxml", null));
        }
    }

    private void addMenuItem(String label, Runnable action) {
        String icon = "• ";
        if (label.equals("Dashboard")) icon = "📊 ";
        else if (label.equals("Students")) icon = "🎓 ";
        else if (label.equals("Teachers")) icon = "👨‍🏫 ";
        else if (label.equals("Classes & Subjects")) icon = "🏫 ";
        else if (label.equals("Fees & Billing")) icon = "💰 ";
        else if (label.equals("Report Cards")) icon = "📄 ";
        else if (label.equals("Settings")) icon = "⚙️ ";
        else if (label.equals("Audit Logs")) icon = "🔒 ";
        else if (label.equals("Mark Attendance")) icon = "✅ ";
        else if (label.equals("Enter Grades")) icon = "✏️ ";
        else if (label.equals("Teaching Schedule")) icon = "📅 ";
        else if (label.equals("Announcements")) icon = "📢 ";
        else if (label.equals("My Classes")) icon = "📚 ";

        Button btn = new Button(icon + label);
        btn.getStyleClass().add("menu-btn");
        btn.setOnAction(e -> {
            menuBox.getChildren().forEach(n -> n.getStyleClass().remove("active"));
            btn.getStyleClass().add("active");
            action.run();
        });
        menuBox.getChildren().add(btn);
    }

    private void showAttendance() {
        loadView("/fxml/attendance.fxml", controller -> {
            if (controller instanceof AttendanceController) {
                ((AttendanceController) controller).setCurrentUser(currentUser);
            }
        });
    }

    private void showGrades() {
        loadView("/fxml/grades.fxml", controller -> {
            if (controller instanceof GradeController) {
                ((GradeController) controller).setCurrentUser(currentUser);
            }
        });
    }

    public void loadView(String fxmlPath, java.util.function.Consumer<Object> controllerSetup) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent root = loader.load();

            if (controllerSetup != null) {
                controllerSetup.accept(loader.getController());
            }

            contentArea.setCenter(root);
        } catch (IOException e) {
            e.printStackTrace();
            contentArea.setCenter(new Label("Error loading screen: " + fxmlPath));
        }
    }

    private void showDashboard() {
        if (isAdmin()) {
            String activeYear = com.school.dao.SettingsDAO.getActiveYear();
            int activeTerm = com.school.dao.SettingsDAO.getActiveTerm();

            Label heading = new Label("Admin Overview");
            heading.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #1e293b;");

            Label sessionSub = new Label("Current Session: " + activeYear + " (Term " + activeTerm + ")");
            sessionSub.setStyle("-fx-font-size: 14px; -fx-text-fill: #64748b;");

            // --- 1. TOP STATS BAR ---
            int totalStudents = com.school.dao.StudentDAO.count();
            int totalTeachers = com.school.dao.TeacherDAO.count();
            int totalClasses = com.school.dao.ClassDAO.getAll().size();
            double billed = com.school.dao.FeeDAO.getTotalBilled(activeTerm, activeYear);

            HBox statBar = new HBox(30);
            statBar.getStyleClass().add("dashboard-stat-bar");
            statBar.setAlignment(javafx.geometry.Pos.CENTER_LEFT);

            statBar.getChildren().addAll(
                    createStatBlock("👨‍🎓", "Active Students", String.valueOf(totalStudents)),
                    new Separator(javafx.geometry.Orientation.VERTICAL),
                    createStatBlock("👨‍🏫", "Total Teachers", String.valueOf(totalTeachers)),
                    new Separator(javafx.geometry.Orientation.VERTICAL),
                    createStatBlock("🏫", "Active Classes", String.valueOf(totalClasses)),
                    new Separator(javafx.geometry.Orientation.VERTICAL),
                    createStatBlock("💵", "Term Billed", "GH₵" + String.format("%.2f", billed))
            );

            // --- 2. BOTTOM CARDS ROW ---
            HBox bottomRow = new HBox(20);
            bottomRow.setAlignment(javafx.geometry.Pos.CENTER);

            // Card A: Fee Donut
            double collected = com.school.dao.FeeDAO.getTotalCollected(activeTerm, activeYear);
            double outstanding = billed - collected;

            PieChart feeChart = new PieChart();
            feeChart.getData().add(new PieChart.Data("Collected", collected));
            feeChart.getData().add(new PieChart.Data("Outstanding", outstanding));
            feeChart.setLegendVisible(true);
            feeChart.setPrefSize(300, 250);
            feeChart.setStyle("-fx-background-color: transparent;");

            VBox feeCard = new VBox(10, new Label("Fee Collection Breakdown"), feeChart);
            feeCard.getStyleClass().add("card");
            feeCard.setPrefWidth(350);

            // Card B: Attendance (UPDATED LOOK)
            int[] attStats = com.school.dao.AttendanceDAO.getSchoolAttendanceStats();

            VBox attCard = new VBox(15);
            attCard.getStyleClass().add("card");
            attCard.setPrefWidth(350);
            attCard.setPadding(new javafx.geometry.Insets(20));

            Label attTitle = new Label("Today's Attendance");
            attTitle.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

            HBox presentBox = createAttendanceStat("Present", attStats[0], "#10b981");
            HBox absentBox = createAttendanceStat("Absent", attStats[1], "#ef4444");
            HBox lateBox = createAttendanceStat("Late", attStats[2], "#eab308");

            attCard.getChildren().addAll(attTitle, presentBox, absentBox, lateBox);

            // Card C: Shortcuts (VERTICAL QUEUE FORM)
            VBox shortcutCard = new VBox(15);
            shortcutCard.getStyleClass().add("card");
            shortcutCard.setPrefWidth(350);
            shortcutCard.setPadding(new javafx.geometry.Insets(20));

            Label shortTitle = new Label("Academic & Admin Shortcuts");
            shortTitle.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

            VBox shortcuts = new VBox(10); // Changed to VBox

            // 1. Fee Setup (Orange)
            Button btnFee = createShortcutBtn("💰 Fee Setup", "/fxml/fee_structures.fxml");
            btnFee.setStyle("-fx-background-color: #f39c12; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 12; -fx-background-radius: 8; -fx-cursor: hand;");

            // 2. Announcements (Blue)
            Button btnAnnounce = createShortcutBtn("📢 Announcements", "/fxml/announcements.fxml");
            btnAnnounce.setStyle("-fx-background-color: #3b82f6; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 12; -fx-background-radius: 8; -fx-cursor: hand;");

            // 3. Report Cards (Purple)
            Button btnReports = createShortcutBtn("📄 Report Cards", "/fxml/report_card.fxml");
            btnReports.setStyle("-fx-background-color: #8b5cf6; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 12; -fx-background-radius: 8; -fx-cursor: hand;");

            // 4. Audit Logs (Dark Slate)
            Button btnAudit = createShortcutBtn("🔒 Audit Logs", "/fxml/audit_logs.fxml");
            btnAudit.setStyle("-fx-background-color: #475569; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 12; -fx-background-radius: 8; -fx-cursor: hand;");

            shortcuts.getChildren().addAll(btnFee, btnAnnounce, btnReports, btnAudit);
            shortcutCard.getChildren().addAll(shortTitle, shortcuts);

            bottomRow.getChildren().addAll(feeCard, attCard, shortcutCard);
            // --- 3. ASSEMBLE ---
            VBox dashboardContent = new VBox(20, heading, sessionSub, statBar, bottomRow);
            dashboardContent.setPadding(new javafx.geometry.Insets(20));

            ScrollPane scrollPane = new ScrollPane(dashboardContent);
            scrollPane.setFitToWidth(true);
            scrollPane.setStyle("-fx-background-color: transparent;");
            contentArea.setCenter(scrollPane);

        } else {
            // --- TEACHER DASHBOARD ---
            Label heading = new Label("Teacher Dashboard");
            heading.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #1e293b;");

            Label subHeading = new Label("Welcome back, " + currentUser.getUsername());
            subHeading.setStyle("-fx-font-size: 14px; -fx-text-fill: #64748b;");

            HBox statCards = new HBox(15);
            int myStudentCount = TeacherDAO.getStudentCountForTeacher(currentUser.getTeacherId());
            int myClasses = TeacherDAO.getClassesForTeacher(currentUser.getTeacherId()).size();
            int pendingGrades = 2; // Hardcoded for mockup

            statCards.getChildren().addAll(
                    createDashboardCard("My Classes", String.valueOf(myClasses), "🏫", "#3b82f6"),
                    createDashboardCard("My Students", String.valueOf(myStudentCount), "👨‍🎓", "#9b59b6"),
                    createDashboardCard("Total Subjects", "5", "📖", "#10b981"),
                    createDashboardCard("Pending Grading", String.valueOf(pendingGrades), "⚠️", "#ef4444")
            );

            // Hardcoded Schedule Table to match mockup
            TableView<String[]> scheduleTable = new TableView<>();
            TableColumn<String[], String> colTime = new TableColumn<>("Time");
            colTime.setCellValueFactory(cd -> new javafx.beans.property.SimpleStringProperty(cd.getValue()[0]));
            TableColumn<String[], String> colClass = new TableColumn<>("Class");
            colClass.setCellValueFactory(cd -> new javafx.beans.property.SimpleStringProperty(cd.getValue()[1]));
            TableColumn<String[], String> colSubj = new TableColumn<>("Subject");
            colSubj.setCellValueFactory(cd -> new javafx.beans.property.SimpleStringProperty(cd.getValue()[2]));
            TableColumn<String[], String> colStatus = new TableColumn<>("Status");
            colStatus.setCellValueFactory(cd -> new javafx.beans.property.SimpleStringProperty(cd.getValue()[3]));

            scheduleTable.getColumns().addAll(colTime, colClass, colSubj, colStatus);

            // Add this after the scheduleTable in the Teacher Dashboard
            HBox quickLinks = new HBox(10);
            quickLinks.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
            quickLinks.setPadding(new javafx.geometry.Insets(10, 0, 0, 0));

            Button btnMyClasses = new Button("My Classes");
            btnMyClasses.setStyle("-fx-background-color: white; -fx-border-color: #cbd5e1; -fx-border-radius: 8; -fx-padding: 10 20; -fx-font-weight: bold; -fx-cursor: hand;");
            btnMyClasses.setOnAction(e -> loadView("/fxml/teacher_classes.fxml", c -> { if(c instanceof TeacherClassesController) ((TeacherClassesController)c).setCurrentUser(currentUser); }));

            Button btnAttendance = new Button("Mark Attendance");
            btnAttendance.setStyle("-fx-background-color: white; -fx-border-color: #cbd5e1; -fx-border-radius: 8; -fx-padding: 10 20; -fx-font-weight: bold; -fx-cursor: hand;");
            btnAttendance.setOnAction(e -> loadView("/fxml/attendance.fxml", c -> { if(c instanceof AttendanceController) ((AttendanceController)c).setCurrentUser(currentUser); }));

            Button btnGrades = new Button("Enter Grades");
            btnGrades.setStyle("-fx-background-color: white; -fx-border-color: #cbd5e1; -fx-border-radius: 8; -fx-padding: 10 20; -fx-font-weight: bold; -fx-cursor: hand;");
            btnGrades.setOnAction(e -> loadView("/fxml/grades.fxml", c -> { if(c instanceof GradeController) ((GradeController)c).setCurrentUser(currentUser); }));

            Button btnAnnounce = new Button("Announcements");
            btnAnnounce.setStyle("-fx-background-color: white; -fx-border-color: #cbd5e1; -fx-border-radius: 8; -fx-padding: 10 20; -fx-font-weight: bold; -fx-cursor: hand;");
            btnAnnounce.setOnAction(e -> loadView("/fxml/announcements.fxml", null));

            quickLinks.getChildren().addAll(btnMyClasses, btnAttendance, btnGrades, btnAnnounce);
           // VBox dashboardContent = new VBox(15, heading, subHeading, statCards, scheduleCard, new Label("Quick Links"), quickLinks);

            ObservableList<String[]> scheduleData = FXCollections.observableArrayList(
                    new String[]{"08:30 AM", "Basic 1", "English Language", "Completed"},
                    new String[]{"09:30 AM", "JHS 1", "Integrated Science", "Ongoing"},
                    new String[]{"11:00 AM", "Basic 3", "ICT", "Upcoming"},
                    new String[]{"12:00 PM", "JHS 3", "Science", "Upcoming"}
            );
            scheduleTable.setItems(scheduleData);
            scheduleTable.setPrefHeight(200);

            VBox scheduleCard = new VBox(10, new Label("Today's Teaching Schedule"), scheduleTable);
            scheduleCard.getStyleClass().add("card");
            scheduleCard.setPadding(new javafx.geometry.Insets(15));

            VBox dashboardContent = new VBox(15, heading, subHeading, statCards, scheduleCard);
            dashboardContent.setPadding(new javafx.geometry.Insets(20));

            ScrollPane scrollPane = new ScrollPane(dashboardContent);
            scrollPane.setFitToWidth(true);
            scrollPane.setStyle("-fx-background-color: transparent;");
            contentArea.setCenter(scrollPane);
        }
    }

    // Helper 1: Create the individual stat blocks for the top bar
    private VBox createStatBlock(String icon, String title, String value) {
        HBox iconBox = new HBox(10);
        iconBox.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
        Label i = new Label(icon); i.setStyle("-fx-font-size: 24px;");
        Label t = new Label(title); t.setStyle("-fx-text-fill: #64748b; -fx-font-size: 12px;");
        iconBox.getChildren().addAll(i, t);

        Label v = new Label(value); v.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #1e293b;");
        VBox box = new VBox(5, iconBox, v);
        return box;
    }

    // Helper 2: Create the shortcut buttons that load the views
    private Button createShortcutBtn(String text, String fxmlPath) {
        Button btn = new Button(text);
        btn.getStyleClass().add("shortcut-btn");
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setOnAction(e -> loadView(fxmlPath, null));
        return btn;
    }

    private VBox createDashboardCard(String title, String value, String icon, String color) {
        VBox card = new VBox(10);
        card.setStyle("-fx-background-color: white; -fx-background-radius: 12; -fx-padding: 15; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.05), 10, 0, 0, 3);");
        card.setPrefWidth(200);

        HBox topRow = new HBox(10);
        topRow.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
        Label iconLabel = new Label(icon);
        iconLabel.setStyle("-fx-font-size: 20px;");
        Label titleLabel = new Label(title);
        titleLabel.setStyle("-fx-text-fill: #64748b; -fx-font-size: 12px; -fx-font-weight: bold;");
        topRow.getChildren().addAll(iconLabel, titleLabel);

        Label valueLabel = new Label(value);
        valueLabel.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: " + color + ";");

        card.getChildren().addAll(topRow, valueLabel);
        return card;
    }

    @FXML
    private void handleLogout() {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/fxml/login.fxml"));
            Stage stage = (Stage) menuBox.getScene().getWindow();
            stage.setScene(new Scene(root, 1200, 800));
            stage.setTitle("School Management System - Login");
            stage.centerOnScreen();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    private HBox createAttendanceStat(String label, int count, String color) {
        HBox box = new HBox(10);
        box.setAlignment(javafx.geometry.Pos.CENTER_LEFT);

        Label title = new Label(label + ":");
        title.setStyle("-fx-text-fill: #64748b; -fx-font-size: 14px; -fx-min-width: 60;");

        Label value = new Label(String.valueOf(count));
        value.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: " + color + ";");

        box.getChildren().addAll(title, value);
        return box;
    }
}