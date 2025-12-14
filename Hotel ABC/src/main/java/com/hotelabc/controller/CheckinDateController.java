package com.hotelabc.controller;

import com.hotelabc.util.DatabaseConnection;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDate;

public class CheckinDateController {

    @FXML
    private DatePicker checkinDatePicker;

    @FXML
    private Button numberOfGuestsBtn;

    @FXML
    private Button checkoutDateBtn;

    // These will be set by previous controller
    private String guestId;
    private String reservationId;

    // Setters for guestId and reservationId
    public void setGuestId(String guestId) {
        this.guestId = guestId;
    }

    public void setReservationId(String reservationId) {
        this.reservationId = reservationId;
    }

    // Handle Back button: go back to Number of Guests screen
    @FXML
    private void handleBackToNumberOfGuests(ActionEvent event) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/hotelabc/view/NumberOfGuests.fxml"));
        Parent root = loader.load();

        NumberOfGuestsController controller = loader.getController();
        controller.setGuestId(guestId);
        controller.setReservationId(reservationId);

        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.setScene(new Scene(root));
        stage.setTitle("Number of Guests");
    }

    // Handle Next button: save check-in date and go to Check-out Date screen
    @FXML
    private void handleEnterCheckoutDate(ActionEvent event) throws IOException, SQLException {
        LocalDate checkinDate = checkinDatePicker.getValue();

        if (checkinDate == null) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Invalid Input");
            alert.setHeaderText(null);
            alert.setContentText("Please select a check-in date before proceeding.");
            alert.showAndWait();
            return;
        }
        // Update check-in date in the reservations table
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "UPDATE reservations SET checkin_date = ? WHERE reservation_id = ? AND guest_id = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, checkinDate.toString());  // Store as string yyyy-mm-dd
            ps.setString(2, reservationId);
            ps.setString(3, guestId);

            int updated = ps.executeUpdate();
            if (updated == 0) {
                System.out.println("Reservation not found or update failed.");
            }
        }

        // Load CheckOutDate screen and pass guestId and reservationId
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/hotelabc/view/CheckoutDate.fxml"));
        Parent root = loader.load();
        System.out.println("CheckinDateController guestId = " + guestId);
        System.out.println("CheckinDateController reservationId = " + reservationId);

        CheckoutDateController controller = loader.getController();
        controller.setGuestId(guestId);
        controller.setReservationId(reservationId);

        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.setScene(new Scene(root));
        stage.setTitle("Check-out Date");
    }
}
