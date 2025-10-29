package com.timetable.gui.panels;

import com.timetable.dao.*;
import com.timetable.model.*;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;
import java.util.ArrayList;
import java.util.Random;

public class BulkSchedulingPanel extends JPanel {
    private CourseDAO courseDAO;
    private TeacherDAO teacherDAO;
    private ClassroomDAO classroomDAO;
    private TimeSlotDAO timeSlotDAO;
    private TimetableDAO timetableDAO;
    
    private JTextField semesterField;
    private JTextField academicYearField;
    private JComboBox<String> departmentCombo;
    private JButton autoScheduleButton;
    private JButton clearSemesterButton;
    private JTextArea logArea;
    private JProgressBar progressBar;
    
    public BulkSchedulingPanel() {
        initDAOs();
        initComponents();
        loadDepartments();
    }
    
    private void initDAOs() {
        courseDAO = new CourseDAO();
        teacherDAO = new TeacherDAO();
        classroomDAO = new ClassroomDAO();
        timeSlotDAO = new TimeSlotDAO();
        timetableDAO = new TimetableDAO();
    }
    
    private void initComponents() {
        setLayout(new BorderLayout());
        
        JPanel controlPanel = createControlPanel();
        JPanel logPanel = createLogPanel();
        
        add(controlPanel, BorderLayout.NORTH);
        add(logPanel, BorderLayout.CENTER);
    }
    
