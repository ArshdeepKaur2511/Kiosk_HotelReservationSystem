// File: src/main/java/com/hotelabc/model/Kiosk.java
package com.hotelabc.model;

import java.math.BigDecimal;
import java.util.Map;
import java.util.HashMap;

public class Kiosk {
    private int kioskID;
    private String location;

    // Constructor
    public Kiosk(int kioskID, String location) {
        this.kioskID = kioskID;
        this.location = location;
    }

    // Getters
    public int getKioskID() {
        return kioskID;
    }

    public String getLocation() {
        return location;
    }

    // Setters
    public void setKioskID(int kioskID) {
        this.kioskID = kioskID;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    // Methods as per proposal
    public void displayWelcomeMessage() {
        System.out.println("Welcome to Hotel ABC! Experience seamless booking at Kiosk ID: " + kioskID + " [" + location + "]");
        // In a real UI, this would show a graphical welcome with a video
    }

    public void guideBookingProcess() {
        System.out.println("Follow the steps on the screen to book your room.");
        // This would involve presenting UI elements for each step
    }

    public boolean validateInput(Map<String, String> inputData, String fieldName) {
        // Implement specific validation rules for different input fields
        String value = inputData.get(fieldName);
        if (value == null || value.trim().isEmpty()) {
            System.out.println(fieldName + " is a required field.");
            return false;
        }
        // Example for numeric input validation (e.g., NumberOfGuests)
        if (fieldName.equals("NumberOfGuests")) {
            try {
                int numGuests = Integer.parseInt(value);
                if (numGuests <= 0) {
                    System.out.println("Number of guests must be positive.");
                    return false;
                }
            } catch (NumberFormatException e) {
                System.out.println("Number of guests must be a valid integer.");
                return false;
            }
        }
        // Add more validation as needed (dates, email format, etc.)
        return true;
    }

    public boolean confirmBooking(Map<String, String> bookingDetails, BigDecimal estimatedPrice, BigDecimal tax) {
        System.out.println("\n--- Booking Details for Confirmation ---");
        bookingDetails.forEach((key, value) -> System.out.println(key + ": " + value));
        System.out.println("Estimated Price: $" + estimatedPrice.toPlainString());
        System.out.println("Tax: $" + tax.toPlainString());
        System.out.println("----------------------------------------");
        System.out.println("Please confirm your booking. (Y/N)");
        // In a real UI, this would await user confirmation
        return true; // Placeholder for successful confirmation
    }

    @Override
    public String toString() {
        return "Kiosk [ID=" + kioskID + ", Location=" + location + "]";
    }
}