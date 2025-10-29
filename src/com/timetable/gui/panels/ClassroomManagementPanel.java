package com.timetable.gui.panels;

import com.timetable.dao.ClassroomDAO;
import com.timetable.model.Classroom;
import javax.swing.*;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

public class ClassroomManagementPanel extends JPanel {
    private JTable classroomTable;
    private DefaultTableModel tableModel;
    private ClassroomDAO classroomDAO;
    private JTextField roomNameField, capacityField, buildingField, equipmentField;
    private JButton addButton, updateButton, deleteButton, clearButton;
    private Classroom selectedClassroom;
    
    public ClassroomManagementPanel() {
        classroomDAO = new ClassroomDAO();
        initComponents();
        loadClassrooms();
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
        panel.setBorder(BorderFactory.createTitledBorder("Classroom Information"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        
        // Room Name
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("Room Name:"), gbc);
        gbc.gridx = 1;
        roomNameField = new JTextField(15);
        panel.add(roomNameField, gbc);
        
        // Capacity
        gbc.gridx = 2; gbc.gridy = 0;
        panel.add(new JLabel("Capacity:"), gbc);
        gbc.gridx = 3;
        capacityField = new JTextField(15);
        panel.add(capacityField, gbc);
        
        // Building
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("Building:"), gbc);
        gbc.gridx = 1;
        buildingField = new JTextField(15);
        panel.add(buildingField, gbc);
        
        // Equipment
        gbc.gridx = 2; gbc.gridy = 1;
        panel.add(new JLabel("Equipment:"), gbc);
        gbc.gridx = 3;
        equipmentField = new JTextField(20);
        panel.add(equipmentField, gbc);
        
        return panel;
    }
    
    private JPanel createTablePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Classrooms List"));
        
        String[] columnNames = {"ID", "Room Name", "Capacity", "Building", "Equipment"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        classroomTable = new JTable(tableModel);
        classroomTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        classroomTable.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            public void valueChanged(ListSelectionEvent e) {
                if (!e.getValueIsAdjusting()) {
                    int selectedRow = classroomTable.getSelectedRow();
                    if (selectedRow >= 0) {
                        loadSelectedClassroom(selectedRow);
                    }
                }
            }
        });
        
        JScrollPane scrollPane = new JScrollPane(classroomTable);
        scrollPane.setPreferredSize(new Dimension(800, 300));
        
        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }
    
    private JPanel createButtonPanel() {
        JPanel panel = new JPanel(new FlowLayout());
        
        addButton = new JButton("Add Classroom");
        updateButton = new JButton("Update Classroom");
        deleteButton = new JButton("Delete Classroom");
        clearButton = new JButton("Clear Fields");
        
        addButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                addClassroom();
            }
        });
        
        updateButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                updateClassroom();
            }
        });
        
        deleteButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                deleteClassroom();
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
    
    private void loadClassrooms() {
        tableModel.setRowCount(0);
        List<Classroom> classrooms = classroomDAO.getAllClassrooms();
        for (Classroom classroom : classrooms) {
            Object[] rowData = {
                classroom.getRoomId(),
                classroom.getRoomName(),
                classroom.getCapacity(),
                classroom.getBuilding(),
                classroom.getEquipment()
            };
            tableModel.addRow(rowData);
        }
    }
    
    private void loadSelectedClassroom(int row) {
        selectedClassroom = new Classroom();
        selectedClassroom.setRoomId((Integer) tableModel.getValueAt(row, 0));
        selectedClassroom.setRoomName((String) tableModel.getValueAt(row, 1));
        selectedClassroom.setCapacity((Integer) tableModel.getValueAt(row, 2));
        selectedClassroom.setBuilding((String) tableModel.getValueAt(row, 3));
        selectedClassroom.setEquipment((String) tableModel.getValueAt(row, 4));
        
        roomNameField.setText(selectedClassroom.getRoomName());
        capacityField.setText(String.valueOf(selectedClassroom.getCapacity()));
        buildingField.setText(selectedClassroom.getBuilding());
        equipmentField.setText(selectedClassroom.getEquipment() != null ? selectedClassroom.getEquipment() : "");
    }
    
    private void addClassroom() {
        if (validateFields()) {
            Classroom classroom = new Classroom();
            classroom.setRoomName(roomNameField.getText().trim());
            classroom.setCapacity(Integer.parseInt(capacityField.getText().trim()));
            classroom.setBuilding(buildingField.getText().trim());
            classroom.setEquipment(equipmentField.getText().trim());
            
            if (classroomDAO.addClassroom(classroom)) {
                JOptionPane.showMessageDialog(this, "Classroom added successfully!");
                loadClassrooms();
                clearFields();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to add classroom!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void updateClassroom() {
        if (selectedClassroom != null && validateFields()) {
            selectedClassroom.setRoomName(roomNameField.getText().trim());
            selectedClassroom.setCapacity(Integer.parseInt(capacityField.getText().trim()));
            selectedClassroom.setBuilding(buildingField.getText().trim());
            selectedClassroom.setEquipment(equipmentField.getText().trim());
            
            if (classroomDAO.updateClassroom(selectedClassroom)) {
                JOptionPane.showMessageDialog(this, "Classroom updated successfully!");
                loadClassrooms();
                clearFields();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to update classroom!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } else {
            JOptionPane.showMessageDialog(this, "Please select a classroom to update!", "Warning", JOptionPane.WARNING_MESSAGE);
        }
    }
    
    private void deleteClassroom() {
        if (selectedClassroom != null) {
            int confirm = JOptionPane.showConfirmDialog(this, 
                "Are you sure you want to delete this classroom?", 
                "Confirm Delete", 
                JOptionPane.YES_NO_OPTION);
            
            if (confirm == JOptionPane.YES_OPTION) {
                if (classroomDAO.deleteClassroom(selectedClassroom.getRoomId())) {
                    JOptionPane.showMessageDialog(this, "Classroom deleted successfully!");
                    loadClassrooms();
                    clearFields();
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to delete classroom!", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        } else {
            JOptionPane.showMessageDialog(this, "Please select a classroom to delete!", "Warning", JOptionPane.WARNING_MESSAGE);
        }
    }
    
    private void clearFields() {
        roomNameField.setText("");
        capacityField.setText("");
        buildingField.setText("");
        equipmentField.setText("");
        selectedClassroom = null;
        classroomTable.clearSelection();
    }
    
    private boolean validateFields() {
        if (roomNameField.getText().trim().isEmpty() ||
            capacityField.getText().trim().isEmpty() ||
            buildingField.getText().trim().isEmpty()) {
            
            JOptionPane.showMessageDialog(this, "Please fill required fields!", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        
        try {
            int capacity = Integer.parseInt(capacityField.getText().trim());
            if (capacity <= 0) {
                JOptionPane.showMessageDialog(this, "Capacity must be a positive number!", "Validation Error", JOptionPane.ERROR_MESSAGE);
                return false;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Capacity must be a valid number!", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        
        return true;
    }
}