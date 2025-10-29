package com.timetable.model;

public class Classroom {
    private int roomId;
    private String roomName;
    private int capacity;
    private String building;
    private String equipment;
    
    public Classroom() {}
    
    public Classroom(int roomId, String roomName, int capacity, String building, String equipment) {
        this.roomId = roomId;
        this.roomName = roomName;
        this.capacity = capacity;
        this.building = building;
        this.equipment = equipment;
    }
    
    // Getters and Setters
    public int getRoomId() { return roomId; }
    public void setRoomId(int roomId) { this.roomId = roomId; }
    
    public String getRoomName() { return roomName; }
    public void setRoomName(String roomName) { this.roomName = roomName; }
    
    public int getCapacity() { return capacity; }
    public void setCapacity(int capacity) { this.capacity = capacity; }
    
    public String getBuilding() { return building; }
    public void setBuilding(String building) { this.building = building; }
    
    public String getEquipment() { return equipment; }
    public void setEquipment(String equipment) { this.equipment = equipment; }
    
    @Override
    public String toString() {
        return roomName + " (" + building + ") - " + capacity + " seats";
    }
}