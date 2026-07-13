package com.huzaifa.sms.ui;

import com.huzaifa.sms.dao.CourseDAO;
import com.huzaifa.sms.model.Course;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class CoursePanel extends JPanel {

    private final CourseDAO courseDAO = new CourseDAO();

    private final DefaultTableModel tableModel;
    private final JTable table;

    private final JTextField codeField = new JTextField();
    private final JTextField nameField = new JTextField();
    private final JSpinner creditSpinner = new JSpinner(new SpinnerNumberModel(3, 1, 6, 1));

    private Integer selectedId = null;

    public CoursePanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        tableModel = new DefaultTableModel(new Object[]{"ID", "Code", "Course Name", "Credit Hours"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) loadSelectedRow();
        });

        JLabel title = new JLabel("Courses");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 16f));
        add(title, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(buildFormPanel(), BorderLayout.SOUTH);

        refreshTable();
    }

    private JPanel buildFormPanel() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Course Details"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        form.add(new JLabel("Course Code:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        codeField.setColumns(12);
        form.add(codeField, gbc);

        gbc.gridx = 2; gbc.weightx = 0;
        form.add(new JLabel("Course Name:"), gbc);
        gbc.gridx = 3; gbc.weightx = 1;
        nameField.setColumns(18);
        form.add(nameField, gbc);

        gbc.gridx = 4; gbc.weightx = 0;
        form.add(new JLabel("Credit Hours:"), gbc);
        gbc.gridx = 5; gbc.weightx = 0;
        form.add(creditSpinner, gbc);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton addBtn = new JButton("Add");
        JButton updateBtn = new JButton("Update");
        JButton deleteBtn = new JButton("Delete");
        JButton clearBtn = new JButton("Clear");

        addBtn.addActionListener(e -> addCourse());
        updateBtn.addActionListener(e -> updateCourse());
        deleteBtn.addActionListener(e -> deleteCourse());
        clearBtn.addActionListener(e -> clearForm());

        buttons.add(addBtn);
        buttons.add(updateBtn);
        buttons.add(deleteBtn);
        buttons.add(clearBtn);

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 6;
        form.add(buttons, gbc);

        return form;
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        List<Course> courses = courseDAO.getAll();
        for (Course c : courses) {
            tableModel.addRow(new Object[]{c.getId(), c.getCourseCode(), c.getCourseName(), c.getCreditHours()});
        }
    }

    private void loadSelectedRow() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        selectedId = (Integer) tableModel.getValueAt(row, 0);
        codeField.setText(String.valueOf(tableModel.getValueAt(row, 1)));
        nameField.setText(String.valueOf(tableModel.getValueAt(row, 2)));
        creditSpinner.setValue(tableModel.getValueAt(row, 3));
    }

    private void addCourse() {
        if (!validateForm()) return;
        try {
            Course c = new Course();
            c.setCourseCode(codeField.getText().trim());
            c.setCourseName(nameField.getText().trim());
            c.setCreditHours((Integer) creditSpinner.getValue());
            courseDAO.insert(c);
            refreshTable();
            clearForm();
            JOptionPane.showMessageDialog(this, "Course added successfully.");
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateCourse() {
        if (selectedId == null) {
            JOptionPane.showMessageDialog(this, "Select a course from the table first.");
            return;
        }
        if (!validateForm()) return;
        try {
            Course c = courseDAO.getById(selectedId);
            c.setCourseCode(codeField.getText().trim());
            c.setCourseName(nameField.getText().trim());
            c.setCreditHours((Integer) creditSpinner.getValue());
            courseDAO.update(c);
            refreshTable();
            clearForm();
            JOptionPane.showMessageDialog(this, "Course updated successfully.");
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteCourse() {
        if (selectedId == null) {
            JOptionPane.showMessageDialog(this, "Select a course from the table first.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "Delete this course? This will also remove related enrollments.",
                "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            courseDAO.delete(selectedId);
            refreshTable();
            clearForm();
        }
    }

    private boolean validateForm() {
        if (codeField.getText().trim().isEmpty() || nameField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Course Code and Name are required.",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        return true;
    }

    private void clearForm() {
        selectedId = null;
        codeField.setText("");
        nameField.setText("");
        creditSpinner.setValue(3);
        table.clearSelection();
    }
}
