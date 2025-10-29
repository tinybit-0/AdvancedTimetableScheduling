package com.timetable.gui;

import com.timetable.util.ExportUtility;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class ExportDialog extends JDialog {
    private JTextField semesterField;
    private JTextField academicYearField;
    private JRadioButton csvRadio;
    private JRadioButton htmlRadio;
    private ButtonGroup formatGroup;
    private Component parentComponent;
    
    public ExportDialog(Frame parent) {
        super(parent, "Export Timetable", true);
        this.parentComponent = parent;
        initComponents();
        setupDialog();
    }
    
    private void initComponents() {
        setLayout(new BorderLayout());
        
        // Main panel
        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        
        // Title
        gbc.gridx = 0; gbc.gridy = 0;
        gbc.gridwidth = 2;
        JLabel titleLabel = new JLabel("Export Timetable");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        mainPanel.add(titleLabel, gbc);
        
        // Semester
        gbc.gridx = 0; gbc.gridy = 1;
        gbc.gridwidth = 1;
        gbc.anchor = GridBagConstraints.WEST;
        mainPanel.add(new JLabel("Semester:"), gbc);
        gbc.gridx = 1;
        semesterField = new JTextField("1", 15);
        mainPanel.add(semesterField, gbc);
        
        // Academic Year
        gbc.gridx = 0; gbc.gridy = 2;
        mainPanel.add(new JLabel("Academic Year:"), gbc);
        gbc.gridx = 1;
        academicYearField = new JTextField("2024-25", 15);
        mainPanel.add(academicYearField, gbc);
        
        // Export Format
        gbc.gridx = 0; gbc.gridy = 3;
        gbc.gridwidth = 2;
        JLabel formatLabel = new JLabel("Export Format:");
        formatLabel.setFont(new Font("Arial", Font.BOLD, 12));
        mainPanel.add(formatLabel, gbc);
        
        gbc.gridy = 4;
        csvRadio = new JRadioButton("CSV (Comma Separated Values) - For Excel");
        csvRadio.setSelected(true);
        mainPanel.add(csvRadio, gbc);
        
        gbc.gridy = 5;
        htmlRadio = new JRadioButton("HTML (Web Page) - For Printing");
        mainPanel.add(htmlRadio, gbc);
        
        formatGroup = new ButtonGroup();
        formatGroup.add(csvRadio);
        formatGroup.add(htmlRadio);
        
        // Buttons
        gbc.gridy = 6;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        JPanel buttonPanel = new JPanel(new FlowLayout());
        
        JButton exportButton = new JButton("Export");
        JButton cancelButton = new JButton("Cancel");
        
        exportButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                performExport();
            }
        });
        
        cancelButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });
        
        buttonPanel.add(exportButton);
        buttonPanel.add(cancelButton);
        mainPanel.add(buttonPanel, gbc);
        
        add(mainPanel, BorderLayout.CENTER);
    }
    
    private void setupDialog() {
        setSize(400, 300);
        setLocationRelativeTo(getParent());
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setResizable(false);
    }
    
    private void performExport() {
        try {
            int semester = Integer.parseInt(semesterField.getText().trim());
            String academicYear = academicYearField.getText().trim();
            
            if (academicYear.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter academic year!");
                return;
            }
            
            if (csvRadio.isSelected()) {
                ExportUtility.exportTimetableToCSV(parentComponent, semester, academicYear);
            } else {
                ExportUtility.exportTimetableToHTML(parentComponent, semester, academicYear);
            }
            
            dispose();
            
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Please enter a valid semester number!");
        }
    }
    
    public static void showExportDialog(Frame parent) {
        new ExportDialog(parent).setVisible(true);
    }
}