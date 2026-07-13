package com.huzaifa.sms.dao;

import com.huzaifa.sms.db.DatabaseManager;
import com.huzaifa.sms.model.Enrollment;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class EnrollmentDAO {

    private static final String JOIN_SELECT = """
            SELECT e.id, e.student_id, e.course_id, e.semester, e.grade,
                   s.name AS student_name, s.roll_no,
                   c.course_code, c.course_name
            FROM enrollments e
            JOIN students s ON s.id = e.student_id
            JOIN courses  c ON c.id = e.course_id
            """;

    public List<Enrollment> getAll() {
        String sql = JOIN_SELECT + " ORDER BY e.id DESC";
        List<Enrollment> list = new ArrayList<>();
        try (PreparedStatement ps = DatabaseManager.getConnection().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(map(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to fetch enrollments: " + e.getMessage(), e);
        }
        return list;
    }

    public List<Enrollment> getByStudent(int studentId) {
        String sql = JOIN_SELECT + " WHERE e.student_id = ? ORDER BY e.id DESC";
        List<Enrollment> list = new ArrayList<>();
        try (PreparedStatement ps = DatabaseManager.getConnection().prepareStatement(sql)) {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(map(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to fetch enrollments for student: " + e.getMessage(), e);
        }
        return list;
    }

    public int enroll(int studentId, int courseId, String semester) {
        String sql = "INSERT INTO enrollments (student_id, course_id, semester) VALUES (?, ?, ?)";
        try (PreparedStatement ps = DatabaseManager.getConnection()
                .prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, studentId);
            ps.setInt(2, courseId);
            ps.setString(3, semester);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to enroll student (already enrolled in this course/semester?): "
                    + e.getMessage(), e);
        }
        return -1;
    }

    public void updateGrade(int enrollmentId, String grade) {
        String sql = "UPDATE enrollments SET grade = ? WHERE id = ?";
        try (PreparedStatement ps = DatabaseManager.getConnection().prepareStatement(sql)) {
            ps.setString(1, grade);
            ps.setInt(2, enrollmentId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to update grade: " + e.getMessage(), e);
        }
    }

    public void delete(int enrollmentId) {
        String sql = "DELETE FROM enrollments WHERE id = ?";
        try (PreparedStatement ps = DatabaseManager.getConnection().prepareStatement(sql)) {
            ps.setInt(1, enrollmentId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to remove enrollment: " + e.getMessage(), e);
        }
    }

    private Enrollment map(ResultSet rs) throws SQLException {
        return new Enrollment(
                rs.getInt("id"),
                rs.getInt("student_id"),
                rs.getInt("course_id"),
                rs.getString("student_name"),
                rs.getString("roll_no"),
                rs.getString("course_code"),
                rs.getString("course_name"),
                rs.getString("semester"),
                rs.getString("grade")
        );
    }
}
