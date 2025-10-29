package com.timetable.gui.panels;

import com.timetable.dao.TeacherDAO;
import com.timetable.model.Teacher;
import javax.swing.*;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

public class TeacherManagementPanel extends JPanel {
    private JTable teacherTable;
    private DefaultTableModel tableModel;
    private TeacherDAO teacherDAO;
    private JTextField nameField, emailField, departmentField, specializationField, phoneField;
    private JButton addButton, updateButton, deleteButton, clearButton;
    private Teacher selectedTeacher;
    
    public TeacherManagementPanel() {
        teacherDAO = new TeacherDAO();
        initComponents();
        loadTeachers();
    }
    
    private void initComponents() {
        setLayout(new BorderLayout());
        
        JPanel formPanel = createFormPanel();
        JPanel tablePanel = createTablePanel();
        JPanel buttonPanel = createButtonPanel();
        
        add(formPanel, BorderLayout.NORTH);
        add(tablePanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }
    
    private JPanel createFormPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Teacher Information"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        
        // Name
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("Name:"), gbc);
        gbc.gridx = 1;
        nameField = new JTextField(20);
        panel.add(nameField, gbc);
        
        // Email
        gbc.gridx = 2; gbc.gridy = 0;
        panel.add(new JLabel("Email:"), gbc);
        gbc.gridx = 3;
        emailField = new JTextField(20);
        panel.add(emailField, gbc);
        
        // Department
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("Department:"), gbc);
        gbc.gridx = 1;
        departmentField = new JTextField(20);
        panel.add(departmentField, gbc);
        
        // Specialization
        gbc.gridx = 2; gbc.gridy = 1;
        panel.add(new JLabel("Specialization:"), gbc);
        gbc.gridx = 3;
        specializationField = new JTextField(20);
        panel.add(specializationField, gbc);
        
        // Phone
        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(new JLabel("Phone:"), gbc);
        gbc.gridx = 1;
        phoneField = new JTextField(20);
        panel.add(phoneField, gbc);
        
        return panel;
    }
    
    private JPanel createTablePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Teachers List"));
        
        String[] columnNames = {"ID", "Name", "Email", "Department", "Specialization", "Phone"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        teacherTable = new JTable(tableModel);
        teacherTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        teacherTable.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            public void valueChanged(ListSelectionEvent e) {
                if (!e.getValueIsAdjusting()) {
                    int selectedRow = teacherTable.getSelectedRow();
                    if (selectedRow >= 0) {
                        loadSelectedTeacher(selectedRow);
                    }
                }
            }
        });
        
        JScrollPane scrollPane = new JScrollPane(teacherTable);
        scrollPane.setPreferredSize(new Dimension(800, 300));
        
        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }
    
    private JPanel createButtonPanel() {
        JPanel panel = new JPanel(new FlowLayout());
        
        addButton = new JButton("Add Teacher");
        updateButton = new JButton("Update Teacher");
        deleteButton = new JButton("Delete Teacher");
        clearButton = new JButton("Clear Fields");
        
        addButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                addTeacher();
            }
        });
        
        updateButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                updateTeacher();
            }
        });
        
        deleteButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                deleteTeacher();
            }
        });
        
        clearButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                clearFields();
            }
        });
        
        panel.add(addButton);
        panel.add(updateButton);
        panel.add(deleteButton);
        panel.add(clearButton);
        
        return panel;
    }
    
    private void loadTeachers() {
        tableModel.setRowCount(0);
        List<Teacher> teachers = teacherDAO.getAllTeachers();
        for (Teacher teacher : teachers) {
            Object[] rowData = {
                teacher.getTeacherId(),
                teacher.getName(),
                teacher.getEmail(),
                teacher.getDepartment(),
                teacher.getSpecialization(),
                teacher.getPhone()
            };
            tableModel.addRow(rowData);
        }
    }
    
    private void loadSelectedTeacher(int row) {
        selectedTeacher = new Teacher();
        selectedTeacher.setTeacherId((Integer) tableModel.getValueAt(row, 0));
        selectedTeacher.setName((String) tableModel.getValueAt(row, 1));
        selectedTeacher.setEmail((String) tableModel.getValueAt(row, 2));
        selectedTeacher.setDepartment((String) tableModel.getValueAt(row, 3));
        selectedTeacher.setSpecialization((String) tableModel.getValueAt(row, 4));
        selectedTeacher.setPhone((String) tableModel.getValueAt(row, 5));
        
        nameField.setText(selectedTeacher.getName());
        emailField.setText(selectedTeacher.getEmail());
        departmentField.setText(selectedTeacher.getDepartment());
        specializationField.setText(selectedTeacher.getSpecialization());
        phoneField.setText(selectedTeacher.getPhone());
    }
    
    private void addTeacher() {
        if (validateFields()) {
            Teacher teacher = new Teacher();
            teacher.setName(nameField.getText().trim());
            teacher.setEmail(emailField.getText().trim());
            teacher.setDepartment(departmentField.getText().trim());
            teacher.setSpecialization(specializationField.getText().trim());
            teacher.setPhone(phoneField.getText().trim());
            
            if (teacherDAO.addTeacher(teacher)) {
                JOptionPane.showMessageDialog(this, "Teacher added successfully!");
                loadTeachers();
                clearFields();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to add teacher!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void updateTeacher() {
        if (selectedTeacher != null && validateFields()) {
            selectedTeacher.setName(nameField.getText().trim());
            selectedTeacher.setEmail(emailField.getText().trim());
            selectedTeacher.setDepartment(departmentField.getText().trim());
            selectedTeacher.setSpecialization(specializationField.getText().trim());
            selectedTeacher.setPhone(phoneField.getText().trim());
            
            if (teacherDAO.updateTeacher(selectedTeacher)) {
                JOptionPane.showMessageDialog(this, "Teacher updated successfully!");
                loadTeachers();
                clearFields();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to update teacher!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } else {
            JOptionPane.showMessageDialog(this, "Please select a teacher to update!", "Warning", JOptionPane.WARNING_MESSAGE);
        }
    }
    
    private void deleteTeacher() {
        if (selectedTeacher != null) {
            int confirm = JOptionPane.showConfirmDialog(this, 
                "Are you sure you want to delete this teacher?", 
                "Confirm Delete", 
                JOptionPane.YES_NO_OPTION);
            
            if (confirm == JOptionPane.YES_OPTION) {
                if (teacherDAO.deleteTeacher(selectedTeacher.getTeacherId())) {
                    JOptionPane.showMessageDialog(this, "Teacher deleted successfully!");
                    loadTeachers();
                    clearFields();
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to delete teacher!", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        } else {
            JOptionPane.showMessageDialog(this, "Please select a teacher to delete!", "Warning", JOptionPane.WARNING_MESSAGE);
        }
    }
    
    private void clearFields() {
        nameField.setText("");
        emailField.setText("");
        departmentField.setText("");
        specializationField.setText("");
        phoneField.setText("");
        selectedTeacher = null;
        teacherTable.clearSelection();
    }
    
    private boolean validateFields() {
        if (nameField.getText().trim().isEmpty() ||
            emailField.getText().trim().isEmpty() ||
            departmentField.getText().trim().isEmpty()) {
            
            JOptionPane.showMessageDialog(this, "Please fill required fields (Name, Email, Department)!", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        
        // Basic email validation
        String email = emailField.getText().trim();
        if (!email.contains("@") || !email.contains(".")) {
            JOptionPane.showMessageDialog(this, "Please enter a valid email address!", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        
        return true;
    }
}