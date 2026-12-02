package com.school.models;


    public class ReportCardRow {
        private final String subjectName;
        private final double classScore;
        private final double examScore;
        private final double totalScore;

        public ReportCardRow(String subjectName, double classScore, double examScore, double totalScore) {
            this.subjectName = subjectName;
            this.classScore = classScore;
            this.examScore = examScore;
            this.totalScore = totalScore;
        }

        public String getSubjectName() { return subjectName; }
        public double getClassScore() { return classScore; }
        public double getExamScore() { return examScore; }
        public double getTotalScore() { return totalScore; }

        public String getGradeLetter() {
            if (totalScore >= 80) return "A+";
            if (totalScore >= 70) return "A";
            if (totalScore >= 60) return "B";
            if (totalScore >= 50) return "C";
            if (totalScore >= 40) return "D";
            return "F";
        }
    }
