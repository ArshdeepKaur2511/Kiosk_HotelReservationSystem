package com.hotelabc.controller;

import com.hotelabc.util.DatabaseConnection;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import javafx.scene.Scene;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;



public class GuestInfoController {

    @FXML
    private TextField fieldName;

    @FXML
    private TextField fieldPhoneNumber;

    @FXML
    private Button btnSelectRooms;

    // IDs passed from previous pages
    private String guestId;
    private String reservationId;

    public void setGuestId(String guestId) {
        this.guestId = guestId;
    }

    public void setReservationId(String reservationId) {
        this.reservationId = reservationId;
    }

    @FXML
    public void initialize() {
        btnSelectRooms.setOnAction(e -> goToSelectRooms());
    }

    @FXML
    private void goToSelectRooms() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/hotelabc/view/SelectRooms.fxml"));
            Parent root = loader.load();

            SelectRoomsController controller = loader.getController();
            controller.setGuestId(guestId);
            controller.setReservationId(reservationId);

            Stage stage = (Stage) btnSelectRooms.getScene().getWindow();
            stage.setScene(new Scene(root));
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }

    @FXML
    private void goToBookingSummary() {
        String name = fieldName.getText();
        String phone = fieldPhoneNumber.getText();

        if (name.isEmpty() || phone.isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Input Error");
            alert.setHeaderText(null);
            alert.setContentText("Please fill in both name and phone number.");
            alert.showAndWait();
            return;
        }

        // Save guest details in DB
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "UPDATE guests SET name = ?, phone = ? WHERE guest_id = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, name);
            stmt.setString(2, phone);
            stmt.setString(3, guestId);

            int rowsUpdated = stmt.executeUpdate();
            if (rowsUpdated == 0) {
                // If guest doesn't exist yet, insert instead
                sql = "INSERT INTO guests (guest_id, name, phone) VALUES (?, ?, ?)";
                stmt = conn.prepareStatement(sql);
                stmt.setString(1, guestId);
                stmt.setString(2, name);
                stmt.setString(3, phone);
                stmt.executeUpdate();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        // Go to booking summary
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/hotelabc/view/BookingSummary.fxml"));
            Parent root = loader.load();

            BookingSummaryController controller = loader.getController();
            controller.setGuestAndReservationId(guestId, reservationId);
            controller.setReservationId(reservationId);
            controller.setGuestId(guestId);

            Stage stage = (Stage) fieldName.getScene().getWindow();
            stage.setScene(new Scene(root));
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }
}
