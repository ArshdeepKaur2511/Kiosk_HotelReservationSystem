package com.hotelabc.model;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

public class BookingData {
    private int numberOfGuests;
    private LocalDate checkinDate;
    private LocalDate checkoutDate;
    private Map<RoomType, Integer> rooms = new HashMap<>();
    private String guestName;
    private String guestPhone;
    private double estimatedPrice;

    public BookingData() { }

    // getters and setters
    public int getNumberOfGuests() { return numberOfGuests; }
    public void setNumberOfGuests(int numberOfGuests) { this.numberOfGuests = numberOfGuests; }
    public LocalDate getCheckinDate() { return checkinDate; }
    public void setCheckinDate(LocalDate checkinDate) { this.checkinDate = checkinDate; }
    public LocalDate getCheckoutDate() { return checkoutDate; }
    public void setCheckoutDate(LocalDate checkoutDate) { this.checkoutDate = checkoutDate; }
    public Map<RoomType, Integer> getRooms() { return rooms; }
    public void setRooms(Map<RoomType, Integer> rooms) { this.rooms = rooms; }
    public String getGuestName() { return guestName; }
    public void setGuestName(String guestName) { this.guestName = guestName; }
    public String getGuestPhone() { return guestPhone; }
    public void setGuestPhone(String guestPhone) { this.guestPhone = guestPhone; }
    public double getEstimatedPrice() { return estimatedPrice; }
    public void setEstimatedPrice(double estimatedPrice) { this.estimatedPrice = estimatedPrice; }
}
