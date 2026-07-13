package com.huzaifa.sms.dao;

import com.huzaifa.sms.db.DatabaseManager;
import com.huzaifa.sms.model.Student;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class StudentDAO {

    public List<Student> getAll() {
        String sql = "SELECT * FROM students ORDER BY id DESC";
        List<Student> list = new ArrayList<>();
        try (PreparedStatement ps = DatabaseManager.getConnection().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(map(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to fetch students: " + e.getMessage(), e);
        }
        return list;
    }

    public List<Student> search(String keyword) {
        String sql = """
                SELECT * FROM students
                WHERE name LIKE ? OR roll_no LIKE ? OR department LIKE ?
                ORDER BY id DESC
                """;
        List<Student> list = new ArrayList<>();
        String like = "%" + keyword + "%";
        try (PreparedStatement ps = DatabaseManager.getConnection().prepareStatement(sql)) {
            ps.setString(1, like);
            ps.setString(2, like);
            ps.setString(3, like);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(map(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to search students: " + e.getMessage(), e);
        }
        return list;
    }

    public Student getById(int id) {
        String sql = "SELECT * FROM students WHERE id = ?";
        try (PreparedStatement ps = DatabaseManager.getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return map(rs);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to fetch student: " + e.getMessage(), e);
        }
        return null;
    }

    public int insert(Student s) {
        String sql = """
                INSERT INTO students (roll_no, name, email, phone, department, enrollment_date)
                VALUES (?, ?, ?, ?, ?, ?)
                """;
        try (PreparedStatement ps = DatabaseManager.getConnection()
                .prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            bind(ps, s);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to add student (roll no may already exist): "
                    + e.getMessage(), e);
        }
        return -1;
    }

    public void update(Student s) {
        String sql = """
                UPDATE students
                SET roll_no = ?, name = ?, email = ?, phone = ?, department = ?, enrollment_date = ?
                WHERE id = ?
                """;
        try (PreparedStatement ps = DatabaseManager.getConnection().prepareStatement(sql)) {
            bind(ps, s);
            ps.setInt(7, s.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to update student: " + e.getMessage(), e);
        }
    }

    public void delete(int id) {
        String sql = "DELETE FROM students WHERE id = ?";
        try (PreparedStatement ps = DatabaseManager.getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to delete student: " + e.getMessage(), e);
        }
    }

    private void bind(PreparedStatement ps, Student s) throws SQLException {
        ps.setString(1, s.getRollNo());
        ps.setString(2, s.getName());
        ps.setString(3, s.getEmail());
        ps.setString(4, s.getPhone());
        ps.setString(5, s.getDepartment());
        ps.setString(6, s.getEnrollmentDate());
    }

    private Student map(ResultSet rs) throws SQLException {
        return new Student(
                rs.getInt("id"),
                rs.getString("roll_no"),
                rs.getString("name"),
                rs.getString("email"),
                rs.getString("phone"),
                rs.getString("department"),
                rs.getString("enrollment_date")
        );
    }
}
