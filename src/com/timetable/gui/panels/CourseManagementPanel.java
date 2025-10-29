package com.timetable.gui.panels;

import com.timetable.dao.CourseDAO;
import com.timetable.model.Course;
import javax.swing.*;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

public class CourseManagementPanel extends JPanel {
    private JTable courseTable;
    private DefaultTableModel tableModel;
    private CourseDAO courseDAO;
    private JTextField codeField, nameField, creditsField, departmentField, semesterField;
    private JButton addButton, updateButton, deleteButton, clearButton;
    private Course selectedCourse;
    
    public CourseManagementPanel() {
        courseDAO = new CourseDAO();
        initComponents();
        loadCourses();
    }
    
    private void initComponents() {
        setLayout(new BorderLayout());
        
        // Create form panel
        JPanel formPanel = createFormPanel();
        
        // Create table panel
        JPanel tablePanel = createTablePanel();
        
        // Create button panel
        JPanel buttonPanel = createButtonPanel();
        
        add(formPanel, BorderLayout.NORTH);
        add(tablePanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }
    
    private JPanel createFormPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Course Information"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        
        // Course Code
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("Course Code:"), gbc);
        gbc.gridx = 1;
        codeField = new JTextField(15);
        panel.add(codeField, gbc);
        
        // Course Name
        gbc.gridx = 2; gbc.gridy = 0;
        panel.add(new JLabel("Course Name:"), gbc);
        gbc.gridx = 3;
        nameField = new JTextField(20);
        panel.add(nameField, gbc);
        
        // Credits
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("Credits:"), gbc);
        gbc.gridx = 1;
        creditsField = new JTextField(15);
        panel.add(creditsField, gbc);
        
        // Department
        gbc.gridx = 2; gbc.gridy = 1;
        panel.add(new JLabel("Department:"), gbc);
        gbc.gridx = 3;
        departmentField = new JTextField(20);
        panel.add(departmentField, gbc);
        
        // Semester
        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(new JLabel("Semester:"), gbc);
        gbc.gridx = 1;
        semesterField = new JTextField(15);
        panel.add(semesterField, gbc);
        
        return panel;
    }
    
    private JPanel createTablePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Courses List"));
        
        String[] columnNames = {"ID", "Code", "Name", "Credits", "Department", "Semester"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        courseTable = new JTable(tableModel);
        courseTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        courseTable.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            public void valueChanged(ListSelectionEvent e) {
                if (!e.getValueIsAdjusting()) {
                    int selectedRow = courseTable.getSelectedRow();
                    if (selectedRow >= 0) {
                        loadSelectedCourse(selectedRow);
                    }
                }
            }
        });
        
        JScrollPane scrollPane = new JScrollPane(courseTable);
        scrollPane.setPreferredSize(new Dimension(800, 300));
        
        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }
    
    private JPanel createButtonPanel() {
        JPanel panel = new JPanel(new FlowLayout());
        
        addButton = new JButton("Add Course");
        updateButton = new JButton("Update Course");
        deleteButton = new JButton("Delete Course");
        clearButton = new JButton("Clear Fields");
        
        addButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                addCourse();
            }
        });
        
        updateButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                updateCourse();
            }
        });
        
        deleteButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                deleteCourse();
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
    
    private void loadCourses() {
        tableModel.setRowCount(0);
        List<Course> courses = courseDAO.getAllCourses();
        for (Course course : courses) {
            Object[] rowData = {
                course.getCourseId(),
                course.getCourseCode(),
                course.getCourseName(),
                course.getCredits(),
                course.getDepartment(),
                course.getSemester()
            };
            tableModel.addRow(rowData);
        }
    }
    
    private void loadSelectedCourse(int row) {
        selectedCourse = new Course();
        selectedCourse.setCourseId((Integer) tableModel.getValueAt(row, 0));
        selectedCourse.setCourseCode((String) tableModel.getValueAt(row, 1));
        selectedCourse.setCourseName((String) tableModel.getValueAt(row, 2));
        selectedCourse.setCredits((Integer) tableModel.getValueAt(row, 3));
        selectedCourse.setDepartment((String) tableModel.getValueAt(row, 4));
        selectedCourse.setSemester((Integer) tableModel.getValueAt(row, 5));
        
        codeField.setText(selectedCourse.getCourseCode());
        nameField.setText(selectedCourse.getCourseName());
        creditsField.setText(String.valueOf(selectedCourse.getCredits()));
        departmentField.setText(selectedCourse.getDepartment());
        semesterField.setText(String.valueOf(selectedCourse.getSemester()));
    }
    
    private void addCourse() {
        if (validateFields()) {
            Course course = new Course();
            course.setCourseCode(codeField.getText().trim());
            course.setCourseName(nameField.getText().trim());
            course.setCredits(Integer.parseInt(creditsField.getText().trim()));
            course.setDepartment(departmentField.getText().trim());
            course.setSemester(Integer.parseInt(semesterField.getText().trim()));
            
            if (courseDAO.addCourse(course)) {
                JOptionPane.showMessageDialog(this, "Course added successfully!");
                loadCourses();
                clearFields();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to add course!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void updateCourse() {
        if (selectedCourse != null && validateFields()) {
            selectedCourse.setCourseCode(codeField.getText().trim());
            selectedCourse.setCourseName(nameField.getText().trim());
            selectedCourse.setCredits(Integer.parseInt(creditsField.getText().trim()));
            selectedCourse.setDepartment(departmentField.getText().trim());
            selectedCourse.setSemester(Integer.parseInt(semesterField.getText().trim()));
            
            if (courseDAO.updateCourse(selectedCourse)) {
                JOptionPane.showMessageDialog(this, "Course updated successfully!");
                loadCourses();
                clearFields();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to update course!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } else {
            JOptionPane.showMessageDialog(this, "Please select a course to update!", "Warning", JOptionPane.WARNING_MESSAGE);
        }
    }
    
    private void deleteCourse() {
        if (selectedCourse != null) {
            int confirm = JOptionPane.showConfirmDialog(this, 
                "Are you sure you want to delete this course?", 
                "Confirm Delete", 
                JOptionPane.YES_NO_OPTION);
            
            if (confirm == JOptionPane.YES_OPTION) {
                if (courseDAO.deleteCourse(selectedCourse.getCourseId())) {
                    JOptionPane.showMessageDialog(this, "Course deleted successfully!");
                    loadCourses();
                    clearFields();
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to delete course!", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        } else {
            JOptionPane.showMessageDialog(this, "Please select a course to delete!", "Warning", JOptionPane.WARNING_MESSAGE);
        }
    }
    
    private void clearFields() {
        codeField.setText("");
        nameField.setText("");
        creditsField.setText("");
        departmentField.setText("");
        semesterField.setText("");
        selectedCourse = null;
        courseTable.clearSelection();
    }
    
    private boolean validateFields() {
        if (codeField.getText().trim().isEmpty() ||
            nameField.getText().trim().isEmpty() ||
            creditsField.getText().trim().isEmpty() ||
            departmentField.getText().trim().isEmpty() ||
            semesterField.getText().trim().isEmpty()) {
            
            JOptionPane.showMessageDialog(this, "Please fill all fields!", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        
        try {
            Integer.parseInt(creditsField.getText().trim());
            Integer.parseInt(semesterField.getText().trim());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Credits and Semester must be valid numbers!", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        
        return true;
    }
}