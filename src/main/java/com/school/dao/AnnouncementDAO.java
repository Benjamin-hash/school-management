package com.school.dao;

import com.school.database.Database;
import com.school.models.Announcement;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AnnouncementDAO {

    public static void insert(String title, String message, String targetClass, String priority, int authorId) {
        String sql = "INSERT INTO announcements (title, message, target_class, priority, author_id) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, title);
            ps.setString(2, message);
            ps.setString(3, targetClass);
            ps.setString(4, priority);
            ps.setInt(5, authorId);
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public static List<Announcement> getAll() {
        List<Announcement> list = new ArrayList<>();
        String sql = "SELECT a.title, a.message, a.target_class, a.priority, a.timestamp, COALESCE(u.username, 'Admin') AS author " +
                     "FROM announcements a LEFT JOIN users u ON u.id = a.author_id " +
                     "ORDER BY a.id DESC";
        try (Connection conn = Database.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Announcement(
                        rs.getString("title"), rs.getString("message"),
                        rs.getString("target_class"), rs.getString("priority"),
                        rs.getString("author"), rs.getString("timestamp")
                ));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }
}