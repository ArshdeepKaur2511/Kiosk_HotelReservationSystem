package com.hotelabc.controller;

import com.hotelabc.util.DatabaseConnection;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import javafx.scene.Scene;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.io.IOException;

public class ThankYouForBookingController {

    @FXML
    private Label reservationIDLabel;

    @FXML
    private Label guestIdLabel;

    @FXML
    private Button mainBtn;

    private String guestId;
    private String reservationId;

    // Call this method to set IDs (pass them from previous controller)
    public void setIds(String guestId, String reservationId) {
        this.guestId = guestId;
        this.reservationId = reservationId;
        loadBookingInfo();
    }

    public void setGuestId(String guestId) {
        this.guestId = guestId;
    }

    public void setReservationId(String reservationId) {
        this.reservationId = reservationId;
    }

    private void loadBookingInfo() {
        try (Connection conn = DatabaseConnection.getConnection()) {
            // Query guests table for guest info if needed (optional, here just displaying IDs)
            // You can extend this to show guest name or reservation details

            // Display reservation and guest IDs
            reservationIDLabel.setText("Reservation ID: " + reservationId);
            guestIdLabel.setText("Guest ID: " + guestId);

        } catch (SQLException e) {
            e.printStackTrace();
            reservationIDLabel.setText("Reservation ID: Error");
            guestIdLabel.setText("Guest ID: Error");
        }
    }

    @FXML
    public void initialize() {
        mainBtn.setOnAction(e -> backToMain());
    }

    private void backToMain() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/hotelabc/view/KioskMainScreen.fxml"));
            Parent root = loader.load();

            Stage stage = (Stage) mainBtn.getScene().getWindow();
            stage.setScene(new Scene(root));

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
