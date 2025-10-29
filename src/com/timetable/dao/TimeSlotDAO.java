package com.timetable.dao;

import com.timetable.model.TimeSlot;
import com.timetable.util.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TimeSlotDAO {
    
    public TimeSlotDAO() {
        createTableIfNotExists();
        addMissingColumns();
    }
    
    private void createTableIfNotExists() {
        String createTableSQL = "CREATE TABLE IF NOT EXISTS time_slots (" +
            "slot_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
            "slot_name VARCHAR(100) NOT NULL, " +
            "day_of_week VARCHAR(20) NOT NULL, " +
            "start_time VARCHAR(10) NOT NULL, " +
            "end_time VARCHAR(10) NOT NULL" +
            ")";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute(createTableSQL);
            System.out.println("✅ time_slots table created/verified");
        } catch (SQLException e) {
            System.err.println("❌ Error creating time_slots table: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private void addMissingColumns() {
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement()) {
            
            // Check if is_active column exists
            DatabaseMetaData metaData = conn.getMetaData();
            ResultSet columns = metaData.getColumns(null, null, "time_slots", "is_active");
            
            if (!columns.next()) {
                // Column doesn't exist, add it
                System.out.println("🔧 Adding missing is_active column...");
                stmt.execute("ALTER TABLE time_slots ADD COLUMN is_active BOOLEAN DEFAULT 1");
                System.out.println("✅ is_active column added successfully");
            } else {
                System.out.println("✅ is_active column already exists");
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error adding missing columns: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    public boolean addTimeSlot(TimeSlot timeSlot) {
        System.out.println("🔍 Attempting to add time slot to database...");
        System.out.println("📋 Slot details: " + timeSlot.getSlotName() + 
                          ", " + timeSlot.getDayOfWeek() + 
                          ", " + timeSlot.getStartTime() + 
                          "-" + timeSlot.getEndTime());
        
        // First check if duplicate exists
        if (isDuplicateTimeSlot(timeSlot)) {
            System.out.println("❌ Duplicate time slot found!");
            return false;
        }
        
        String sql = "INSERT INTO time_slots (slot_name, day_of_week, start_time, end_time, is_active) VALUES (?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            System.out.println("🔗 Database connection established");
            
            pstmt.setString(1, timeSlot.getSlotName());
            pstmt.setString(2, timeSlot.getDayOfWeek());
            pstmt.setString(3, timeSlot.getStartTime());
            pstmt.setString(4, timeSlot.getEndTime());
            pstmt.setBoolean(5, timeSlot.isActive());
            
            System.out.println("📝 SQL prepared: " + sql);
            
            int rowsAffected = pstmt.executeUpdate();
            System.out.println("📊 Rows affected: " + rowsAffected);
            
            boolean success = rowsAffected > 0;
            if (success) {
                System.out.println("✅ Time slot added successfully!");
            } else {
                System.out.println("❌ No rows were inserted!");
            }
            
            return success;
            
        } catch (SQLException e) {
            System.err.println("❌ SQL Error adding time slot: " + e.getMessage());
            System.err.println("❌ SQL State: " + e.getSQLState());
            System.err.println("❌ Error Code: " + e.getErrorCode());
            e.printStackTrace();
            return false;
        } catch (Exception e) {
            System.err.println("❌ General error adding time slot: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    private boolean isDuplicateTimeSlot(TimeSlot timeSlot) {
        String sql = "SELECT COUNT(*) FROM time_slots WHERE day_of_week = ? AND start_time = ? AND end_time = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, timeSlot.getDayOfWeek());
            pstmt.setString(2, timeSlot.getStartTime());
            pstmt.setString(3, timeSlot.getEndTime());
            
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                int count = rs.getInt(1);
                System.out.println("🔍 Duplicate check: found " + count + " matching time slots");
                return count > 0;
            }
        } catch (SQLException e) {
            System.err.println("❌ Error checking for duplicates: " + e.getMessage());
            e.printStackTrace();
        }
        
        return false;
    }
    
    public List<TimeSlot> getAllTimeSlots() {
        List<TimeSlot> timeSlots = new ArrayList<TimeSlot>();
        
        // First check if is_active column exists, if not use default query
        String sql = hasIsActiveColumn() ? 
            "SELECT * FROM time_slots ORDER BY CASE day_of_week " +
            "WHEN 'Monday' THEN 1 WHEN 'Tuesday' THEN 2 WHEN 'Wednesday' THEN 3 " +
            "WHEN 'Thursday' THEN 4 WHEN 'Friday' THEN 5 WHEN 'Saturday' THEN 6 " +
            "WHEN 'Sunday' THEN 7 END, start_time" :
            "SELECT *, 1 as is_active FROM time_slots ORDER BY CASE day_of_week " +
            "WHEN 'Monday' THEN 1 WHEN 'Tuesday' THEN 2 WHEN 'Wednesday' THEN 3 " +
            "WHEN 'Thursday' THEN 4 WHEN 'Friday' THEN 5 WHEN 'Saturday' THEN 6 " +
            "WHEN 'Sunday' THEN 7 END, start_time";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                TimeSlot timeSlot = new TimeSlot();
                timeSlot.setSlotId(rs.getInt("slot_id"));
                timeSlot.setSlotName(rs.getString("slot_name"));
                timeSlot.setDayOfWeek(rs.getString("day_of_week"));
                timeSlot.setStartTime(rs.getString("start_time"));
                timeSlot.setEndTime(rs.getString("end_time"));
                
                try {
                    timeSlot.setActive(rs.getBoolean("is_active"));
                } catch (SQLException e) {
                    timeSlot.setActive(true); // Default to active if column doesn't exist
                }
                
                timeSlots.add(timeSlot);
            }
            
            System.out.println("📊 Retrieved " + timeSlots.size() + " time slots from database");
            
        } catch (SQLException e) {
            System.err.println("❌ Error retrieving time slots: " + e.getMessage());
            e.printStackTrace();
        }
        
        return timeSlots;
    }
    
    public List<TimeSlot> getActiveTimeSlots() {
        List<TimeSlot> timeSlots = new ArrayList<TimeSlot>();
        
        // Check if is_active column exists
        String sql = hasIsActiveColumn() ? 
            "SELECT * FROM time_slots WHERE is_active = 1 ORDER BY CASE day_of_week " +
            "WHEN 'Monday' THEN 1 WHEN 'Tuesday' THEN 2 WHEN 'Wednesday' THEN 3 " +
            "WHEN 'Thursday' THEN 4 WHEN 'Friday' THEN 5 WHEN 'Saturday' THEN 6 " +
            "WHEN 'Sunday' THEN 7 END, start_time" :
            "SELECT *, 1 as is_active FROM time_slots ORDER BY CASE day_of_week " +
            "WHEN 'Monday' THEN 1 WHEN 'Tuesday' THEN 2 WHEN 'Wednesday' THEN 3 " +
            "WHEN 'Thursday' THEN 4 WHEN 'Friday' THEN 5 WHEN 'Saturday' THEN 6 " +
            "WHEN 'Sunday' THEN 7 END, start_time";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                TimeSlot timeSlot = new TimeSlot();
                timeSlot.setSlotId(rs.getInt("slot_id"));
                timeSlot.setSlotName(rs.getString("slot_name"));
                timeSlot.setDayOfWeek(rs.getString("day_of_week"));
                timeSlot.setStartTime(rs.getString("start_time"));
                timeSlot.setEndTime(rs.getString("end_time"));
                
                try {
                    timeSlot.setActive(rs.getBoolean("is_active"));
                } catch (SQLException e) {
                    timeSlot.setActive(true); // Default to active if column doesn't exist
                }
                
                timeSlots.add(timeSlot);
            }
        } catch (SQLException e) {
            System.err.println("❌ Error retrieving active time slots: " + e.getMessage());
            e.printStackTrace();
        }
        
        return timeSlots;
    }
    
    private boolean hasIsActiveColumn() {
        try (Connection conn = DatabaseConnection.getConnection()) {
            DatabaseMetaData metaData = conn.getMetaData();
            ResultSet columns = metaData.getColumns(null, null, "time_slots", "is_active");
            return columns.next();
        } catch (SQLException e) {
            return false;
        }
    }
    
    public void createDefaultTimeSlots() {
        System.out.println("🚀 Creating default time slots...");
        
        String[] days = {"Monday", "Tuesday", "Wednesday", "Thursday", "Friday"};
        String[][] timeSlots = {
            {"08:00", "09:30", "Morning Slot 1"},
            {"09:45", "11:15", "Morning Slot 2"},
            {"11:30", "13:00", "Morning Slot 3"},
            {"14:00", "15:30", "Afternoon Slot 1"},
            {"15:45", "17:15", "Afternoon Slot 2"}
        };
        
        int addedCount = 0;
        int skippedCount = 0;
        
        for (String day : days) {
            for (int i = 0; i < timeSlots.length; i++) {
                String startTime = timeSlots[i][0];
                String endTime = timeSlots[i][1];
                String slotType = timeSlots[i][2];
                String slotName = day.substring(0, 3) + " " + startTime + "-" + endTime + " (" + slotType + ")";
                
                TimeSlot timeSlot = new TimeSlot();
                timeSlot.setSlotName(slotName);
                timeSlot.setDayOfWeek(day);
                timeSlot.setStartTime(startTime);
                timeSlot.setEndTime(endTime);
                timeSlot.setActive(true);
                
                if (!isDuplicateTimeSlot(timeSlot)) {
                    if (addTimeSlot(timeSlot)) {
                        addedCount++;
                        System.out.println("✅ Added: " + slotName);
                    }
                } else {
                    skippedCount++;
                    System.out.println("⏭️ Skipped duplicate: " + slotName);
                }
            }
        }
        
        System.out.println("📊 Default time slots creation complete:");
        System.out.println("   ✅ Added: " + addedCount);
        System.out.println("   ⏭️ Skipped: " + skippedCount);
    }
    
    public TimeSlot getTimeSlotById(int slotId) {
        String sql = hasIsActiveColumn() ? 
            "SELECT * FROM time_slots WHERE slot_id = ?" :
            "SELECT *, 1 as is_active FROM time_slots WHERE slot_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, slotId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                TimeSlot timeSlot = new TimeSlot();
                timeSlot.setSlotId(rs.getInt("slot_id"));
                timeSlot.setSlotName(rs.getString("slot_name"));
                timeSlot.setDayOfWeek(rs.getString("day_of_week"));
                timeSlot.setStartTime(rs.getString("start_time"));
                timeSlot.setEndTime(rs.getString("end_time"));
                
                try {
                    timeSlot.setActive(rs.getBoolean("is_active"));
                } catch (SQLException e) {
                    timeSlot.setActive(true);
                }
                
                return timeSlot;
            }
        } catch (SQLException e) {
            System.err.println("❌ Error getting time slot by ID: " + e.getMessage());
            e.printStackTrace();
        }
        
        return null;
    }
    
    public boolean updateTimeSlot(TimeSlot timeSlot) {
        String sql = "UPDATE time_slots SET slot_name = ?, day_of_week = ?, start_time = ?, end_time = ?, is_active = ? WHERE slot_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, timeSlot.getSlotName());
            pstmt.setString(2, timeSlot.getDayOfWeek());
            pstmt.setString(3, timeSlot.getStartTime());
            pstmt.setString(4, timeSlot.getEndTime());
            pstmt.setBoolean(5, timeSlot.isActive());
            pstmt.setInt(6, timeSlot.getSlotId());
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("❌ Error updating time slot: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    public boolean deleteTimeSlot(int slotId) {
        String sql = "DELETE FROM time_slots WHERE slot_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, slotId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("❌ Error deleting time slot: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
}