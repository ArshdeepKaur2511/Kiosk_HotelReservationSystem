// File: src/main/java/com/hotelabc/model/Room.java
package com.hotelabc.model;

import java.math.BigDecimal; // Good for currency
import java.util.HashMap;
import java.util.Map;

public class Room {
    private int roomID;
    private RoomType roomType;
    private int numberOfBeds;
    private BigDecimal price; // Use BigDecimal for currency to avoid floating-point inaccuracies
    private String status; // e.g., Available, Booked, Under Maintenance

    // Constructor
    public Room(int roomID, RoomType roomType, int numberOfBeds, BigDecimal price, String status) {
        this.roomID = roomID;
        this.roomType = roomType;
        this.numberOfBeds = numberOfBeds;
        this.price = price;
        this.status = status;
    }

    // Getters
    public int getRoomID() {
        return roomID;
    }

    public RoomType getRoomType() {
        return roomType;
    }

    public int getNumberOfBeds() {
        return numberOfBeds;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public String getStatus() {
        return status;
    }

    // Setters
    public void setRoomID(int roomID) {
        this.roomID = roomID;
    }

    public void setRoomType(RoomType roomType) {
        this.roomType = roomType;
    }

    public void setNumberOfBeds(int numberOfBeds) {
        this.numberOfBeds = numberOfBeds;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    // Methods as per proposal
    public Map<String, String> getRoomDetails() {
        Map<String, String> details = new HashMap<>();
        details.put("RoomID", String.valueOf(roomID));
        details.put("RoomType", roomType.name());
        details.put("NumberOfBeds", String.valueOf(numberOfBeds));
        details.put("Price", price.toPlainString());
        details.put("Status", status);
        return details;
    }

    public void setRoomDetails(Map<String, String> details) {
        if (details.containsKey("RoomType")) this.roomType = RoomType.valueOf(details.get("RoomType"));
        if (details.containsKey("NumberOfBeds")) this.numberOfBeds = Integer.parseInt(details.get("NumberOfBeds"));
        if (details.containsKey("Price")) this.price = new BigDecimal(details.get("Price"));
        if (details.containsKey("Status")) this.status = details.get("Status");
    }

    public boolean checkRoomAvailability() {
        return "Available".equalsIgnoreCase(this.status);
    }

    @Override
    public String toString() {
        return "Room [ID=" + roomID + ", Type=" + roomType + ", Beds=" + numberOfBeds + ", Price=" + price + ", Status=" + status + "]";
    }
}
