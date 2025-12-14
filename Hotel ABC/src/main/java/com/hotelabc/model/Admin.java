// File: src/main/java/com/hotelabc/model/Admin.java
package com.hotelabc.model;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
// In a real application, you would use a password hashing library like BCrypt
// For this example, we'll use a placeholder for login logic.

public class Admin {
    private int adminID;
    private String username;
    private String password; // Store hashed password in production

    // Constructor
    public Admin(int adminID, String username, String password) {
        this.adminID = adminID;
        this.username = username;
        this.password = password; // In real app, this would be the hashed password
    }

    // Getters
    public int getAdminID() {
        return adminID;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() { // Be cautious returning raw password, even if hashed
        return password;
    }

    // Setters
    public void setAdminID(int adminID) {
        this.adminID = adminID;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public void setPassword(String password) { // Setter for updating password (should hash here too)
        this.password = password; // In real app, hash new password
    }

    // Methods as per proposal
    public boolean login(String enteredUsername, String enteredPassword) {
        // In a real application, 'password' here would be a hashed value from the DB.
        // You'd hash enteredPassword and compare.
        // For this example, direct comparison for simplicity.
        return this.username.equals(enteredUsername) && this.password.equals(enteredPassword);
    }

    public List<Guest> searchGuest(String query, List<Guest> allGuests) {
        // This method would typically interact with a GuestDAO to search the database.
        // For demonstration, a simple in-memory search.
        System.out.println("Admin " + username + " searching for guests with query: " + query);
        // Placeholder: return a filtered list based on name or phone
        return allGuests.stream()
                .filter(g -> g.getName().toLowerCase().contains(query.toLowerCase()) ||
                        g.getPhoneNumber().contains(query))
                .collect(java.util.stream.Collectors.toList());
    }

    public boolean checkOutGuest(Reservation reservation, Billing bill) {
        // This method orchestrates the checkout process.
        // It would involve updating reservation status, potentially generating/finalizing bill,
        // and making the room available.
        System.out.println("Admin " + username + " checking out guest for Reservation ID: " + reservation.getReservationID());
        // For actual implementation, this method in the controller would call DAO methods.
        // Example: reservation.setStatus("Checked-Out"); room.setStatus("Available"); bill.printBill();
        return true; // Placeholder for success
    }

    public Map<String, Object> generateReport() {
        // This method would fetch data from DAOs to compile various reports.
        // Example: total bookings, revenue, guest feedback summary.
        System.out.println("Admin " + username + " generating reports.");
        Map<String, Object> reportData = new HashMap<>();
        reportData.put("TotalBookings", 150);
        reportData.put("TotalRevenue", new BigDecimal("50000.00"));
        reportData.put("AverageRating", 4.2);
        return reportData;
    }

    @Override
    public String toString() {
        return "Admin [ID=" + adminID + ", Username=" + username + "]";
    }
}