// File: src/main/java/com/hotelabc/model/Reservation.java
package com.hotelabc.model;

import java.time.LocalDate; // Preferred for dates in Java 8+
import java.util.HashMap;
import java.util.Map;

public class Reservation {
    private int reservationID;
    private int guestID;
    private int roomID;
    private LocalDate checkinDate;
    private LocalDate checkOutDate;
    private int numberOfGuests;
    private String status; // e.g., Confirmed, Canceled, Checked-In, Checked-Out

    // Constructor
    public Reservation(int reservationID, int guestID, int roomID, LocalDate checkinDate, LocalDate checkOutDate, int numberOfGuests, String status) {
        this.reservationID = reservationID;
        this.guestID = guestID;
        this.roomID = roomID;
        this.checkinDate = checkinDate;
        this.checkOutDate = checkOutDate;
        this.numberOfGuests = numberOfGuests;
        this.status = status;
    }

    // Getters
    public int getReservationID() {
        return reservationID;
    }

    public int getGuestID() {
        return guestID;
    }

    public int getRoomID() {
        return roomID;
    }

    public LocalDate getCheckinDate() {
        return checkinDate;
    }

    public LocalDate getCheckOutDate() {
        return checkOutDate;
    }

    public int getNumberOfGuests() {
        return numberOfGuests;
    }

    public String getStatus() {
        return status;
    }

    // Setters
    public void setReservationID(int reservationID) {
        this.reservationID = reservationID;
    }

    public void setGuestID(int guestID) {
        this.guestID = guestID;
    }

    public void setRoomID(int roomID) {
        this.roomID = roomID;
    }

    public void setCheckinDate(LocalDate checkinDate) {
        this.checkinDate = checkinDate;
    }

    public void setCheckOutDate(LocalDate checkOutDate) {
        this.checkOutDate = checkOutDate;
    }

    public void setNumberOfGuests(int numberOfGuests) {
        this.numberOfGuests = numberOfGuests;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    // Methods as per proposal
    public boolean createReservation() {
        // This method will typically involve interacting with a DAO to save to the database.
        // For now, it's a placeholder for business logic.
        System.out.println("Attempting to create reservation...");
        // Placeholder for successful creation
        return true;
    }

    public boolean cancelReservation() {
        // Update status to 'Canceled' and potentially free up room
        System.out.println("Attempting to cancel reservation ID: " + reservationID);
        this.status = "Canceled";
        return true;
    }

    public Map<String, String> getReservationDetails() {
        Map<String, String> details = new HashMap<>();
        details.put("ReservationID", String.valueOf(reservationID));
        details.put("GuestID", String.valueOf(guestID));
        details.put("RoomID", String.valueOf(roomID));
        details.put("CheckinDate", checkinDate.toString());
        details.put("CheckOutDate", checkOutDate.toString());
        details.put("NumberOfGuests", String.valueOf(numberOfGuests));
        details.put("Status", status);
        return details;
    }

    public boolean confirmReservation() {
        // Set status to 'Confirmed'
        System.out.println("Confirming reservation ID: " + reservationID);
        this.status = "Confirmed";
        return true;
    }

    @Override
    public String toString() {
        return "Reservation [ID=" + reservationID + ", Guest=" + guestID + ", Room=" + roomID +
                ", Check-in=" + checkinDate + ", Check-out=" + checkOutDate +
                ", Guests=" + numberOfGuests + ", Status=" + status + "]";
    }
}