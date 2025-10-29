package com.timetable.util;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import javax.swing.JOptionPane;

public class DatabaseConnection {
    private static final String DB_NAME = "timetable.db";
    private static final String DB_PATH = System.getProperty("user.home") + File.separator + "TimetableApp" + File.separator + DB_NAME;
    private static final String URL = "jdbc:sqlite:" + DB_PATH;
    private static Connection connection = null;
    
    static {
        // Create application directory if it doesn't exist
        File appDir = new File(System.getProperty("user.home") + File.separator + "TimetableApp");
        if (!appDir.exists()) {
            appDir.mkdirs();
        }
    }
    
    public static Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                Class.forName("org.sqlite.JDBC");
                connection = DriverManager.getConnection(URL);
                
                // Enable foreign keys
                Statement stmt = connection.createStatement();
                stmt.execute("PRAGMA foreign_keys = ON");
                stmt.close();
                
                // Initialize database if it's newly created
                initializeDatabase();
            }
        } catch (ClassNotFoundException e) {
            JOptionPane.showMessageDialog(null, "SQLite Driver not found: " + e.getMessage());
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Database connection failed: " + e.getMessage());
        }
        return connection;
    }
    
    private static void initializeDatabase() {
        try {
            // Check if tables exist
            Statement stmt = connection.createStatement();
            String checkTable = "SELECT name FROM sqlite_master WHERE type='table' AND name='courses'";
            if (!stmt.executeQuery(checkTable).next()) {
                // Tables don't exist, create them
                createTables();
                insertDefaultData();
            }
            stmt.close();
        } catch (SQLException e) {
            System.err.println("Error initializing database: " + e.getMessage());
        }
    }
    
    private static void createTables() throws SQLException {
        Statement stmt = connection.createStatement();
        
        // Create courses table
        stmt.execute(
            "CREATE TABLE IF NOT EXISTS courses (" +
            "course_id INTEGER PRIMARY KEY AUTOINCREMENT," +
            "course_code VARCHAR(10) NOT NULL UNIQUE," +
            "course_name VARCHAR(100) NOT NULL," +
            "credits INTEGER NOT NULL," +
            "department VARCHAR(50) NOT NULL," +
            "semester INTEGER NOT NULL)"
        );
        
        // Create teachers table
        stmt.execute(
            "CREATE TABLE IF NOT EXISTS teachers (" +
            "teacher_id INTEGER PRIMARY KEY AUTOINCREMENT," +
            "name VARCHAR(100) NOT NULL," +
            "email VARCHAR(100) UNIQUE NOT NULL," +
            "department VARCHAR(50) NOT NULL," +
            "specialization VARCHAR(100)," +
            "phone VARCHAR(15))"
        );
        
        // Create classrooms table
        stmt.execute(
            "CREATE TABLE IF NOT EXISTS classrooms (" +
            "room_id INTEGER PRIMARY KEY AUTOINCREMENT," +
            "room_name VARCHAR(20) NOT NULL UNIQUE," +
            "capacity INTEGER NOT NULL," +
            "building VARCHAR(50) NOT NULL," +
            "equipment TEXT)"
        );
        
        // Create time_slots table
        stmt.execute(
            "CREATE TABLE IF NOT EXISTS time_slots (" +
            "slot_id INTEGER PRIMARY KEY AUTOINCREMENT," +
            "day_of_week VARCHAR(10) NOT NULL," +
            "start_time TIME NOT NULL," +
            "end_time TIME NOT NULL," +
            "slot_name VARCHAR(50) NOT NULL)"
        );
        
        // Create timetable table
        stmt.execute(
            "CREATE TABLE IF NOT EXISTS timetable (" +
            "schedule_id INTEGER PRIMARY KEY AUTOINCREMENT," +
            "course_id INTEGER NOT NULL," +
            "teacher_id INTEGER NOT NULL," +
            "room_id INTEGER NOT NULL," +
            "slot_id INTEGER NOT NULL," +
            "semester INTEGER NOT NULL," +
            "academic_year VARCHAR(10) NOT NULL," +
            "FOREIGN KEY (course_id) REFERENCES courses(course_id)," +
            "FOREIGN KEY (teacher_id) REFERENCES teachers(teacher_id)," +
            "FOREIGN KEY (room_id) REFERENCES classrooms(room_id)," +
            "FOREIGN KEY (slot_id) REFERENCES time_slots(slot_id)," +
            "UNIQUE (room_id, slot_id, academic_year)," +
            "UNIQUE (teacher_id, slot_id, academic_year))"
        );
        
        stmt.close();
    }
    
    private static void insertDefaultData() throws SQLException {
        Statement stmt = connection.createStatement();
        
        // Insert default time slots
        String[] timeSlots = {
            "INSERT OR IGNORE INTO time_slots (day_of_week, start_time, end_time, slot_name) VALUES ('Monday', '08:00:00', '09:30:00', 'Mon 8:00-9:30')",
            "INSERT OR IGNORE INTO time_slots (day_of_week, start_time, end_time, slot_name) VALUES ('Monday', '09:45:00', '11:15:00', 'Mon 9:45-11:15')",
            "INSERT OR IGNORE INTO time_slots (day_of_week, start_time, end_time, slot_name) VALUES ('Monday', '11:30:00', '13:00:00', 'Mon 11:30-13:00')",
            "INSERT OR IGNORE INTO time_slots (day_of_week, start_time, end_time, slot_name) VALUES ('Monday', '14:00:00', '15:30:00', 'Mon 14:00-15:30')",
            "INSERT OR IGNORE INTO time_slots (day_of_week, start_time, end_time, slot_name) VALUES ('Monday', '15:45:00', '17:15:00', 'Mon 15:45-17:15')",
            "INSERT OR IGNORE INTO time_slots (day_of_week, start_time, end_time, slot_name) VALUES ('Tuesday', '08:00:00', '09:30:00', 'Tue 8:00-9:30')",
            "INSERT OR IGNORE INTO time_slots (day_of_week, start_time, end_time, slot_name) VALUES ('Tuesday', '09:45:00', '11:15:00', 'Tue 9:45-11:15')",
            "INSERT OR IGNORE INTO time_slots (day_of_week, start_time, end_time, slot_name) VALUES ('Tuesday', '11:30:00', '13:00:00', 'Tue 11:30-13:00')",
            "INSERT OR IGNORE INTO time_slots (day_of_week, start_time, end_time, slot_name) VALUES ('Tuesday', '14:00:00', '15:30:00', 'Tue 14:00-15:30')",
            "INSERT OR IGNORE INTO time_slots (day_of_week, start_time, end_time, slot_name) VALUES ('Tuesday', '15:45:00', '17:15:00', 'Tue 15:45-17:15')",
            "INSERT OR IGNORE INTO time_slots (day_of_week, start_time, end_time, slot_name) VALUES ('Wednesday', '08:00:00', '09:30:00', 'Wed 8:00-9:30')",
            "INSERT OR IGNORE INTO time_slots (day_of_week, start_time, end_time, slot_name) VALUES ('Wednesday', '09:45:00', '11:15:00', 'Wed 9:45-11:15')",
            "INSERT OR IGNORE INTO time_slots (day_of_week, start_time, end_time, slot_name) VALUES ('Wednesday', '11:30:00', '13:00:00', 'Wed 11:30-13:00')",
            "INSERT OR IGNORE INTO time_slots (day_of_week, start_time, end_time, slot_name) VALUES ('Wednesday', '14:00:00', '15:30:00', 'Wed 14:00-15:30')",
            "INSERT OR IGNORE INTO time_slots (day_of_week, start_time, end_time, slot_name) VALUES ('Wednesday', '15:45:00', '17:15:00', 'Wed 15:45-17:15')",
            "INSERT OR IGNORE INTO time_slots (day_of_week, start_time, end_time, slot_name) VALUES ('Thursday', '08:00:00', '09:30:00', 'Thu 8:00-9:30')",
            "INSERT OR IGNORE INTO time_slots (day_of_week, start_time, end_time, slot_name) VALUES ('Thursday', '09:45:00', '11:15:00', 'Thu 9:45-11:15')",
            "INSERT OR IGNORE INTO time_slots (day_of_week, start_time, end_time, slot_name) VALUES ('Thursday', '11:30:00', '13:00:00', 'Thu 11:30-13:00')",
            "INSERT OR IGNORE INTO time_slots (day_of_week, start_time, end_time, slot_name) VALUES ('Thursday', '14:00:00', '15:30:00', 'Thu 14:00-15:30')",
            "INSERT OR IGNORE INTO time_slots (day_of_week, start_time, end_time, slot_name) VALUES ('Thursday', '15:45:00', '17:15:00', 'Thu 15:45-17:15')",
            "INSERT OR IGNORE INTO time_slots (day_of_week, start_time, end_time, slot_name) VALUES ('Friday', '08:00:00', '09:30:00', 'Fri 8:00-9:30')",
            "INSERT OR IGNORE INTO time_slots (day_of_week, start_time, end_time, slot_name) VALUES ('Friday', '09:45:00', '11:15:00', 'Fri 9:45-11:15')",
            "INSERT OR IGNORE INTO time_slots (day_of_week, start_time, end_time, slot_name) VALUES ('Friday', '11:30:00', '13:00:00', 'Fri 11:30-13:00')",
            "INSERT OR IGNORE INTO time_slots (day_of_week, start_time, end_time, slot_name) VALUES ('Friday', '14:00:00', '15:30:00', 'Fri 14:00-15:30')",
            "INSERT OR IGNORE INTO time_slots (day_of_week, start_time, end_time, slot_name) VALUES ('Friday', '15:45:00', '17:15:00', 'Fri 15:45-17:15')"
        };
        
        for (String slot : timeSlots) {
            stmt.execute(slot);
        }
        
        stmt.close();
    }
    
    public static void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            System.err.println("Error closing connection: " + e.getMessage());
        }
    }
    
    public static String getDatabasePath() {
        return DB_PATH;
    }
}