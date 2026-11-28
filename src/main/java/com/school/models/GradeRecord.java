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

    public GradeRecord(int studentId, String studentName, double score) {
        this.studentId = studentId;
        this.studentName = studentName;

        // Split the existing DB score back into 30/70 for the UI
        this.classScore = new SimpleDoubleProperty(score * 0.30);
        this.examScore = new SimpleDoubleProperty(score * 0.70);
        this.totalScore = new SimpleDoubleProperty(score);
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