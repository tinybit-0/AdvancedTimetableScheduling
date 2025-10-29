package com.timetable.gui.panels;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.prefs.Preferences;

public class SettingsPanel extends JPanel {
    private Preferences prefs;
    
    // UI Components
    private JTextField defaultAcademicYearField;
    private JSpinner defaultSemesterSpinner;
    private JCheckBox enableSoundCheckBox;
    private JCheckBox autoRefreshCheckBox;
    private JSlider refreshIntervalSlider;
    private JComboBox<String> themeComboBox;
    private JSpinner maxConflictAttemptsSpinner;
    
    public SettingsPanel() {
        prefs = Preferences.userRoot().node(this.getClass().getName());
        initComponents();
        loadSettings();
    }
    
    private void initComponents() {
        setLayout(new BorderLayout());
        
        JTabbedPane settingsTabs = new JTabbedPane();
        
        // General Settings
        settingsTabs.addTab("General", createGeneralPanel());
        
        // Scheduling Settings
        settingsTabs.addTab("Scheduling", createSchedulingPanel());
        
        // Appearance Settings
        settingsTabs.addTab("Appearance", createAppearancePanel());
        
        // Advanced Settings
        settingsTabs.addTab("Advanced", createAdvancedPanel());
        
        // Buttons Panel
        JPanel buttonPanel = createButtonPanel();
        
        add(settingsTabs, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }
    
    private JPanel createGeneralPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.WEST;
        
        // Default Academic Year
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("Default Academic Year:"), gbc);
        gbc.gridx = 1;
        defaultAcademicYearField = new JTextField("2024-25", 15);
        panel.add(defaultAcademicYearField, gbc);
        