    private JPanel createControlPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Bulk Scheduling Tools"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        
        // Semester
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("Semester:"), gbc);
        gbc.gridx = 1;
        semesterField = new JTextField("1", 10);
        panel.add(semesterField, gbc);
        
        // Academic Year
        gbc.gridx = 2; gbc.gridy = 0;
        panel.add(new JLabel("Academic Year:"), gbc);
        gbc.gridx = 3;
        academicYearField = new JTextField("2024-25", 10);
        panel.add(academicYearField, gbc);
        
        // Department Filter
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("Department:"), gbc);
        gbc.gridx = 1;
        departmentCombo = new JComboBox<String>();
        departmentCombo.addItem("All Departments");
        panel.add(departmentCombo, gbc);
        
        // Progress Bar
        gbc.gridx = 2; gbc.gridy = 1;
        gbc.gridwidth = 2;
        progressBar = new JProgressBar(0, 100);
        progressBar.setStringPainted(true);
        progressBar.setString("Ready");
        panel.add(progressBar, gbc);
        
        // Buttons
        gbc.gridx = 0; gbc.gridy = 2;
        gbc.gridwidth = 2;
        autoScheduleButton = new JButton("Auto Schedule Classes");
        autoScheduleButton.setFont(new Font("Arial", Font.BOLD, 14));
        autoScheduleButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                autoScheduleClasses();
            }
        });
        panel.add(autoScheduleButton, gbc);
        
        gbc.gridx = 2; gbc.gridy = 2;
        clearSemesterButton = new JButton("Clear Semester Schedule");
        clearSemesterButton.setFont(new Font("Arial", Font.BOLD, 14));
        clearSemesterButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                clearSemesterSchedule();
            }
        });
        panel.add(clearSemesterButton, gbc);
        
        return panel;
    }
    
    private JPanel createLogPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Scheduling Log"));
        
        logArea = new JTextArea(15, 50);
        logArea.setEditable(false);
        logArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        logArea.setText("Bulk Scheduling Tools Ready...\n\n");
        
        JScrollPane scrollPane = new JScrollPane(logArea);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        JButton clearLogButton = new JButton("Clear Log");
        clearLogButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                logArea.setText("");
            }
        });
        
        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.add(clearLogButton);
        panel.add(buttonPanel, BorderLayout.SOUTH);
        
        return panel;
    }
    
    private void loadDepartments() {
        departmentCombo.removeAllItems();
        departmentCombo.addItem("All Departments");
        
        try {
            List<Course> courses = courseDAO.getAllCourses();
            List<String> departments = new ArrayList<String>();
            
            for (Course course : courses) {
                if (!departments.contains(course.getDepartment())) {
                    departments.add(course.getDepartment());
                }
            }
            
            for (String dept : departments) {
                departmentCombo.addItem(dept);
            }
        } catch (Exception e) {
            logArea.append("Error loading departments: " + e.getMessage() + "\n");
        }
    }
    
    private void autoScheduleClasses() {
        if (!validateInputs()) return;
        
        SwingWorker<Void, String> worker = new SwingWorker<Void, String>() {
            @Override
            protected Void doInBackground() throws Exception {
                try {
                    autoScheduleButton.setEnabled(false);
                    progressBar.setValue(0);
                    progressBar.setString("Starting auto-scheduling...");
                    
                    int semester = Integer.parseInt(semesterField.getText().trim());
                    String academicYear = academicYearField.getText().trim();
                    String selectedDept = (String) departmentCombo.getSelectedItem();
                    
                    publish("=== AUTO SCHEDULING STARTED ===");
                    publish("Semester: " + semester + ", Academic Year: " + academicYear);
                    publish("Department Filter: " + selectedDept);
                    publish("");
                    
                    // Get all courses for the semester
                    List<Course> courses = courseDAO.getAllCourses();
                    List<Course> targetCourses = new ArrayList<Course>();
                    
                    for (Course course : courses) {
                        if (course.getSemester() == semester) {
                            if (selectedDept.equals("All Departments") || course.getDepartment().equals(selectedDept)) {
                                targetCourses.add(course);
                            }
                        }
                    }
                    
                    if (targetCourses.isEmpty()) {
                        publish("No courses found for the specified criteria.");
                        return null;
                    }
                    
                    publish("Found " + targetCourses.size() + " courses to schedule.");
                    
                    // Get resources
                    List<Teacher> teachers = teacherDAO.getAllTeachers();
                    List<Classroom> classrooms = classroomDAO.getAllClassrooms();
                    List<TimeSlot> timeSlots = timeSlotDAO.getAllTimeSlots();
                    
                    Random random = new Random();
                    int scheduled = 0;
                    int conflicts = 0;
                    
                    for (int i = 0; i < targetCourses.size(); i++) {
                        Course course = targetCourses.get(i);
                        
                        // Update progress
                        int progress = (i * 100) / targetCourses.size();
                        progressBar.setValue(progress);
                        progressBar.setString("Scheduling " + course.getCourseCode() + "...");
                        
                        publish("Processing: " + course.getCourseCode() + " - " + course.getCourseName());
                        
                        // Find suitable teacher
                        Teacher assignedTeacher = null;
                        for (Teacher teacher : teachers) {
                            if (teacher.getDepartment().equals(course.getDepartment())) {
                                assignedTeacher = teacher;
                                break;
                            }
                        }
                        
                        if (assignedTeacher == null && !teachers.isEmpty()) {
                            assignedTeacher = teachers.get(random.nextInt(teachers.size()));
                        }
                        
                        if (assignedTeacher == null) {
                            publish("  ERROR: No teachers available");
                            continue;
                        }
                        
                        // Try to find available slot
                        boolean successfullyScheduled = false;
                        int attempts = 0;
                        
                        while (!successfullyScheduled && attempts < 10) {
                            TimeSlot timeSlot = timeSlots.get(random.nextInt(timeSlots.size()));
                            Classroom classroom = classrooms.get(random.nextInt(classrooms.size()));
                            
                            if (!timetableDAO.checkConflict(assignedTeacher.getTeacherId(), 
                                    classroom.getRoomId(), timeSlot.getSlotId(), academicYear)) {
                                
                                // Schedule the class
                                TimetableEntry entry = new TimetableEntry();
                                entry.setCourseId(course.getCourseId());
                                entry.setTeacherId(assignedTeacher.getTeacherId());
                                entry.setRoomId(classroom.getRoomId());
                                entry.setSlotId(timeSlot.getSlotId());
                                entry.setSemester(semester);
                                entry.setAcademicYear(academicYear);
                                
                                if (timetableDAO.addTimetableEntry(entry)) {
                                    publish("  SUCCESS: Assigned to " + assignedTeacher.getName() + 
                                           " in " + classroom.getRoomName() + 
                                           " at " + timeSlot.getSlotName());
                                    scheduled++;
                                    successfullyScheduled = true;
                                }
                            } else {
                                conflicts++;
                            }
                            attempts++;
                        }
                        
                        if (!successfullyScheduled) {
                            publish("  FAILED: Could not find available slot after 10 attempts");
                        }
                        
                        Thread.sleep(100); // Small delay for demonstration
                    }
                    
                    progressBar.setValue(100);
                    progressBar.setString("Auto-scheduling completed");
                    
                    publish("");
                    publish("=== AUTO SCHEDULING COMPLETED ===");
                    publish("Successfully scheduled: " + scheduled + " classes");
                    publish("Conflicts encountered: " + conflicts);
                    publish("Failed to schedule: " + (targetCourses.size() - scheduled) + " classes");
                    
                } catch (Exception e) {
                    publish("ERROR: " + e.getMessage());
                } finally {
                    autoScheduleButton.setEnabled(true);
                }
                
                return null;
            }
            
            @Override
            protected void process(List<String> chunks) {
                for (String message : chunks) {
                    logArea.append(message + "\n");
                }
                logArea.setCaretPosition(logArea.getDocument().getLength());
            }
        };
        
        worker.execute();
    }
    
    private void clearSemesterSchedule() {
        if (!validateInputs()) return;
        
        int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to clear all scheduled classes for this semester?\nThis action cannot be undone!",
            "Confirm Clear Schedule",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);
        
        if (confirm == JOptionPane.YES_OPTION) {
            // Note: This would require adding a method to TimetableDAO to delete by semester
            logArea.append("Clear semester schedule functionality would be implemented here.\n");
            logArea.append("This would remove all timetable entries for the specified semester.\n\n");
        }
    }
    
    private boolean validateInputs() {
        try {
            Integer.parseInt(semesterField.getText().trim());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Please enter a valid semester number!", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        
        if (academicYearField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter academic year!", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        
        return true;
    }
    
    public void refreshData() {
        loadDepartments();
        logArea.append("Data refreshed.\n");
    }
}