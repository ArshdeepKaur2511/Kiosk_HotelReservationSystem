package com.hotelabc.controller;

import com.hotelabc.util.DatabaseConnection;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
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

public class CheckoutDateController {

    @FXML
    private DatePicker checkoutDatePicker;

    @FXML
    private Button checkinDateBtn;

    @FXML
    private Button selectRoomsBtn;

    // These should be passed/set when user starts booking
    private String guestId;
    private String reservationId;

    // Method to set guestId and reservationId (call this after loading the controller)
    // Setters for guestId and reservationId
    public void setGuestId(String guestId) {
        this.guestId = guestId;
    }

    public void setReservationId(String reservationId) {
        this.reservationId = reservationId;
    }

    @FXML
    private void initialize() {
        // Any initialization code here
    }

    @FXML
    void onBackToCheckinDate(ActionEvent event) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/hotelabc/view/CheckinDate.fxml"));
        Scene scene = new Scene(loader.load());
        Stage stage = (Stage) checkinDateBtn.getScene().getWindow();

        // Pass IDs back to CheckinDateController
        CheckinDateController controller = loader.getController();
        controller.setGuestId(guestId);
        controller.setReservationId(reservationId);

        stage.setScene(scene);
        stage.show();
    }

    @FXML
    void onSelectRooms(ActionEvent event) throws IOException {
        LocalDate checkoutDate = checkoutDatePicker.getValue();

        if (checkoutDate == null) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Input Required");
            alert.setHeaderText(null);
            alert.setContentText("Please select a check-out date before proceeding.");
            alert.showAndWait();
            return;
        }
        System.out.println("Updating checkout date for guestId=" + guestId + ", reservationId=" + reservationId);

        // Update the checkout date in DB
        if (!updateCheckoutDateInDB(checkoutDate)) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Database Error");
            alert.setHeaderText(null);
            alert.setContentText("Failed to update check-out date. Please try again.");
            alert.showAndWait();
            return;
        }

        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/hotelabc/view/SelectRooms.fxml"));
        Scene scene = new Scene(loader.load());
        Stage stage = (Stage) selectRoomsBtn.getScene().getWindow();

        // Pass booking IDs to next controller
        SelectRoomsController controller = loader.getController();
        controller.setGuestId(guestId);
        controller.setReservationId(reservationId);

        stage.setScene(scene);
        stage.show();
    }

    private boolean updateCheckoutDateInDB(LocalDate checkoutDate) {
        String sql = "UPDATE reservations SET checkout_date = ? WHERE guest_id = ? AND reservation_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, checkoutDate.toString());
            stmt.setString(2, guestId);
            stmt.setString(3, reservationId);

            int rows = stmt.executeUpdate();
            return rows > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            // You should also log this exception with your logger
            return false;
        }
    }
}
