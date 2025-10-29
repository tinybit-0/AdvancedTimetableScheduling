package com.timetable.gui.panels;

import com.timetable.dao.*;
import com.timetable.model.*;
import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;
import java.util.HashMap;
import java.util.Map;

public class TimetableGridPanel extends JPanel {
    private TimetableDAO timetableDAO;
    private TimeSlotDAO timeSlotDAO;
    private JPanel gridPanel;
    private JTextField semesterField;
    private JTextField academicYearField;
    private JButton refreshButton;
    
    private String[] days = {"Monday", "Tuesday", "Wednesday", "Thursday", "Friday"};
    private String[] timeSlots = {"8:00-9:30", "9:45-11:15", "11:30-13:00", "14:00-15:30", "15:45-17:15"};
    
    public TimetableGridPanel() {
        timetableDAO = new TimetableDAO();
        timeSlotDAO = new TimeSlotDAO();
        initComponents();
        loadTimetableGrid();
    }
    
    private void initComponents() {
        setLayout(new BorderLayout());
        
        // Control panel
        JPanel controlPanel = createControlPanel();
        
        // Grid panel
        gridPanel = new JPanel(new GridLayout(6, 6, 2, 2));
        gridPanel.setBackground(Color.LIGHT_GRAY);
        
        JScrollPane scrollPane = new JScrollPane(gridPanel);
        scrollPane.setPreferredSize(new Dimension(1000, 500));
        
        add(controlPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
    }
    
    private JPanel createControlPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panel.setBorder(BorderFactory.createTitledBorder("Timetable Grid View"));
        
        panel.add(new JLabel("Semester:"));
        semesterField = new JTextField("1", 5);
        panel.add(semesterField);
        
        panel.add(new JLabel("Academic Year:"));
        academicYearField = new JTextField("2024-25", 8);
        panel.add(academicYearField);
        
        refreshButton = new JButton("Load Grid");
        refreshButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                loadTimetableGrid();
            }
        });
        panel.add(refreshButton);
        
        JLabel infoLabel = new JLabel("Click on any cell to see details");
        infoLabel.setFont(new Font("Arial", Font.ITALIC, 12));
        panel.add(infoLabel);
        
        return panel;
    }
    
    private void loadTimetableGrid() {
        gridPanel.removeAll();
        
        try {
            // Get timetable entries
            int semester = Integer.parseInt(semesterField.getText().trim());
            String academicYear = academicYearField.getText().trim();
            List<TimetableEntry> entries = timetableDAO.getTimetableBySemester(semester, academicYear);
            
            // Create a map for quick lookup
            Map<String, TimetableEntry> scheduleMap = new HashMap<String, TimetableEntry>();
            for (TimetableEntry entry : entries) {
                scheduleMap.put(entry.getSlotName(), entry);
            }
            
            // Create header row
            gridPanel.add(createHeaderCell("Time \\ Day"));
            for (String day : days) {
                gridPanel.add(createHeaderCell(day));
            }
            
            // Create grid cells
            for (String timeSlot : timeSlots) {
                // Time header
                gridPanel.add(createTimeHeaderCell(timeSlot));
                
                // Day cells
                for (String day : days) {
                    String slotKey = day.substring(0, 3) + " " + timeSlot;
                    TimetableEntry entry = scheduleMap.get(slotKey);
                    
                    if (entry != null) {
                        gridPanel.add(createScheduledCell(entry));
                    } else {
                        gridPanel.add(createEmptyCell(day, timeSlot));
                    }
                }
            }
            
            gridPanel.revalidate();
            gridPanel.repaint();
            
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Please enter a valid semester number!", "Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error loading timetable grid: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private JPanel createHeaderCell(String text) {
        JPanel cell = new JPanel(new BorderLayout());
        cell.setBackground(new Color(70, 130, 180));
        cell.setBorder(createCellBorder());
        
        JLabel label = new JLabel(text, JLabel.CENTER);
        label.setForeground(Color.WHITE);
        label.setFont(new Font("Arial", Font.BOLD, 12));
        
        cell.add(label, BorderLayout.CENTER);
        cell.setPreferredSize(new Dimension(150, 40));
        
        return cell;
    }
    
    private JPanel createTimeHeaderCell(String time) {
        JPanel cell = new JPanel(new BorderLayout());
        cell.setBackground(new Color(100, 149, 237));
        cell.setBorder(createCellBorder());
        
        JLabel label = new JLabel(time, JLabel.CENTER);
        label.setForeground(Color.WHITE);
        label.setFont(new Font("Arial", Font.BOLD, 10));
        
        cell.add(label, BorderLayout.CENTER);
        cell.setPreferredSize(new Dimension(80, 60));
        
        return cell;
    }
    
    private JPanel createScheduledCell(final TimetableEntry entry) {
        JPanel cell = new JPanel(new BorderLayout());
        cell.setBackground(new Color(144, 238, 144));
        cell.setBorder(createCellBorder());
        cell.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        
        JLabel courseLabel = new JLabel(entry.getCourseCode(), JLabel.CENTER);
        courseLabel.setFont(new Font("Arial", Font.BOLD, 11));
        
        JLabel teacherLabel = new JLabel(entry.getTeacherName(), JLabel.CENTER);
        teacherLabel.setFont(new Font("Arial", Font.PLAIN, 9));
        
        JLabel roomLabel = new JLabel(entry.getRoomName(), JLabel.CENTER);
        roomLabel.setFont(new Font("Arial", Font.PLAIN, 9));
        
        JPanel textPanel = new JPanel(new GridLayout(3, 1));
        textPanel.setOpaque(false);
        textPanel.add(courseLabel);
        textPanel.add(teacherLabel);
        textPanel.add(roomLabel);
        
        cell.add(textPanel, BorderLayout.CENTER);
        cell.setPreferredSize(new Dimension(150, 60));
        
        // Add click listener for details
        cell.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                showClassDetails(entry);
            }
        });
        
        return cell;
    }
    
    private JPanel createEmptyCell(final String day, final String time) {
        JPanel cell = new JPanel(new BorderLayout());
        cell.setBackground(Color.WHITE);
        cell.setBorder(createCellBorder());
        
        JLabel label = new JLabel("Free", JLabel.CENTER);
        label.setForeground(Color.GRAY);
        label.setFont(new Font("Arial", Font.ITALIC, 10));
        
        cell.add(label, BorderLayout.CENTER);
        cell.setPreferredSize(new Dimension(150, 60));
        
        return cell;
    }
    
    private Border createCellBorder() {
        return BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Color.GRAY, 1),
            BorderFactory.createEmptyBorder(2, 2, 2, 2)
        );
    }
    
    private void showClassDetails(TimetableEntry entry) {
        String details = "Class Details:\n\n" +
                        "Course: " + entry.getCourseCode() + " - " + entry.getCourseName() + "\n" +
                        "Teacher: " + entry.getTeacherName() + "\n" +
                        "Classroom: " + entry.getRoomName() + "\n" +
                        "Time Slot: " + entry.getSlotName() + "\n" +
                        "Semester: " + entry.getSemester() + "\n" +
                        "Academic Year: " + entry.getAcademicYear();
        
        JOptionPane.showMessageDialog(this, details, "Class Information", JOptionPane.INFORMATION_MESSAGE);
    }
    
    public void refreshData() {
        loadTimetableGrid();
    }
}