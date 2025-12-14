// File: src/main/java/com/hotelabc/model/Feedback.java
package com.hotelabc.model;

import java.util.HashMap;
import java.util.Map;

public class Feedback {
    private int feedbackID;
    private int guestID;
    private int reservationID;
    private String comments;
    private int rating; // Assuming rating is an integer (e.g., 1-5)

    // Constructor
    public Feedback(int feedbackID, int guestID, int reservationID, String comments, int rating) {
        this.feedbackID = feedbackID;
        this.guestID = guestID;
        this.reservationID = reservationID;
        this.comments = comments;
        this.rating = rating;
    }

    // Getters
    public int getFeedbackID() {
        return feedbackID;
    }

    public int getGuestID() {
        return guestID;
    }

    public int getReservationID() {
        return reservationID;
    }

    public String getComments() {
        return comments;
    }

    public int getRating() {
        return rating;
    }

    // Setters
    public void setFeedbackID(int feedbackID) {
        this.feedbackID = feedbackID;
    }

    public void setGuestID(int guestID) {
        this.guestID = guestID;
    }

    public void setReservationID(int reservationID) {
        this.reservationID = reservationID;
    }

    public void setComments(String comments) {
        this.comments = comments;
    }

    public void setRating(int rating) {
        this.rating = rating;
    }

    // Methods as per proposal
    public boolean submitFeedback() {
        // This would involve validating feedback and saving it to the database via a DAO.
        System.out.println("Submitting feedback for Guest ID " + guestID + ", Reservation ID " + reservationID);
        // Placeholder for successful submission
        return true;
    }

    public Map<String, String> getFeedbackDetails() {
        Map<String, String> details = new HashMap<>();
        details.put("FeedbackID", String.valueOf(feedbackID));
        details.put("GuestID", String.valueOf(guestID));
        details.put("ReservationID", String.valueOf(reservationID));
        details.put("Comments", comments);
        details.put("Rating", String.valueOf(rating));
        return details;
    }

    @Override
    public String toString() {
        return "Feedback [ID=" + feedbackID + ", Guest=" + guestID + ", Res=" + reservationID + ", Rating=" + rating + "]";
    }
}