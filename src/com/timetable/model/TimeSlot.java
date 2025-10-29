package com.timetable.model;

public class TimeSlot {
    private int slotId;
    private String slotName;
    private String dayOfWeek;
    private String startTime;
    private String endTime;
    private boolean isActive;
    
    // Constructors
    public TimeSlot() {}
    
    public TimeSlot(String slotName, String dayOfWeek, String startTime, String endTime) {
        this.slotName = slotName;
        this.dayOfWeek = dayOfWeek;
        this.startTime = startTime;
        this.endTime = endTime;
        this.isActive = true;
    }
    
    // Getters and Setters
    public int getSlotId() {
        return slotId;
    }
    
    public void setSlotId(int slotId) {
        this.slotId = slotId;
    }
    
    public String getSlotName() {
        return slotName;
    }
    
    public void setSlotName(String slotName) {
        this.slotName = slotName;
    }
    
    public String getDayOfWeek() {
        return dayOfWeek;
    }
    
    public void setDayOfWeek(String dayOfWeek) {
        this.dayOfWeek = dayOfWeek;
    }
    
    public String getStartTime() {
        return startTime;
    }
    
    public void setStartTime(String startTime) {
        this.startTime = startTime;
    }
    
    public String getEndTime() {
        return endTime;
    }
    
    public void setEndTime(String endTime) {
        this.endTime = endTime;
    }
    
    public boolean isActive() {
        return isActive;
    }
    
    public void setActive(boolean active) {
        isActive = active;
    }
    
    @Override
    public String toString() {
        return slotName + " (" + dayOfWeek + " " + startTime + "-" + endTime + ")";
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        TimeSlot timeSlot = (TimeSlot) obj;
        return slotId == timeSlot.slotId;
    }
    
    @Override
    public int hashCode() {
        return Integer.hashCode(slotId);
    }
}