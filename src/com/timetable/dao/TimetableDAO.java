package com.timetable.dao;

import com.timetable.model.TimetableEntry;
import com.timetable.util.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TimetableDAO {
    
    public boolean addTimetableEntry(TimetableEntry entry) {
        String sql = "INSERT INTO timetable (course_id, teacher_id, room_id, slot_id, semester, academic_year) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, entry.getCourseId());
            pstmt.setInt(2, entry.getTeacherId());
            pstmt.setInt(3, entry.getRoomId());
            pstmt.setInt(4, entry.getSlotId());
            pstmt.setInt(5, entry.getSemester());
            pstmt.setString(6, entry.getAcademicYear());
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public List<TimetableEntry> getAllTimetableEntries() {
        List<TimetableEntry> entries = new ArrayList<TimetableEntry>();
        String sql = "SELECT t.*, c.course_name, c.course_code, te.name as teacher_name, " +
                     "r.room_name, ts.slot_name " +
                     "FROM timetable t " +
                     "JOIN courses c ON t.course_id = c.course_id " +
                     "JOIN teachers te ON t.teacher_id = te.teacher_id " +
                     "JOIN classrooms r ON t.room_id = r.room_id " +
                     "JOIN time_slots ts ON t.slot_id = ts.slot_id " +
                     "ORDER BY ts.day_of_week, ts.start_time";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                TimetableEntry entry = new TimetableEntry();
                entry.setScheduleId(rs.getInt("schedule_id"));
                entry.setCourseId(rs.getInt("course_id"));
                entry.setTeacherId(rs.getInt("teacher_id"));
                entry.setRoomId(rs.getInt("room_id"));
                entry.setSlotId(rs.getInt("slot_id"));
                entry.setSemester(rs.getInt("semester"));
                entry.setAcademicYear(rs.getString("academic_year"));
                entry.setCourseName(rs.getString("course_name"));
                entry.setCourseCode(rs.getString("course_code"));
                entry.setTeacherName(rs.getString("teacher_name"));
                entry.setRoomName(rs.getString("room_name"));
                entry.setSlotName(rs.getString("slot_name"));
                entries.add(entry);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return entries;
    }
    
    public boolean checkConflict(int teacherId, int roomId, int slotId, String academicYear) {
        String sql = "SELECT COUNT(*) FROM timetable WHERE (teacher_id=? OR room_id=?) AND slot_id=? AND academic_year=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, teacherId);
            pstmt.setInt(2, roomId);
            pstmt.setInt(3, slotId);
            pstmt.setString(4, academicYear);
            
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    
    public List<TimetableEntry> getTimetableBySemester(int semester, String academicYear) {
        List<TimetableEntry> entries = new ArrayList<TimetableEntry>();
        String sql = "SELECT t.*, c.course_name, c.course_code, te.name as teacher_name, " +
                     "r.room_name, ts.slot_name " +
                     "FROM timetable t " +
                     "JOIN courses c ON t.course_id = c.course_id " +
                     "JOIN teachers te ON t.teacher_id = te.teacher_id " +
                     "JOIN classrooms r ON t.room_id = r.room_id " +
                     "JOIN time_slots ts ON t.slot_id = ts.slot_id " +
                     "WHERE t.semester=? AND t.academic_year=? " +
                     "ORDER BY ts.day_of_week, ts.start_time";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, semester);
            pstmt.setString(2, academicYear);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                TimetableEntry entry = new TimetableEntry();
                entry.setScheduleId(rs.getInt("schedule_id"));
                entry.setCourseId(rs.getInt("course_id"));
                entry.setTeacherId(rs.getInt("teacher_id"));
                entry.setRoomId(rs.getInt("room_id"));
                entry.setSlotId(rs.getInt("slot_id"));
                entry.setSemester(rs.getInt("semester"));
                entry.setAcademicYear(rs.getString("academic_year"));
                entry.setCourseName(rs.getString("course_name"));
                entry.setCourseCode(rs.getString("course_code"));
                entry.setTeacherName(rs.getString("teacher_name"));
                entry.setRoomName(rs.getString("room_name"));
                entry.setSlotName(rs.getString("slot_name"));
                entries.add(entry);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return entries;
    }
}