package com.timetable.gui.panels;

import com.timetable.dao.TimeSlotDAO;
import com.timetable.model.TimeSlot;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.*;
import java.util.List;

public class TimeSlotManagementPanel extends JPanel {
    private JTable timeSlotTable;
    private DefaultTableModel tableModel;
    private TimeSlotDAO timeSlotDAO;
    private JTextField slotNameField;
    private JComboBox<String> dayComboBox;
    private JTextField startTimeField;
    private JTextField endTimeField;
    private JCheckBox activeCheckBox;
    private JButton addButton, updateButton, deleteButton, clearButton, generateButton;
    private TimeSlot selectedTimeSlot;
    
    public TimeSlotManagementPanel() {
        timeSlotDAO = new TimeSlotDAO();
        initComponents();
        loadTimeSlots();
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
        panel.setBorder(BorderFactory.createTitledBorder("Time Slot Information"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.anchor = GridBagConstraints.WEST;
        
        // Slot Name
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("Slot Name:"), gbc);
        gbc.gridx = 1;
        slotNameField = new JTextField(20);
        slotNameField.setToolTipText("Enter a descriptive name for this time slot");
        panel.add(slotNameField, gbc);
        
        // Day of Week
        gbc.gridx = 2; gbc.gridy = 0;
        panel.add(new JLabel("Day:"), gbc);
        gbc.gridx = 3;
        String[] days = {"Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday"};
        dayComboBox = new JComboBox<String>(days);
        panel.add(dayComboBox, gbc);
        
        // Start Time
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("Start Time (HH:MM):"), gbc);
        gbc.gridx = 1;
        startTimeField = new JTextField("08:00", 10);
        startTimeField.setToolTipText("Format: HH:MM (24-hour format)");
        panel.add(startTimeField, gbc);
        
        // End Time
        gbc.gridx = 2; gbc.gridy = 1;
        panel.add(new JLabel("End Time (HH:MM):"), gbc);
        gbc.gridx = 3;
        endTimeField = new JTextField("09:30", 10);
        endTimeField.setToolTipText("Format: HH:MM (24-hour format)");
        panel.add(endTimeField, gbc);
        
        // Active Checkbox
        gbc.gridx = 0; gbc.gridy = 2;
        gbc.gridwidth = 2;
        activeCheckBox = new JCheckBox("Active", true);
        activeCheckBox.setToolTipText("Check to make this time slot available for scheduling");
        panel.add(activeCheckBox, gbc);
        
        // Sample time slots info
        gbc.gridx = 2; gbc.gridy = 2;
        gbc.gridwidth = 2;
        JLabel infoLabel = new JLabel("<html><i>Examples: Mon 08:00-09:30, Tue 14:00-15:30</i></html>");
        infoLabel.setFont(new Font("Arial", Font.ITALIC, 11));
        infoLabel.setForeground(Color.GRAY);
        panel.add(infoLabel, gbc);
        
        return panel;
    }
    
    private JPanel createTablePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Time Slots List"));
        
