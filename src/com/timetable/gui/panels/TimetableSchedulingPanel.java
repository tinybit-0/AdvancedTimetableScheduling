package com.timetable.gui.panels;

import com.timetable.dao.*;
import com.timetable.model.*;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

public class TimetableSchedulingPanel extends JPanel {
    private CourseDAO courseDAO;
    private TeacherDAO teacherDAO;
    private ClassroomDAO classroomDAO;
    private TimeSlotDAO timeSlotDAO;
    private TimetableDAO timetableDAO;
    
    private JComboBox<Course> courseCombo;
    private JComboBox<Teacher> teacherCombo;
    private JComboBox<Classroom> classroomCombo;
    private JComboBox<TimeSlot> timeSlotCombo;
    private JTextField semesterField;
    private JTextField academicYearField;
    private JButton scheduleButton;
    private JButton checkConflictButton;
    private JButton refreshButton;
    private JButton createTimeSlotsButton;
    private JTextArea statusArea;
    
    public TimetableSchedulingPanel() {
        initDAOs();
        initComponents();
        loadComboBoxes();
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
        
        JPanel formPanel = createFormPanel();
        JPanel statusPanel = createStatusPanel();
        
        add(formPanel, BorderLayout.CENTER);
        add(statusPanel, BorderLayout.SOUTH);
    }
    
