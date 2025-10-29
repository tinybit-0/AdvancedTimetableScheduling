package com.timetable.gui.panels;

import com.timetable.dao.TimetableDAO;
import com.timetable.model.TimetableEntry;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

public class TimetableViewPanel extends JPanel {
    private TimetableDAO timetableDAO;
    private JTable timetableTable;
    private DefaultTableModel tableModel;
    private JTextField semesterField;
    private JTextField academicYearField;
    private JButton refreshButton;
    private JButton viewAllButton;
    private JLabel statusLabel;
    
    public TimetableViewPanel() {
        timetableDAO = new TimetableDAO();
        initComponents();
        loadTimetable();
    }
    
    private void initComponents() {
        setLayout(new BorderLayout());
        
        // Filter panel
        JPanel filterPanel = createFilterPanel();
        
        // Table panel
        JPanel tablePanel = createTablePanel();
        
        // Status panel
        JPanel statusPanel = createStatusPanel();
        
        add(filterPanel, BorderLayout.NORTH);
        add(tablePanel, BorderLayout.CENTER);
        add(statusPanel, BorderLayout.SOUTH);
    }
    
    private JPanel createFilterPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panel.setBorder(BorderFactory.createTitledBorder("Filter Options"));
        
        panel.add(new JLabel("Semester:"));
        semesterField = new JTextField("1", 5);
        panel.add(semesterField);
        
        panel.add(new JLabel("Academic Year:"));
        academicYearField = new JTextField("2024-25", 8);
        panel.add(academicYearField);
        
        refreshButton = new JButton("Filter & Refresh");
        refreshButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                loadTimetable();
            }
        });
        panel.add(refreshButton);
        
        viewAllButton = new JButton("View All");
        viewAllButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                loadAllTimetables();
            }
        });
        panel.add(viewAllButton);
        
        return panel;
    }
    
    private JPanel createTablePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Current Timetable"));
        
        String[] columnNames = {"Schedule ID", "Course Code", "Course Name", "Teacher", "Classroom", "Time Slot", "Semester", "Academic Year"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        timetableTable = new JTable(tableModel);
        timetableTable.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        timetableTable.setRowHeight(25);
        
        // Set column widths
        timetableTable.getColumnModel().getColumn(0).setPreferredWidth(50);  // ID
        timetableTable.getColumnModel().getColumn(1).setPreferredWidth(80);  // Course Code
        timetableTable.getColumnModel().getColumn(2).setPreferredWidth(200); // Course Name
        timetableTable.getColumnModel().getColumn(3).setPreferredWidth(150); // Teacher
        timetableTable.getColumnModel().getColumn(4).setPreferredWidth(100); // Classroom
        timetableTable.getColumnModel().getColumn(5).setPreferredWidth(150); // Time Slot
        timetableTable.getColumnModel().getColumn(6).setPreferredWidth(60);  // Semester
        timetableTable.getColumnModel().getColumn(7).setPreferredWidth(80);  // Academic Year
        
        JScrollPane scrollPane = new JScrollPane(timetableTable);
        scrollPane.setPreferredSize(new Dimension(900, 400));
        
        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }
    
    private JPanel createStatusPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        statusLabel = new JLabel("Ready");
        statusLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        panel.add(statusLabel);
        return panel;
    }
    
    private void loadTimetable() {
        try {
            tableModel.setRowCount(0);
            
            if (semesterField.getText().trim().isEmpty() || academicYearField.getText().trim().isEmpty()) {
                statusLabel.setText("Please enter semester and academic year");
                return;
            }
            
            int semester = Integer.parseInt(semesterField.getText().trim());
            String academicYear = academicYearField.getText().trim();
            
            List<TimetableEntry> entries = timetableDAO.getTimetableBySemester(semester, academicYear);
            
            for (TimetableEntry entry : entries) {
                Object[] rowData = {
                    entry.getScheduleId(),
                    entry.getCourseCode(),
                    entry.getCourseName(),
                    entry.getTeacherName(),
                    entry.getRoomName(),
                    entry.getSlotName(),
                    entry.getSemester(),
                    entry.getAcademicYear()
                };
                tableModel.addRow(rowData);
            }
            
            statusLabel.setText("Loaded " + entries.size() + " scheduled classes for Semester " + semester + ", " + academicYear);
            
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Please enter a valid semester number!", "Error", JOptionPane.ERROR_MESSAGE);
            statusLabel.setText("Error: Invalid semester number");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error loading timetable: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            statusLabel.setText("Error loading timetable");
        }
    }
    
    private void loadAllTimetables() {
        try {
            tableModel.setRowCount(0);
            
            List<TimetableEntry> entries = timetableDAO.getAllTimetableEntries();
            
            for (TimetableEntry entry : entries) {
                Object[] rowData = {
                    entry.getScheduleId(),
                    entry.getCourseCode(),
                    entry.getCourseName(),
                    entry.getTeacherName(),
                    entry.getRoomName(),
                    entry.getSlotName(),
                    entry.getSemester(),
                    entry.getAcademicYear()
                };
                tableModel.addRow(rowData);
            }
            
            statusLabel.setText("Loaded all " + entries.size() + " scheduled classes");
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error loading timetable: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            statusLabel.setText("Error loading timetable");
        }
    }
    
    public void refreshData() {
        loadTimetable();
    }
}