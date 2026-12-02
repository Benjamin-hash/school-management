package com.school.dao;

import com.school.database.Database;
import com.school.models.ReportCardRow;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ReportCardDAO {
    public static List<ReportCardRow> getReportCard(int studentId, int term, String year) {
        List<ReportCardRow> list = new ArrayList<>();
        String sql = "SELECT s.name AS subject_name, g.class_score, g.exam_score, g.score " +
                "FROM grades g JOIN subjects s ON s.id = g.subject_id " +
                "WHERE g.student_id = ? AND g.term = ? AND TRIM(g.academic_year) = TRIM(?) ORDER BY s.name";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId); ps.setInt(2, term); ps.setString(3, year);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                // We need to update ReportCardRow to hold the split scores
                list.add(new ReportCardRow(
                        rs.getString("subject_name"),
                        rs.getDouble("class_score"),
                        rs.getDouble("exam_score"),
                        rs.getDouble("score")
                ));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }
    public static String[] getRemarks(int studentId, int term, String year) {
        String[] remarks = new String[]{"", ""}; // [0] = Teacher, [1] = Headmaster
        String sql = "SELECT teacher_remark, headmaster_remark FROM report_card_remarks WHERE student_id = ? AND term = ? AND academic_year = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId); ps.setInt(2, term); ps.setString(3, year);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                remarks[0] = rs.getString("teacher_remark") != null ? rs.getString("teacher_remark") : "";
                remarks[1] = rs.getString("headmaster_remark") != null ? rs.getString("headmaster_remark") : "";
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return remarks;
    }

    public static void saveRemarks(int studentId, int term, String year, String teacherRemark, String headmasterRemark) {
        String sql = "INSERT INTO report_card_remarks (student_id, term, academic_year, teacher_remark, headmaster_remark) " +
                "VALUES (?, ?, ?, ?, ?) " +
                "ON CONFLICT(student_id, term, academic_year) DO UPDATE SET " +
                "teacher_remark = excluded.teacher_remark, headmaster_remark = excluded.headmaster_remark";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId); ps.setInt(2, term); ps.setString(3, year);
            ps.setString(4, teacherRemark); ps.setString(5, headmasterRemark);
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }
}