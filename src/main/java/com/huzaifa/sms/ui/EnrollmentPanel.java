package com.huzaifa.sms.ui;

import com.huzaifa.sms.dao.CourseDAO;
import com.huzaifa.sms.dao.EnrollmentDAO;
import com.huzaifa.sms.dao.StudentDAO;
import com.huzaifa.sms.model.Course;
import com.huzaifa.sms.model.Enrollment;
import com.huzaifa.sms.model.Student;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class EnrollmentPanel extends JPanel {

    private final StudentDAO studentDAO = new StudentDAO();
    private final CourseDAO courseDAO = new CourseDAO();
    private final EnrollmentDAO enrollmentDAO = new EnrollmentDAO();

    private final JComboBox<Student> studentCombo = new JComboBox<>();
    private final JComboBox<Course> courseCombo = new JComboBox<>();
    private final JTextField semesterField = new JTextField();
    private final String[] gradeOptions = {"", "A+", "A", "A-", "B+", "B", "B-", "C+", "C", "C-", "D", "F"};
    private final JComboBox<String> gradeCombo = new JComboBox<>(gradeOptions);

    private final DefaultTableModel tableModel;
    private final JTable table;

    public EnrollmentPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        tableModel = new DefaultTableModel(
                new Object[]{"Enroll ID", "Roll No", "Student", "Course Code", "Course Name", "Semester", "Grade"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) loadSelectedGrade();
        });

        JLabel title = new JLabel("Course Enrollment & Grades");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 16f));
        add(title, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(buildFormPanel(), BorderLayout.SOUTH);

        refreshCombos();
        refreshTable();
    }

    private JPanel buildFormPanel() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Enroll Student / Assign Grade"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        form.add(new JLabel("Student:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        studentCombo.setPreferredSize(new Dimension(180, studentCombo.getPreferredSize().height));
        form.add(studentCombo, gbc);

        gbc.gridx = 2; gbc.weightx = 0;
        form.add(new JLabel("Course:"), gbc);
        gbc.gridx = 3; gbc.weightx = 1;
        courseCombo.setPreferredSize(new Dimension(200, courseCombo.getPreferredSize().height));
        form.add(courseCombo, gbc);

        gbc.gridx = 4; gbc.weightx = 0;
        form.add(new JLabel("Semester:"), gbc);
        gbc.gridx = 5; gbc.weightx = 0.5;
        semesterField.setColumns(8);
        semesterField.setText("Fall 2026");
        form.add(semesterField, gbc);

        JButton enrollBtn = new JButton("Enroll");
        enrollBtn.addActionListener(e -> enrollStudent());
        gbc.gridx = 6; gbc.weightx = 0;
        form.add(enrollBtn, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        form.add(new JLabel("Grade (for selected row):"), gbc);
        gbc.gridx = 1; gbc.weightx = 0;
        form.add(gradeCombo, gbc);

        JButton saveGradeBtn = new JButton("Save Grade");
        JButton removeBtn = new JButton("Remove Enrollment");
        JButton refreshBtn = new JButton("Refresh Lists");
        saveGradeBtn.addActionListener(e -> saveGrade());
        removeBtn.addActionListener(e -> removeEnrollment());
        refreshBtn.addActionListener(e -> {
            refreshCombos();
            refreshTable();
        });

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttons.add(saveGradeBtn);
        buttons.add(removeBtn);
        buttons.add(refreshBtn);
        gbc.gridx = 2; gbc.gridy = 1; gbc.gridwidth = 5;
        form.add(buttons, gbc);

        return form;
    }

    private void refreshCombos() {
        studentCombo.removeAllItems();
        List<Student> students = studentDAO.getAll();
        for (Student s : students) studentCombo.addItem(s);

        courseCombo.removeAllItems();
        List<Course> courses = courseDAO.getAll();
        for (Course c : courses) courseCombo.addItem(c);
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        List<Enrollment> enrollments = enrollmentDAO.getAll();
        for (Enrollment en : enrollments) {
            tableModel.addRow(new Object[]{
                    en.getId(), en.getRollNo(), en.getStudentName(),
                    en.getCourseCode(), en.getCourseName(), en.getSemester(), en.getGrade()
            });
        }
    }

    private void loadSelectedGrade() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        Object grade = tableModel.getValueAt(row, 6);
        gradeCombo.setSelectedItem(grade == null ? "" : grade.toString());
    }

    private void enrollStudent() {
        Student s = (Student) studentCombo.getSelectedItem();
        Course c = (Course) courseCombo.getSelectedItem();
        String semester = semesterField.getText().trim();
        if (s == null || c == null) {
            JOptionPane.showMessageDialog(this, "Add at least one student and one course first.",
                    "Missing Data", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (semester.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Semester is required.",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            enrollmentDAO.enroll(s.getId(), c.getId(), semester);
            refreshTable();
            JOptionPane.showMessageDialog(this, "Enrolled successfully.");
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void saveGrade() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select an enrollment row first.");
            return;
        }
        int enrollmentId = (Integer) tableModel.getValueAt(row, 0);
        String grade = (String) gradeCombo.getSelectedItem();
        enrollmentDAO.updateGrade(enrollmentId, grade == null || grade.isEmpty() ? null : grade);
        refreshTable();
    }

    private void removeEnrollment() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select an enrollment row first.");
            return;
        }
        int enrollmentId = (Integer) tableModel.getValueAt(row, 0);
        int confirm = JOptionPane.showConfirmDialog(this, "Remove this enrollment?",
                "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            enrollmentDAO.delete(enrollmentId);
            refreshTable();
        }
    }
}
