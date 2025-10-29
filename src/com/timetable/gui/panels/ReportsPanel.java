package com.timetable.gui.panels;

import com.timetable.dao.*;
import com.timetable.model.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;
import java.util.HashMap;
import java.util.Map;

public class ReportsPanel extends JPanel {
    private CourseDAO courseDAO;
    private TeacherDAO teacherDAO;
    private ClassroomDAO classroomDAO;
    private TimetableDAO timetableDAO;
    
    private JTabbedPane reportTabs;
    private JTable teacherWorkloadTable;
    private JTable roomUtilizationTable;
    private JTable departmentSummaryTable;
    private DefaultTableModel teacherModel, roomModel, deptModel;
    
    public ReportsPanel() {
        initDAOs();
        initComponents();
        generateReports();
    }
    
    private void initDAOs() {
        courseDAO = new CourseDAO();
        teacherDAO = new TeacherDAO();
        classroomDAO = new ClassroomDAO();
        timetableDAO = new TimetableDAO();
    }
    
    private void initComponents() {
        setLayout(new BorderLayout());
        
        // Header
        JLabel headerLabel = new JLabel("System Reports & Analytics", JLabel.CENTER);
        headerLabel.setFont(new Font("Arial", Font.BOLD, 20));
        headerLabel.setBorder(BorderFactory.createEmptyBorder(15, 0, 15, 0));
        
        // Refresh button
        JButton refreshButton = new JButton("Refresh Reports");
        refreshButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                generateReports();
            }
        });
        
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.add(headerLabel, BorderLayout.CENTER);
        headerPanel.add(refreshButton, BorderLayout.EAST);
        
        // Create tabbed reports
        reportTabs = new JTabbedPane();
        reportTabs.addTab("Teacher Workload", createTeacherWorkloadPanel());
        reportTabs.addTab("Room Utilization", createRoomUtilizationPanel());
        reportTabs.addTab("Department Summary", createDepartmentSummaryPanel());
        
        add(headerPanel, BorderLayout.NORTH);
        add(reportTabs, BorderLayout.CENTER);
    }
    
    private JPanel createTeacherWorkloadPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        
        String[] columns = {"Teacher Name", "Department", "Classes Assigned", "Total Hours/Week", "Status"};
        teacherModel = new DefaultTableModel(columns, 0);
        teacherWorkloadTable = new JTable(teacherModel);
        
        JScrollPane scrollPane = new JScrollPane(teacherWorkloadTable);
        scrollPane.setPreferredSize(new Dimension(800, 400));
        
        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }
    
    private JPanel createRoomUtilizationPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        
        String[] columns = {"Room Name", "Building", "Capacity", "Classes Scheduled", "Utilization %", "Status"};
        roomModel = new DefaultTableModel(columns, 0);
        roomUtilizationTable = new JTable(roomModel);
        
        JScrollPane scrollPane = new JScrollPane(roomUtilizationTable);
        scrollPane.setPreferredSize(new Dimension(800, 400));
        
        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }
    
    private JPanel createDepartmentSummaryPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        
        String[] columns = {"Department", "Total Courses", "Total Teachers", "Classes Scheduled", "Avg Classes/Teacher"};
        deptModel = new DefaultTableModel(columns, 0);
        departmentSummaryTable = new JTable(deptModel);
        
        JScrollPane scrollPane = new JScrollPane(departmentSummaryTable);
        scrollPane.setPreferredSize(new Dimension(800, 400));
        
        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }
    
    private void generateReports() {
        generateTeacherWorkloadReport();
        generateRoomUtilizationReport();
        generateDepartmentSummaryReport();
    }
    
    private void generateTeacherWorkloadReport() {
        teacherModel.setRowCount(0);
        
        try {
            List<Teacher> teachers = teacherDAO.getAllTeachers();
            List<TimetableEntry> allEntries = timetableDAO.getAllTimetableEntries();
            
            Map<Integer, Integer> teacherClassCount = new HashMap<Integer, Integer>();
            
            // Count classes per teacher
            for (TimetableEntry entry : allEntries) {
                teacherClassCount.put(entry.getTeacherId(), 
                    teacherClassCount.getOrDefault(entry.getTeacherId(), 0) + 1);
            }
            
            for (Teacher teacher : teachers) {
                int classCount = teacherClassCount.getOrDefault(teacher.getTeacherId(), 0);
                int totalHours = classCount * 2; // Assuming 2 hours per class
                String status = getWorkloadStatus(classCount);
                
                Object[] rowData = {
                    teacher.getName(),
                    teacher.getDepartment(),
                    classCount,
                    totalHours,
                    status
                };
                teacherModel.addRow(rowData);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error generating teacher workload report: " + e.getMessage());
        }
    }
    
    private void generateRoomUtilizationReport() {
        roomModel.setRowCount(0);
        
        try {
            List<Classroom> classrooms = classroomDAO.getAllClassrooms();
            List<TimetableEntry> allEntries = timetableDAO.getAllTimetableEntries();
            
            Map<Integer, Integer> roomClassCount = new HashMap<Integer, Integer>();
            
            // Count classes per room
            for (TimetableEntry entry : allEntries) {
                roomClassCount.put(entry.getRoomId(), 
                    roomClassCount.getOrDefault(entry.getRoomId(), 0) + 1);
            }
            
            // Assuming 25 total time slots per week (5 days * 5 slots)
            int totalSlotsPerWeek = 25;
            
            for (Classroom classroom : classrooms) {
                int classCount = roomClassCount.getOrDefault(classroom.getRoomId(), 0);
                double utilization = (classCount * 100.0) / totalSlotsPerWeek;
                String status = getUtilizationStatus(utilization);
                
                Object[] rowData = {
                    classroom.getRoomName(),
                    classroom.getBuilding(),
                    classroom.getCapacity(),
                    classCount,
                    String.format("%.1f%%", utilization),
                    status
                };
                roomModel.addRow(rowData);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error generating room utilization report: " + e.getMessage());
        }
    }
    
    private void generateDepartmentSummaryReport() {
        deptModel.setRowCount(0);
        
        try {
            List<Course> courses = courseDAO.getAllCourses();
            List<Teacher> teachers = teacherDAO.getAllTeachers();
            List<TimetableEntry> allEntries = timetableDAO.getAllTimetableEntries();
            
            Map<String, Integer> deptCourseCount = new HashMap<String, Integer>();
            Map<String, Integer> deptTeacherCount = new HashMap<String, Integer>();
            Map<String, Integer> deptClassCount = new HashMap<String, Integer>();
            
            // Count courses per department
            for (Course course : courses) {
                deptCourseCount.put(course.getDepartment(), 
                    deptCourseCount.getOrDefault(course.getDepartment(), 0) + 1);
            }
            
            // Count teachers per department
            for (Teacher teacher : teachers) {
                deptTeacherCount.put(teacher.getDepartment(), 
                    deptTeacherCount.getOrDefault(teacher.getDepartment(), 0) + 1);
            }
            
            // Count scheduled classes per department
            for (TimetableEntry entry : allEntries) {
                // Get course department from course code
                for (Course course : courses) {
                    if (course.getCourseId() == entry.getCourseId()) {
                        deptClassCount.put(course.getDepartment(), 
                            deptClassCount.getOrDefault(course.getDepartment(), 0) + 1);
                        break;
                    }
                }
            }
            
            for (String dept : deptCourseCount.keySet()) {
                int courseCount = deptCourseCount.get(dept);
                int teacherCount = deptTeacherCount.getOrDefault(dept, 0);
                int classCount = deptClassCount.getOrDefault(dept, 0);
                double avgClassesPerTeacher = teacherCount > 0 ? (double) classCount / teacherCount : 0;
                
                Object[] rowData = {
                    dept,
                    courseCount,
                    teacherCount,
                    classCount,
                    String.format("%.1f", avgClassesPerTeacher)
                };
                deptModel.addRow(rowData);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error generating department summary report: " + e.getMessage());
        }
    }
    
    private String getWorkloadStatus(int classCount) {
        if (classCount == 0) return "Unassigned";
        else if (classCount <= 3) return "Light Load";
        else if (classCount <= 6) return "Optimal Load";
        else if (classCount <= 9) return "Heavy Load";
        else return "Overloaded";
    }
    
    private String getUtilizationStatus(double utilization) {
        if (utilization == 0) return "Unused";
        else if (utilization <= 30) return "Under-utilized";
        else if (utilization <= 70) return "Well-utilized";
        else if (utilization <= 90) return "Highly-utilized";
        else return "Over-utilized";
    }
}