        String[] columnNames = {"ID", "Slot Name", "Day", "Start Time", "End Time", "Active"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        timeSlotTable = new JTable(tableModel);
        timeSlotTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        timeSlotTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int selectedRow = timeSlotTable.getSelectedRow();
                if (selectedRow >= 0) {
                    loadSelectedTimeSlot(selectedRow);
                }
            }
        });
        
        // Set column widths
        timeSlotTable.getColumnModel().getColumn(0).setPreferredWidth(50);  // ID
        timeSlotTable.getColumnModel().getColumn(1).setPreferredWidth(150); // Slot Name
        timeSlotTable.getColumnModel().getColumn(2).setPreferredWidth(100); // Day
        timeSlotTable.getColumnModel().getColumn(3).setPreferredWidth(100); // Start Time
        timeSlotTable.getColumnModel().getColumn(4).setPreferredWidth(100); // End Time
        timeSlotTable.getColumnModel().getColumn(5).setPreferredWidth(70);  // Active
        
        JScrollPane scrollPane = new JScrollPane(timeSlotTable);
        scrollPane.setPreferredSize(new Dimension(700, 250));
        
        panel.add(scrollPane, BorderLayout.CENTER);
        
        // Add status label
        JLabel statusLabel = new JLabel("Click on a row to edit, or use the form above to add new time slots");
        statusLabel.setFont(new Font("Arial", Font.ITALIC, 11));
        statusLabel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        panel.add(statusLabel, BorderLayout.SOUTH);
        
        return panel;
    }
    
    private JPanel createButtonPanel() {
        JPanel panel = new JPanel(new FlowLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        addButton = new JButton("Add Time Slot");
        updateButton = new JButton("Update Selected");
        deleteButton = new JButton("Delete Selected");
        clearButton = new JButton("Clear Form");
        generateButton = new JButton("Generate Standard Slots");
        JButton testButton = new JButton("Test Database");
        
        // Style buttons
        addButton.setBackground(new Color(46, 125, 50));
        addButton.setForeground(Color.WHITE);
        addButton.setFont(new Font("Arial", Font.BOLD, 12));
        
        updateButton.setBackground(new Color(255, 193, 7));
        updateButton.setForeground(Color.BLACK);
        
        deleteButton.setBackground(new Color(244, 67, 54));
        deleteButton.setForeground(Color.WHITE);
        
        generateButton.setBackground(new Color(33, 150, 243));
        generateButton.setForeground(Color.WHITE);
        
        testButton.addActionListener(e -> testDatabaseConnection());
        
        // Add action listeners with debugging
        addButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                System.out.println("Add button clicked!"); // Debug line
                addTimeSlot();
            }
        });
        
        updateButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                updateTimeSlot();
            }
        });
        
        deleteButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                deleteTimeSlot();
            }
        });
        
        clearButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                clearFields();
            }
        });
        
        generateButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                generateStandardTimeSlots();
            }
        });
        
        panel.add(addButton);
        panel.add(updateButton);
        panel.add(deleteButton);
        panel.add(clearButton);
        panel.add(generateButton);
        panel.add(testButton);
        
        return panel;
    }
    
    private void loadTimeSlots() {
        tableModel.setRowCount(0);
        try {
            List<TimeSlot> timeSlots = timeSlotDAO.getAllTimeSlots();
            System.out.println("Loading " + timeSlots.size() + " time slots"); // Debug line
            
            for (TimeSlot timeSlot : timeSlots) {
                Object[] rowData = {
                    timeSlot.getSlotId(),
                    timeSlot.getSlotName(),
                    timeSlot.getDayOfWeek(),
                    timeSlot.getStartTime(),
                    timeSlot.getEndTime(),
                    timeSlot.isActive() ? "Yes" : "No"
                };
                tableModel.addRow(rowData);
            }
        } catch (Exception e) {
            System.err.println("Error loading time slots: " + e.getMessage());
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, 
                "Error loading time slots: " + e.getMessage(),
                "Database Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void loadSelectedTimeSlot(int row) {
        try {
            selectedTimeSlot = new TimeSlot();
            selectedTimeSlot.setSlotId((Integer) tableModel.getValueAt(row, 0));
            selectedTimeSlot.setSlotName((String) tableModel.getValueAt(row, 1));
            selectedTimeSlot.setDayOfWeek((String) tableModel.getValueAt(row, 2));
            selectedTimeSlot.setStartTime((String) tableModel.getValueAt(row, 3));
            selectedTimeSlot.setEndTime((String) tableModel.getValueAt(row, 4));
            selectedTimeSlot.setActive(((String) tableModel.getValueAt(row, 5)).equals("Yes"));
            
            // Populate form fields
            slotNameField.setText(selectedTimeSlot.getSlotName());
            dayComboBox.setSelectedItem(selectedTimeSlot.getDayOfWeek());
            startTimeField.setText(selectedTimeSlot.getStartTime());
            endTimeField.setText(selectedTimeSlot.getEndTime());
            activeCheckBox.setSelected(selectedTimeSlot.isActive());
            
            System.out.println("Selected time slot: " + selectedTimeSlot.getSlotName()); // Debug line
        } catch (Exception e) {
            System.err.println("Error loading selected time slot: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private void addTimeSlot() {
        System.out.println("addTimeSlot() method called"); // Debug line
        
        try {
            if (!validateFields()) {
                System.out.println("Validation failed"); // Debug line
                return;
            }
            
            TimeSlot timeSlot = new TimeSlot();
            timeSlot.setSlotName(slotNameField.getText().trim());
            timeSlot.setDayOfWeek((String) dayComboBox.getSelectedItem());
            timeSlot.setStartTime(startTimeField.getText().trim());
            timeSlot.setEndTime(endTimeField.getText().trim());
            timeSlot.setActive(activeCheckBox.isSelected());
            
            System.out.println("Attempting to add time slot: " + timeSlot.getSlotName()); // Debug line
            
            boolean success = timeSlotDAO.addTimeSlot(timeSlot);
            System.out.println("Add result: " + success); // Debug line
            
            if (success) {
                JOptionPane.showMessageDialog(this, 
                    "Time slot added successfully!",
                    "Success", 
                    JOptionPane.INFORMATION_MESSAGE);
                loadTimeSlots();
                clearFields();
            } else {
                JOptionPane.showMessageDialog(this, 
                    "Failed to add time slot!\nPossible duplicate or database error.",
                    "Error", 
                    JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception e) {
            System.err.println("Exception in addTimeSlot: " + e.getMessage());
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, 
                "Error adding time slot: " + e.getMessage(),
                "Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void updateTimeSlot() {
        if (selectedTimeSlot != null && validateFields()) {
            try {
                selectedTimeSlot.setSlotName(slotNameField.getText().trim());
                selectedTimeSlot.setDayOfWeek((String) dayComboBox.getSelectedItem());
                selectedTimeSlot.setStartTime(startTimeField.getText().trim());
                selectedTimeSlot.setEndTime(endTimeField.getText().trim());
                selectedTimeSlot.setActive(activeCheckBox.isSelected());
                
                if (timeSlotDAO.updateTimeSlot(selectedTimeSlot)) {
                    JOptionPane.showMessageDialog(this, "Time slot updated successfully!");
                    loadTimeSlots();
                    clearFields();
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to update time slot!", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error updating time slot: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        } else {
            JOptionPane.showMessageDialog(this, "Please select a time slot from the table to update!", "Warning", JOptionPane.WARNING_MESSAGE);
        }
    }
    
    private void deleteTimeSlot() {
        int selectedRow = timeSlotTable.getSelectedRow();
        if (selectedRow >= 0) {
            int slotId = (Integer) tableModel.getValueAt(selectedRow, 0);
            String slotName = (String) tableModel.getValueAt(selectedRow, 1);
            
            int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete time slot:\n'" + slotName + "'?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
            
            if (confirm == JOptionPane.YES_OPTION) {
                try {
                    if (timeSlotDAO.deleteTimeSlot(slotId)) {
                        JOptionPane.showMessageDialog(this, "Time slot deleted successfully!");
                        loadTimeSlots();
                        clearFields();
                    } else {
                        JOptionPane.showMessageDialog(this, "Failed to delete time slot!", "Error", JOptionPane.ERROR_MESSAGE);
                    }
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(this, "Error deleting time slot: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        } else {
            JOptionPane.showMessageDialog(this, "Please select a time slot from the table to delete!", "Warning", JOptionPane.WARNING_MESSAGE);
        }
    }
    
    private void generateStandardTimeSlots() {
        int confirm = JOptionPane.showConfirmDialog(this,
            "This will generate 25 standard time slots (Monday-Friday, 5 slots per day):\n\n" +
            "• 08:00-09:30 (Morning Slot 1)\n" +
            "• 09:45-11:15 (Morning Slot 2)\n" +
            "• 11:30-13:00 (Morning Slot 3)\n" +
            "• 14:00-15:30 (Afternoon Slot 1)\n" +
            "• 15:45-17:15 (Afternoon Slot 2)\n\n" +
            "Existing time slots will not be affected.\nContinue?",
            "Generate Standard Time Slots",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE);
        
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                timeSlotDAO.createDefaultTimeSlots();
                JOptionPane.showMessageDialog(this, 
                    "Standard time slots generated successfully!",
                    "Generation Complete", 
                    JOptionPane.INFORMATION_MESSAGE);
                loadTimeSlots();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, 
                    "Error generating time slots: " + e.getMessage(),
                    "Error", 
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private boolean validateFields() {
        // Check slot name
        if (slotNameField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "Please enter a slot name!",
                "Validation Error", 
                JOptionPane.ERROR_MESSAGE);
            slotNameField.requestFocus();
            return false;
        }
        
        // Check time format
        String startTime = startTimeField.getText().trim();
        String endTime = endTimeField.getText().trim();
        
        if (!isValidTimeFormat(startTime)) {
            JOptionPane.showMessageDialog(this, 
                "Start time must be in HH:MM format (e.g., 08:00)!",
                "Validation Error", 
                JOptionPane.ERROR_MESSAGE);
            startTimeField.requestFocus();
            return false;
        }
        
        if (!isValidTimeFormat(endTime)) {
            JOptionPane.showMessageDialog(this, 
                "End time must be in HH:MM format (e.g., 09:30)!",
                "Validation Error", 
                JOptionPane.ERROR_MESSAGE);
            endTimeField.requestFocus();
            return false;
        }
        
        // Check time logic
        if (startTime.compareTo(endTime) >= 0) {
            JOptionPane.showMessageDialog(this, 
                "End time must be after start time!",
                "Validation Error", 
                JOptionPane.ERROR_MESSAGE);
            endTimeField.requestFocus();
            return false;
        }
        
        return true;
    }
    
    private boolean isValidTimeFormat(String time) {
        if (!time.matches("\\d{2}:\\d{2}")) {
            return false;
        }
        
        try {
            String[] parts = time.split(":");
            int hours = Integer.parseInt(parts[0]);
            int minutes = Integer.parseInt(parts[1]);
            
            return hours >= 0 && hours <= 23 && minutes >= 0 && minutes <= 59;
        } catch (NumberFormatException e) {
            return false;
        }
    }
    
    private void clearFields() {
        slotNameField.setText("");
        dayComboBox.setSelectedIndex(0);
        startTimeField.setText("08:00");
        endTimeField.setText("09:30");
        activeCheckBox.setSelected(true);
        selectedTimeSlot = null;
        timeSlotTable.clearSelection();
        
        // Generate a suggested slot name
        String day = (String) dayComboBox.getSelectedItem();
        String suggestedName = day.substring(0, 3) + " " + startTimeField.getText() + "-" + endTimeField.getText();
        slotNameField.setText(suggestedName);
    }
    private void testDatabaseConnection() {
    try {
        Connection conn = com.timetable.util.DatabaseConnection.getConnection();
        if (conn != null && !conn.isClosed()) {
            System.out.println("✅ Database connection successful!");
            
            // Test if table exists
            DatabaseMetaData metaData = conn.getMetaData();
            ResultSet tables = metaData.getTables(null, null, "time_slots", null);
            if (tables.next()) {
                System.out.println("✅ time_slots table exists");
            } else {
                System.out.println("❌ time_slots table does not exist");
            }
            
            // Check existing time slots
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM time_slots");
            if (rs.next()) {
                int count = rs.getInt(1);
                System.out.println("📊 Existing time slots in database: " + count);
            }
            
        } else {
            System.out.println("❌ Database connection failed!");
        }
    } catch (Exception e) {
        System.err.println("❌ Database test error: " + e.getMessage());
        e.printStackTrace();
    }
}
}