package com.huzaifa.sms.ui;

import com.huzaifa.sms.dao.StudentDAO;
import com.huzaifa.sms.model.Student;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;

public class StudentPanel extends JPanel {

    private final StudentDAO studentDAO = new StudentDAO();

    private final DefaultTableModel tableModel;
    private final JTable table;

    private final JTextField rollNoField = new JTextField();
    private final JTextField nameField = new JTextField();
    private final JTextField emailField = new JTextField();
    private final JTextField phoneField = new JTextField();
    private final JTextField departmentField = new JTextField();
    private final JTextField searchField = new JTextField();

    private Integer selectedId = null;

    public StudentPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        tableModel = new DefaultTableModel(
                new Object[]{"ID", "Roll No", "Name", "Email", "Phone", "Department", "Enrolled"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) loadSelectedRow();
        });

        add(buildTopBar(), BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(buildFormPanel(), BorderLayout.SOUTH);

        refreshTable(null);
    }

    private JPanel buildTopBar() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        JLabel title = new JLabel("Students");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 16f));
        panel.add(title, BorderLayout.WEST);

        JPanel searchPanel = new JPanel(new BorderLayout(5, 5));
        searchField.setColumns(20);
        JButton searchBtn = new JButton("Search");
        JButton clearSearchBtn = new JButton("Clear");
        searchBtn.addActionListener(e -> refreshTable(searchField.getText().trim()));
        clearSearchBtn.addActionListener(e -> {
            searchField.setText("");
            refreshTable(null);
        });
        JPanel searchButtons = new JPanel();
        searchButtons.add(searchBtn);
        searchButtons.add(clearSearchBtn);
        searchPanel.add(new JLabel("Search: "), BorderLayout.WEST);
        searchPanel.add(searchField, BorderLayout.CENTER);
        searchPanel.add(searchButtons, BorderLayout.EAST);

        panel.add(searchPanel, BorderLayout.EAST);
        return panel;
    }

    private JPanel buildFormPanel() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Student Details"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        addField(form, gbc, 0, 0, "Roll No:", rollNoField);
        addField(form, gbc, 2, 0, "Name:", nameField);
        addField(form, gbc, 0, 1, "Email:", emailField);
        addField(form, gbc, 2, 1, "Phone:", phoneField);
        addField(form, gbc, 0, 2, "Department:", departmentField);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton addBtn = new JButton("Add");
        JButton updateBtn = new JButton("Update");
        JButton deleteBtn = new JButton("Delete");
        JButton clearBtn = new JButton("Clear");

        addBtn.addActionListener(e -> addStudent());
        updateBtn.addActionListener(e -> updateStudent());
        deleteBtn.addActionListener(e -> deleteStudent());
        clearBtn.addActionListener(e -> clearForm());

        buttons.add(addBtn);
        buttons.add(updateBtn);
        buttons.add(deleteBtn);
        buttons.add(clearBtn);

        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 4;
        form.add(buttons, gbc);

        return form;
    }

    private void addField(JPanel form, GridBagConstraints gbc, int x, int y, String label, JTextField field) {
        gbc.gridwidth = 1;
        gbc.gridx = x;
        gbc.gridy = y;
        gbc.weightx = 0;
        form.add(new JLabel(label), gbc);

        gbc.gridx = x + 1;
        gbc.weightx = 1;
        field.setColumns(15);
        form.add(field, gbc);
    }

    private void refreshTable(String keyword) {
        tableModel.setRowCount(0);
        List<Student> students = (keyword == null || keyword.isEmpty())
                ? studentDAO.getAll()
                : studentDAO.search(keyword);
        for (Student s : students) {
            tableModel.addRow(new Object[]{
                    s.getId(), s.getRollNo(), s.getName(), s.getEmail(),
                    s.getPhone(), s.getDepartment(), s.getEnrollmentDate()
            });
        }
    }

    private void loadSelectedRow() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        selectedId = (Integer) tableModel.getValueAt(row, 0);
        rollNoField.setText(String.valueOf(tableModel.getValueAt(row, 1)));
        nameField.setText(String.valueOf(tableModel.getValueAt(row, 2)));
        emailField.setText(str(tableModel.getValueAt(row, 3)));
        phoneField.setText(str(tableModel.getValueAt(row, 4)));
        departmentField.setText(str(tableModel.getValueAt(row, 5)));
    }

    private String str(Object o) {
        return o == null ? "" : o.toString();
    }

    private void addStudent() {
        if (!validateForm()) return;
        try {
            Student s = new Student();
            s.setRollNo(rollNoField.getText().trim());
            s.setName(nameField.getText().trim());
            s.setEmail(emailField.getText().trim());
            s.setPhone(phoneField.getText().trim());
            s.setDepartment(departmentField.getText().trim());
            s.setEnrollmentDate(LocalDate.now().toString());
            studentDAO.insert(s);
            refreshTable(null);
            clearForm();
            JOptionPane.showMessageDialog(this, "Student added successfully.");
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateStudent() {
        if (selectedId == null) {
            JOptionPane.showMessageDialog(this, "Select a student from the table first.");
            return;
        }
        if (!validateForm()) return;
        try {
            Student s = studentDAO.getById(selectedId);
            s.setRollNo(rollNoField.getText().trim());
            s.setName(nameField.getText().trim());
            s.setEmail(emailField.getText().trim());
            s.setPhone(phoneField.getText().trim());
            s.setDepartment(departmentField.getText().trim());
            studentDAO.update(s);
            refreshTable(null);
            clearForm();
            JOptionPane.showMessageDialog(this, "Student updated successfully.");
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteStudent() {
        if (selectedId == null) {
            JOptionPane.showMessageDialog(this, "Select a student from the table first.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "Delete this student? This will also remove their enrollments.",
                "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            studentDAO.delete(selectedId);
            refreshTable(null);
            clearForm();
        }
    }

    private boolean validateForm() {
        if (rollNoField.getText().trim().isEmpty() || nameField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Roll No and Name are required.",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        return true;
    }

    private void clearForm() {
        selectedId = null;
        rollNoField.setText("");
        nameField.setText("");
        emailField.setText("");
        phoneField.setText("");
        departmentField.setText("");
        table.clearSelection();
    }
}
