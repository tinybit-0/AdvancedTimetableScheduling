package com.timetable.model;

public class TimetableEntry {
    private int scheduleId;
    private int courseId;
    private int teacherId;
    private int roomId;
    private int slotId;
    private int semester;
    private String academicYear;
    
    // Additional fields for display
    private String courseName;
    private String courseCode;
    private String teacherName;
    private String roomName;
    private String slotName;
    
    public TimetableEntry() {}
    
    public TimetableEntry(int scheduleId, int courseId, int teacherId, int roomId, int slotId, int semester, String academicYear) {
        this.scheduleId = scheduleId;
        this.courseId = courseId;
        this.teacherId = teacherId;
        this.roomId = roomId;
        this.slotId = slotId;
        this.semester = semester;
        this.academicYear = academicYear;
    }
    
    // Getters and Setters
    public int getScheduleId() { return scheduleId; }
    public void setScheduleId(int scheduleId) { this.scheduleId = scheduleId; }
    
    public int getCourseId() { return courseId; }
    public void setCourseId(int courseId) { this.courseId = courseId; }
    
    public int getTeacherId() { return teacherId; }
    public void setTeacherId(int teacherId) { this.teacherId = teacherId; }
    
    public int getRoomId() { return roomId; }
    public void setRoomId(int roomId) { this.roomId = roomId; }
    
    public int getSlotId() { return slotId; }
    public void setSlotId(int slotId) { this.slotId = slotId; }
    
    public int getSemester() { return semester; }
    public void setSemester(int semester) { this.semester = semester; }
    
    public String getAcademicYear() { return academicYear; }
    public void setAcademicYear(String academicYear) { this.academicYear = academicYear; }
    
    public String getCourseName() { return courseName; }
    public void setCourseName(String courseName) { this.courseName = courseName; }
    
    public String getCourseCode() { return courseCode; }
    public void setCourseCode(String courseCode) { this.courseCode = courseCode; }
    
    public String getTeacherName() { return teacherName; }
    public void setTeacherName(String teacherName) { this.teacherName = teacherName; }
    
    public String getRoomName() { return roomName; }
    public void setRoomName(String roomName) { this.roomName = roomName; }
    
    public String getSlotName() { return slotName; }
    public void setSlotName(String slotName) { this.slotName = slotName; }
}