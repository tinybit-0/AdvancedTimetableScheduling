package com.timetable.model;

public class Teacher {
    private int teacherId;
    private String name;
    private String email;
    private String department;
    private String specialization;
    private String phone;
    
    public Teacher() {}
    
    public Teacher(int teacherId, String name, String email, String department, String specialization, String phone) {
        this.teacherId = teacherId;
        this.name = name;
        this.email = email;
        this.department = department;
        this.specialization = specialization;
        this.phone = phone;
    }
    
    // Getters and Setters
    public int getTeacherId() { return teacherId; }
    public void setTeacherId(int teacherId) { this.teacherId = teacherId; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    
    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }
    
    public String getSpecialization() { return specialization; }
    public void setSpecialization(String specialization) { this.specialization = specialization; }
    
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    
    @Override
    public String toString() {
        return name + " (" + department + ")";
    }
}