        // Default Semester
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("Default Semester:"), gbc);
        gbc.gridx = 1;
        defaultSemesterSpinner = new JSpinner(new SpinnerNumberModel(1, 1, 8, 1));
        panel.add(defaultSemesterSpinner, gbc);
        
        // Enable Sound
        gbc.gridx = 0; gbc.gridy = 2;
        gbc.gridwidth = 2;
        enableSoundCheckBox = new JCheckBox("Enable notification sounds");
        panel.add(enableSoundCheckBox, gbc);
        
        // Auto Refresh
        gbc.gridy = 3;
        autoRefreshCheckBox = new JCheckBox("Auto-refresh data every few minutes");
        panel.add(autoRefreshCheckBox, gbc);
        
        // Refresh Interval
        gbc.gridx = 0; gbc.gridy = 4;
        gbc.gridwidth = 1;
        panel.add(new JLabel("Refresh Interval (minutes):"), gbc);
        gbc.gridx = 1;
        refreshIntervalSlider = new JSlider(1, 30, 5);
        refreshIntervalSlider.setMajorTickSpacing(5);
        refreshIntervalSlider.setMinorTickSpacing(1);
        refreshIntervalSlider.setPaintTicks(true);
        refreshIntervalSlider.setPaintLabels(true);
        panel.add(refreshIntervalSlider, gbc);
        
        return panel;
    }
    
    private JPanel createSchedulingPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.WEST;
        
        // Max Conflict Attempts
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("Max Auto-Schedule Attempts:"), gbc);
        gbc.gridx = 1;
        maxConflictAttemptsSpinner = new JSpinner(new SpinnerNumberModel(10, 1, 100, 1));
        panel.add(maxConflictAttemptsSpinner, gbc);
        
        // Add more scheduling preferences here
        gbc.gridx = 0; gbc.gridy = 1;
        gbc.gridwidth = 2;
        JCheckBox preferMorningSlots = new JCheckBox("Prefer morning time slots for scheduling");
        panel.add(preferMorningSlots, gbc);
        
        gbc.gridy = 2;
        JCheckBox avoidBackToBack = new JCheckBox("Avoid back-to-back classes for same teacher");
        panel.add(avoidBackToBack, gbc);
        
        gbc.gridy = 3;
        JCheckBox balanceRooms = new JCheckBox("Balance room utilization automatically");
        panel.add(balanceRooms, gbc);
        
        return panel;
    }
    
    private JPanel createAppearancePanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.WEST;
        
        // Theme Selection
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("Application Theme:"), gbc);
        gbc.gridx = 1;
        themeComboBox = new JComboBox<String>(new String[]{"Default", "Dark", "Light", "Professional"});
        panel.add(themeComboBox, gbc);
        
        // Font Size
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("Font Size:"), gbc);
        gbc.gridx = 1;
        JSpinner fontSizeSpinner = new JSpinner(new SpinnerNumberModel(12, 8, 24, 1));
        panel.add(fontSizeSpinner, gbc);
        
        // Grid Colors
        gbc.gridx = 0; gbc.gridy = 2;
        gbc.gridwidth = 2;
        JCheckBox useColorCoding = new JCheckBox("Use color coding in timetable grid");
        useColorCoding.setSelected(true);
        panel.add(useColorCoding, gbc);
        
        gbc.gridy = 3;
        JCheckBox showTooltips = new JCheckBox("Show detailed tooltips");
        showTooltips.setSelected(true);
        panel.add(showTooltips, gbc);
        
        return panel;
    }
    
    private JPanel createAdvancedPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.WEST;
        
        // Database Settings
        gbc.gridx = 0; gbc.gridy = 0;
        gbc.gridwidth = 2;
        JLabel dbLabel = new JLabel("Database Settings:");
        dbLabel.setFont(new Font("Arial", Font.BOLD, 14));
        panel.add(dbLabel, gbc);
        
        gbc.gridy = 1;
        gbc.gridwidth = 1;
        panel.add(new JLabel("Connection Timeout (seconds):"), gbc);
        gbc.gridx = 1;
        JSpinner timeoutSpinner = new JSpinner(new SpinnerNumberModel(30, 5, 300, 5));
        panel.add(timeoutSpinner, gbc);
        
        // Backup Settings
        gbc.gridx = 0; gbc.gridy = 2;
        gbc.gridwidth = 2;
        JLabel backupLabel = new JLabel("Backup & Recovery:");
        backupLabel.setFont(new Font("Arial", Font.BOLD, 14));
        panel.add(backupLabel, gbc);
        
        gbc.gridy = 3;
        JCheckBox autoBackup = new JCheckBox("Enable automatic daily backups");
        panel.add(autoBackup, gbc);
        
        // Developer Options
        gbc.gridy = 4;
        JLabel devLabel = new JLabel("Developer Options:");
        devLabel.setFont(new Font("Arial", Font.BOLD, 14));
        panel.add(devLabel, gbc);
        
        gbc.gridy = 5;
        JCheckBox debugMode = new JCheckBox("Enable debug logging");
        panel.add(debugMode, gbc);
        
        gbc.gridy = 6;
        JCheckBox showSQL = new JCheckBox("Show SQL queries in log");
        panel.add(showSQL, gbc);
        
        return panel;
    }
    
    private JPanel createButtonPanel() {
        JPanel panel = new JPanel(new FlowLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 20, 20, 20));
        
        JButton saveButton = new JButton("Save Settings");
        JButton resetButton = new JButton("Reset to Defaults");
        JButton cancelButton = new JButton("Cancel");
        
        saveButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                saveSettings();
            }
        });
        
        resetButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                resetToDefaults();
            }
        });
        
        cancelButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                loadSettings(); // Reload original settings
            }
        });
        
        panel.add(saveButton);
        panel.add(resetButton);
        panel.add(cancelButton);
        
        return panel;
    }
    
    private void loadSettings() {
        defaultAcademicYearField.setText(prefs.get("defaultAcademicYear", "2024-25"));
        defaultSemesterSpinner.setValue(prefs.getInt("defaultSemester", 1));
        enableSoundCheckBox.setSelected(prefs.getBoolean("enableSound", true));
        autoRefreshCheckBox.setSelected(prefs.getBoolean("autoRefresh", false));
        refreshIntervalSlider.setValue(prefs.getInt("refreshInterval", 5));
        themeComboBox.setSelectedItem(prefs.get("theme", "Default"));
        maxConflictAttemptsSpinner.setValue(prefs.getInt("maxConflictAttempts", 10));
    }
    
    private void saveSettings() {
        prefs.put("defaultAcademicYear", defaultAcademicYearField.getText());
        prefs.putInt("defaultSemester", (Integer) defaultSemesterSpinner.getValue());
        prefs.putBoolean("enableSound", enableSoundCheckBox.isSelected());
        prefs.putBoolean("autoRefresh", autoRefreshCheckBox.isSelected());
        prefs.putInt("refreshInterval", refreshIntervalSlider.getValue());
        prefs.put("theme", (String) themeComboBox.getSelectedItem());
        prefs.putInt("maxConflictAttempts", (Integer) maxConflictAttemptsSpinner.getValue());
        
        JOptionPane.showMessageDialog(this, 
            "Settings saved successfully!\nSome changes may require application restart.",
            "Settings Saved", 
            JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void resetToDefaults() {
        int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to reset all settings to defaults?",
            "Reset Settings",
            JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                prefs.clear();
                loadSettings();
                JOptionPane.showMessageDialog(this, "Settings reset to defaults!");
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error resetting settings: " + e.getMessage());
            }
        }
    }
}