    private JPanel createFormPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Schedule New Class"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        
        // Course Selection
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("Course:"), gbc);
        gbc.gridx = 1;
        courseCombo = new JComboBox<Course>();
        courseCombo.setPreferredSize(new Dimension(300, 25));
        panel.add(courseCombo, gbc);
        
        // Teacher Selection
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("Teacher:"), gbc);
        gbc.gridx = 1;
        teacherCombo = new JComboBox<Teacher>();
        teacherCombo.setPreferredSize(new Dimension(300, 25));
        panel.add(teacherCombo, gbc);
        
        // Classroom Selection
        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(new JLabel("Classroom:"), gbc);
        gbc.gridx = 1;
        classroomCombo = new JComboBox<Classroom>();
        classroomCombo.setPreferredSize(new Dimension(300, 25));
        panel.add(classroomCombo, gbc);
        
        // Time Slot Selection
        gbc.gridx = 0; gbc.gridy = 3;
        panel.add(new JLabel("Time Slot:"), gbc);
        gbc.gridx = 1;
        timeSlotCombo = new JComboBox<TimeSlot>();
        timeSlotCombo.setPreferredSize(new Dimension(300, 25));
        panel.add(timeSlotCombo, gbc);
        
        // Semester
        gbc.gridx = 0; gbc.gridy = 4;
        panel.add(new JLabel("Semester:"), gbc);
        gbc.gridx = 1;
        semesterField = new JTextField("1", 10);
        panel.add(semesterField, gbc);
        
        // Academic Year
        gbc.gridx = 0; gbc.gridy = 5;
        panel.add(new JLabel("Academic Year:"), gbc);
        gbc.gridx = 1;
        academicYearField = new JTextField("2024-25", 10);
        panel.add(academicYearField, gbc);
        
        // Buttons
        gbc.gridx = 0; gbc.gridy = 6;
        gbc.gridwidth = 2;
        JPanel buttonPanel = new JPanel(new FlowLayout());
        
        refreshButton = new JButton("Refresh Data");
        checkConflictButton = new JButton("Check Conflicts");
        scheduleButton = new JButton("Schedule Class");
        createTimeSlotsButton = new JButton("Create Time Slots");
        
        refreshButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                refreshData();
            }
        });
        
        checkConflictButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                checkConflicts();
            }
        });
        
        scheduleButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                scheduleClass();
            }
        });
        
        createTimeSlotsButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                createDefaultTimeSlots();
            }
        });
        
        buttonPanel.add(refreshButton);
        buttonPanel.add(createTimeSlotsButton);
        buttonPanel.add(checkConflictButton);
        buttonPanel.add(scheduleButton);
        panel.add(buttonPanel, gbc);
        
        return panel;
    }
    
    private JPanel createStatusPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Status & Messages"));
        
        statusArea = new JTextArea(5, 50);
        statusArea.setEditable(false);
        statusArea.setBackground(getBackground());
        statusArea.setText("Ready to schedule classes...\n");
        
        JScrollPane scrollPane = new JScrollPane(statusArea);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private void loadComboBoxes() {
        // Load courses
        courseCombo.removeAllItems();
        try {
            List<Course> courses = courseDAO.getAllCourses();
            if (courses.isEmpty()) {
                statusArea.append("No courses found. Please add courses first.\n");
            } else {
                for (Course course : courses) {
                    courseCombo.addItem(course);
                }
                statusArea.append("Loaded " + courses.size() + " courses.\n");
            }
        } catch (Exception e) {
            statusArea.append("Error loading courses: " + e.getMessage() + "\n");
        }
        
        // Load teachers
        teacherCombo.removeAllItems();
        try {
            List<Teacher> teachers = teacherDAO.getAllTeachers();
            if (teachers.isEmpty()) {
                statusArea.append("No teachers found. Please add teachers first.\n");
            } else {
                for (Teacher teacher : teachers) {
                    teacherCombo.addItem(teacher);
                }
                statusArea.append("Loaded " + teachers.size() + " teachers.\n");
            }
        } catch (Exception e) {
            statusArea.append("Error loading teachers: " + e.getMessage() + "\n");
        }
        
        // Load classrooms
        classroomCombo.removeAllItems();
        try {
            List<Classroom> classrooms = classroomDAO.getAllClassrooms();
            if (classrooms.isEmpty()) {
                statusArea.append("No classrooms found. Please add classrooms first.\n");
            } else {
                for (Classroom classroom : classrooms) {
                    classroomCombo.addItem(classroom);
                }
                statusArea.append("Loaded " + classrooms.size() + " classrooms.\n");
            }
        } catch (Exception e) {
            statusArea.append("Error loading classrooms: " + e.getMessage() + "\n");
        }
        
        // Load time slots
        timeSlotCombo.removeAllItems();
        try {
            List<TimeSlot> timeSlots = timeSlotDAO.getActiveTimeSlots();
            if (timeSlots.isEmpty()) {
                statusArea.append("No time slots found. Click 'Create Time Slots' to generate default slots.\n");
                createTimeSlotsButton.setBackground(Color.ORANGE);
                createTimeSlotsButton.setText("Create Time Slots (Required!)");
            } else {
                for (TimeSlot timeSlot : timeSlots) {
                    timeSlotCombo.addItem(timeSlot);
                }
                statusArea.append("Loaded " + timeSlots.size() + " time slots.\n");
                createTimeSlotsButton.setBackground(null);
                createTimeSlotsButton.setText("Create More Time Slots");
            }
        } catch (Exception e) {
            statusArea.append("Error loading time slots: " + e.getMessage() + "\n");
        }
        
        statusArea.append("\n");
        statusArea.setCaretPosition(statusArea.getDocument().getLength());
    }
    
    private void createDefaultTimeSlots() {
        try {
            timeSlotDAO.createDefaultTimeSlots();
            statusArea.append("Default time slots created successfully!\n");
            statusArea.append("Generated 25 time slots (Monday-Friday, 5 slots per day)\n\n");
            loadComboBoxes();
            JOptionPane.showMessageDialog(this, 
                "Default time slots created successfully!\n" +
                "Generated 25 time slots for Monday through Friday.",
                "Time Slots Created", 
                JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            statusArea.append("Error creating time slots: " + e.getMessage() + "\n");
            JOptionPane.showMessageDialog(this, 
                "Error creating time slots: " + e.getMessage(),
                "Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void checkConflicts() {
        if (!validateSelections()) {
            return;
        }
        
        Teacher selectedTeacher = (Teacher) teacherCombo.getSelectedItem();
        Classroom selectedClassroom = (Classroom) classroomCombo.getSelectedItem();
        TimeSlot selectedTimeSlot = (TimeSlot) timeSlotCombo.getSelectedItem();
        String academicYear = academicYearField.getText().trim();
        
        boolean hasConflict = timetableDAO.checkConflict(
            selectedTeacher.getTeacherId(),
            selectedClassroom.getRoomId(),
            selectedTimeSlot.getSlotId(),
            academicYear
        );
        
        if (hasConflict) {
            statusArea.append("CONFLICT DETECTED!\n");
            statusArea.append("Either the teacher or classroom is already scheduled for " + selectedTimeSlot.getSlotName() + "\n");
            statusArea.append("Please choose a different time slot, teacher, or classroom.\n\n");
        } else {
            statusArea.append("NO CONFLICTS FOUND!\n");
            statusArea.append("This schedule is available. You can proceed with scheduling.\n\n");
        }
        
        statusArea.setCaretPosition(statusArea.getDocument().getLength());
    }
    
    private void scheduleClass() {
        if (!validateSelections()) {
            return;
        }
        
        Course selectedCourse = (Course) courseCombo.getSelectedItem();
        Teacher selectedTeacher = (Teacher) teacherCombo.getSelectedItem();
        Classroom selectedClassroom = (Classroom) classroomCombo.getSelectedItem();
        TimeSlot selectedTimeSlot = (TimeSlot) timeSlotCombo.getSelectedItem();
        
        // Check for conflicts first
        if (timetableDAO.checkConflict(selectedTeacher.getTeacherId(), 
                selectedClassroom.getRoomId(), 
                selectedTimeSlot.getSlotId(), 
                academicYearField.getText().trim())) {
            
            JOptionPane.showMessageDialog(this, 
                "Conflict detected! Either the teacher or classroom is already scheduled for this time slot.",
                "Scheduling Conflict", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // Create timetable entry
        TimetableEntry entry = new TimetableEntry();
        entry.setCourseId(selectedCourse.getCourseId());
        entry.setTeacherId(selectedTeacher.getTeacherId());
        entry.setRoomId(selectedClassroom.getRoomId());
        entry.setSlotId(selectedTimeSlot.getSlotId());
        entry.setSemester(Integer.parseInt(semesterField.getText().trim()));
        entry.setAcademicYear(academicYearField.getText().trim());
        
        if (timetableDAO.addTimetableEntry(entry)) {
            JOptionPane.showMessageDialog(this, "Class scheduled successfully!");
            statusArea.append("SUCCESS: Scheduled " + selectedCourse.getCourseCode() + "\n");
            statusArea.append("Teacher: " + selectedTeacher.getName() + "\n");
            statusArea.append("Room: " + selectedClassroom.getRoomName() + "\n");
            statusArea.append("Time: " + selectedTimeSlot.getSlotName() + "\n\n");
            clearFields();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to schedule class!", "Error", JOptionPane.ERROR_MESSAGE);
            statusArea.append("ERROR: Failed to schedule class!\n\n");
        }
        
        statusArea.setCaretPosition(statusArea.getDocument().getLength());
    }
    
    private boolean validateSelections() {
        if (courseCombo.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "Please select a course!");
            return false;
        }
        if (teacherCombo.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "Please select a teacher!");
            return false;
        }
        if (classroomCombo.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "Please select a classroom!");
            return false;
        }
        if (timeSlotCombo.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "Please select a time slot! Click 'Create Time Slots' if none are available.");
            return false;
        }
        if (semesterField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter semester!");
            return false;
        }
        if (academicYearField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter academic year!");
            return false;
        }
        
        try {
            Integer.parseInt(semesterField.getText().trim());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Semester must be a valid number!");
            return false;
        }
        
        return true;
    }
    
    private void clearFields() {
        courseCombo.setSelectedIndex(-1);
        teacherCombo.setSelectedIndex(-1);
        classroomCombo.setSelectedIndex(-1);
        timeSlotCombo.setSelectedIndex(-1);
        semesterField.setText("");
    }
    
    public void refreshData() {
        loadComboBoxes();
        statusArea.append("Data refreshed from database.\n\n");
        statusArea.setCaretPosition(statusArea.getDocument().getLength());
    }
}