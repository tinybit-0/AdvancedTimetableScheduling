package com.timetable.dao;

import com.timetable.model.Classroom;
import com.timetable.util.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ClassroomDAO {
    
    public boolean addClassroom(Classroom classroom) {
        String sql = "INSERT INTO classrooms (room_name, capacity, building, equipment) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, classroom.getRoomName());
            pstmt.setInt(2, classroom.getCapacity());
            pstmt.setString(3, classroom.getBuilding());
            pstmt.setString(4, classroom.getEquipment());
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public List<Classroom> getAllClassrooms() {
        List<Classroom> classrooms = new ArrayList<Classroom>();
        String sql = "SELECT * FROM classrooms ORDER BY room_name";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                Classroom classroom = new Classroom(
                    rs.getInt("room_id"),
                    rs.getString("room_name"),
                    rs.getInt("capacity"),
                    rs.getString("building"),
                    rs.getString("equipment")
                );
                classrooms.add(classroom);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return classrooms;
    }
    
    public boolean updateClassroom(Classroom classroom) {
        String sql = "UPDATE classrooms SET room_name=?, capacity=?, building=?, equipment=? WHERE room_id=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, classroom.getRoomName());
            pstmt.setInt(2, classroom.getCapacity());
            pstmt.setString(3, classroom.getBuilding());
            pstmt.setString(4, classroom.getEquipment());
            pstmt.setInt(5, classroom.getRoomId());
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public boolean deleteClassroom(int roomId) {
        String sql = "DELETE FROM classrooms WHERE room_id=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, roomId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}