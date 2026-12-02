package com.school.dao;

import com.school.database.Database;
import com.school.models.GradeRecord;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class GradeDAO {

    // Update saveGrade to take classScore and examScore
    public static void saveGrade(int studentId, int subjectId, int term, String year, double classScore, double examScore, double totalScore, int enteredBy) {
        String sql = "INSERT INTO grades (student_id, subject_id, term, academic_year, class_score, exam_score, score, entered_by) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?) " +
                "ON CONFLICT(student_id, subject_id, term, academic_year) " +
                "DO UPDATE SET class_score = excluded.class_score, exam_score = excluded.exam_score, score = excluded.score, entered_by = excluded.entered_by";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId); ps.setInt(2, subjectId); ps.setInt(3, term); ps.setString(4, year);
            ps.setDouble(5, classScore); ps.setDouble(6, examScore); ps.setDouble(7, totalScore); ps.setInt(8, enteredBy);
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    // Update getGradesForClass to fetch the new columns
    public static List<GradeRecord> getGradesForClass(int classId, int subjectId, int term, String year) {
        List<GradeRecord> list = new ArrayList<>();
        String sql = "SELECT s.id, s.first_name || ' ' || s.last_name AS full_name, g.class_score, g.exam_score, g.score " +
                "FROM students s " +
                "LEFT JOIN grades g ON g.student_id = s.id AND g.subject_id = ? AND g.term = ? AND g.academic_year = ? " +
                "WHERE s.class_id = ? AND s.status = 'active' ORDER BY s.last_name, s.first_name";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, subjectId); ps.setInt(2, term); ps.setString(3, year); ps.setInt(4, classId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                double cScore = rs.getDouble("class_score");
                double eScore = rs.getDouble("exam_score");
                double total = rs.getDouble("score");
                list.add(new GradeRecord(rs.getInt("id"), rs.getString("full_name"), cScore, eScore, total));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }
}