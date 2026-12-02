package com.school.models;

import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.DoubleProperty;

public class GradeRecord {
    private final int studentId;
    private final String studentName;
    private final DoubleProperty classScore;
    private final DoubleProperty examScore;
    private final DoubleProperty totalScore;

    public GradeRecord(int studentId, String studentName, double classScore, double examScore, double totalScore) {
        this.studentId = studentId;
        this.studentName = studentName;
        this.classScore = new SimpleDoubleProperty(classScore);
        this.examScore = new SimpleDoubleProperty(examScore);
        this.totalScore = new SimpleDoubleProperty(totalScore);
    }

    public int getStudentId() { return studentId; }
    public String getStudentName() { return studentName; }

    public double getClassScore() { return classScore.get(); }
    public void setClassScore(double val) {
        this.classScore.set(val);
        updateTotal();
    }
    public DoubleProperty classScoreProperty() { return classScore; }

    public double getExamScore() { return examScore.get(); }
    public void setExamScore(double val) {
        this.examScore.set(val);
        updateTotal();
    }
    public DoubleProperty examScoreProperty() { return examScore; }

    public double getTotalScore() { return totalScore.get(); }
    public DoubleProperty totalScoreProperty() { return totalScore; }

    private void updateTotal() {
        this.totalScore.set(this.classScore.get() + this.examScore.get());
    }

    public String getGradeLetter() {
        double t = getTotalScore();
        if (t >= 80) return "A+";
        if (t >= 70) return "A";
        if (t >= 60) return "B";
        if (t >= 50) return "C";
        if (t >= 40) return "D";
        return "F";
    }
}