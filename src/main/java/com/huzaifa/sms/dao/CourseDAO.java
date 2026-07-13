package com.huzaifa.sms.dao;

import com.huzaifa.sms.db.DatabaseManager;
import com.huzaifa.sms.model.Course;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CourseDAO {

    public List<Course> getAll() {
        String sql = "SELECT * FROM courses ORDER BY id DESC";
        List<Course> list = new ArrayList<>();
        try (PreparedStatement ps = DatabaseManager.getConnection().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(map(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to fetch courses: " + e.getMessage(), e);
        }
        return list;
    }

    public Course getById(int id) {
        String sql = "SELECT * FROM courses WHERE id = ?";
        try (PreparedStatement ps = DatabaseManager.getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return map(rs);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to fetch course: " + e.getMessage(), e);
        }
        return null;
    }

    public int insert(Course c) {
        String sql = "INSERT INTO courses (course_code, course_name, credit_hours) VALUES (?, ?, ?)";
        try (PreparedStatement ps = DatabaseManager.getConnection()
                .prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            bind(ps, c);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to add course (course code may already exist): "
                    + e.getMessage(), e);
        }
        return -1;
    }

    public void update(Course c) {
        String sql = "UPDATE courses SET course_code = ?, course_name = ?, credit_hours = ? WHERE id = ?";
        try (PreparedStatement ps = DatabaseManager.getConnection().prepareStatement(sql)) {
            bind(ps, c);
            ps.setInt(4, c.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to update course: " + e.getMessage(), e);
        }
    }

    public void delete(int id) {
        String sql = "DELETE FROM courses WHERE id = ?";
        try (PreparedStatement ps = DatabaseManager.getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to delete course: " + e.getMessage(), e);
        }
    }

    private void bind(PreparedStatement ps, Course c) throws SQLException {
        ps.setString(1, c.getCourseCode());
        ps.setString(2, c.getCourseName());
        ps.setInt(3, c.getCreditHours());
    }

    private Course map(ResultSet rs) throws SQLException {
        return new Course(
                rs.getInt("id"),
                rs.getString("course_code"),
                rs.getString("course_name"),
                rs.getInt("credit_hours")
        );
    }
}
