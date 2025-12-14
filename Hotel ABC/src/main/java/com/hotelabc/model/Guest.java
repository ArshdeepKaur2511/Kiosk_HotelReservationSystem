// File: src/main/java/com/hotelabc/model/Guest.java
package com.hotelabc.model;

import java.util.HashMap;
import java.util.Map;

public class Guest {
    private int guestID;
    private String name;
    private String phoneNumber;
    private String email;
    private String address;
    private String feedback; // As per proposed properties

    // Constructor
    public Guest(int guestID, String name, String phoneNumber, String email, String address, String feedback) {
        this.guestID = guestID;
        this.name = name;
        this.phoneNumber = phoneNumber;
        this.email = email;
        this.address = address;
        this.feedback = feedback;
    }

    // Getters
    public int getGuestID() {
        return guestID;
    }

    public String getName() {
        return name;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public String getEmail() {
        return email;
    }

    public String getAddress() {
        return address;
    }

    public String getFeedback() {
        return feedback;
    }

    // Setters
    public void setGuestID(int guestID) {
        this.guestID = guestID;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public void setFeedback(String feedback) {
        this.feedback = feedback;
    }

    // Methods as per proposal
    public Map<String, String> getGuestDetails() {
        Map<String, String> details = new HashMap<>();
        details.put("GuestID", String.valueOf(guestID));
        details.put("Name", name);
        details.put("PhoneNumber", phoneNumber);
        details.put("Email", email);
        details.put("Address", address);
        details.put("Feedback", feedback);
        return details;
    }

    public void setGuestDetails(Map<String, String> details) {
        if (details.containsKey("Name")) this.name = details.get("Name");
        if (details.containsKey("PhoneNumber")) this.phoneNumber = details.get("PhoneNumber");
        if (details.containsKey("Email")) this.email = details.get("Email");
        if (details.containsKey("Address")) this.address = details.get("Address");
        if (details.containsKey("Feedback")) this.feedback = details.get("Feedback");
        // Note: GuestID is usually set during creation or database retrieval, not directly set this way
    }

    public boolean validateGuestDetails() {
        // Implement validation logic here
        // Example: Check if name and phone number are not empty
        if (name == null || name.trim().isEmpty()) {
            System.out.println("Guest name cannot be empty.");
            return false;
        }
        if (phoneNumber == null || phoneNumber.trim().isEmpty()) {
            System.out.println("Phone number cannot be empty.");
            return false;
        }
        // Basic phone number format validation (can be more robust)
        if (!phoneNumber.matches("\\d{10}")) { // Assumes 10-digit number
            System.out.println("Phone number must be 10 digits.");
            return false;
        }
        // Add more validation for email, address if needed
        return true;
    }

    @Override
    public String toString() {
        return "Guest [ID=" + guestID + ", Name=" + name + ", Phone=" + phoneNumber + ", Email=" + email + "]";
    }
}