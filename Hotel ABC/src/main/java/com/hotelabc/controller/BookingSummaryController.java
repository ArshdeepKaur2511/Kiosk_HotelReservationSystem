package com.hotelabc.controller;

import com.hotelabc.util.DatabaseConnection;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.TextArea;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;



import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.LinkedHashMap;
import java.util.Map;

public class BookingSummaryController {

    @FXML
    private Label confirmGuestNameLabel;

    @FXML
    private TextArea confirmRoomTypeTextArea;

    @FXML
    private Label confirmCheckinLabel;

    @FXML
    private Label confirmCheckoutLabel;

    @FXML
    private Label confirmGuestsLabel;

    @FXML
    private Label confirmTotalLabel;

    @FXML
    private Label messageLabel;

    @FXML
    private Button confirmBookingBtn;

    @FXML
    private Button backBtn;

    // Tax & totals
    @FXML
    private Label taxLabel;

    @FXML
    private Label totalLabel;

    private String guestId;
    private String reservationId;

    // For calculation
    private static final double TAX_RATE = 0.13; // 13%

    public void setGuestAndReservationId(String guestId, String reservationId) {
        this.guestId = guestId;
        this.reservationId = reservationId;
        loadSummaryData();
    }

    public void setGuestId(String guestId) {
        this.guestId = guestId;
    }

    public void setReservationId(String reservationId) {
        this.reservationId = reservationId;
    }


    private void loadSummaryData() {
        try (Connection conn = DatabaseConnection.getConnection()) {

            // 1️⃣ Get Guest info
            String guestSql = "SELECT name FROM guests WHERE guest_id = ?";
            try (PreparedStatement stmt = conn.prepareStatement(guestSql)) {
                stmt.setString(1, guestId);
                ResultSet rs = stmt.executeQuery();
                if (rs.next()) {
                    confirmGuestNameLabel.setText(rs.getString("name") );

                }
            }

            // 2️⃣ Get Reservation info (dates & guests)
            LocalDate checkinDate = null;
            LocalDate checkoutDate = null;
            int numberOfGuests = 0;

            String reservationSql = "SELECT checkin_date, checkout_date, number_of_guests " +
                    "FROM reservations WHERE reservation_id = ? AND guest_id = ?";
            try (PreparedStatement stmt = conn.prepareStatement(reservationSql)) {
                stmt.setString(1, reservationId);
                stmt.setString(2, guestId);
                ResultSet rs = stmt.executeQuery();
                if (rs.next()) {
                    checkinDate = rs.getDate("checkin_date").toLocalDate();
                    checkoutDate = rs.getDate("checkout_date").toLocalDate();
                    numberOfGuests = rs.getInt("number_of_guests");

                    confirmCheckinLabel.setText(checkinDate.toString());
                    confirmCheckoutLabel.setText(checkoutDate.toString());
                    confirmGuestsLabel.setText(String.valueOf(numberOfGuests));
                }
            }

            // 3️⃣ Get Room details & prices
            String roomsSql = "SELECT r.room_type, COUNT(*) AS quantity, r.price " +
                    "FROM reservation_rooms rr " +
                    "JOIN rooms r ON rr.room_id = r.room_id " +
                    "WHERE rr.reservation_id = ? " +
                    "GROUP BY r.room_type, r.price";
            Map<String, RoomSelection> roomSummary = new LinkedHashMap<>();

            try (PreparedStatement stmt = conn.prepareStatement(roomsSql)) {
                stmt.setString(1, reservationId);
                ResultSet rs = stmt.executeQuery();
                while (rs.next()) {
                    String type = rs.getString("room_type");
                    int quantity = rs.getInt("quantity");
                    double price = rs.getDouble("price");
                    roomSummary.put(type, new RoomSelection(type, quantity, price));
                }
            }

            // Build room type label text
            StringBuilder roomTypesText = new StringBuilder();
            double subtotal = 0.0;
            long nights = ChronoUnit.DAYS.between(checkinDate, checkoutDate);

            for (RoomSelection room : roomSummary.values()) {
                double roomCost = room.pricePerNight * room.quantity * nights;
                String line = room.type + " x " + room.quantity + " @ " + room.pricePerNight + "/night\n";
                System.out.print(line); // debug
                roomTypesText.append(line);
                subtotal += roomCost;
            }


            confirmRoomTypeTextArea.setText(roomTypesText.toString().trim());
           // confirmTotalLabel.setText(String.format("%.2f", subtotal));

            // 4️⃣ Tax & grand total
            double tax = subtotal * TAX_RATE;
            double total = subtotal + tax;
            taxLabel.setText(String.format("%.2f", tax));
            confirmTotalLabel.setText(String.format("%.2f", total));

        } catch (SQLException e) {
            e.printStackTrace();
            Alert alert = new Alert(AlertType.ERROR, "Error loading booking summary.");
            alert.showAndWait();
        }
    }

    // Helper class for storing room info
    private static class RoomSelection {
        String type;
        int quantity;
        double pricePerNight;

        RoomSelection(String type, int quantity, double pricePerNight) {
            this.type = type;
            this.quantity = quantity;
            this.pricePerNight = pricePerNight;
        }
    }


    @FXML
    private void goToGuestInfo(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/hotelabc/view/GuestInfo.fxml"));
            Parent root = loader.load();

            GuestInfoController controller = loader.getController();
            controller.setGuestId(guestId);
            controller.setReservationId(reservationId);

            Stage stage = (Stage) backBtn.getScene().getWindow();
            stage.setScene(new Scene(root));
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }
    @FXML
    private void goToThankYouPage(javafx.event.ActionEvent event) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            // Update room statuses to BOOKED
            String updateRoomStatusSql =
                    "UPDATE rooms SET status = 'BOOKED' WHERE room_id IN (" +
                            "SELECT room_id FROM reservation_rooms WHERE reservation_id = ?)";

            try (PreparedStatement ps = conn.prepareStatement(updateRoomStatusSql)) {
                ps.setString(1, reservationId);
                int updatedRows = ps.executeUpdate();
                System.out.println("Rooms updated to BOOKED: " + updatedRows);
            }

            // Proceed to Thank You page
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/hotelabc/view/ThankYouForBooking.fxml"));
            Parent root = loader.load();

            ThankYouForBookingController controller = loader.getController();
            controller.setIds(guestId, reservationId);

            Stage stage = (Stage) confirmBookingBtn.getScene().getWindow();
            stage.setScene(new Scene(root));

        } catch (SQLException | IOException ex) {
            ex.printStackTrace();
            // Optionally alert the user about the failure
            Alert alert = new Alert(Alert.AlertType.ERROR, "Error confirming booking. Please try again.");
            alert.showAndWait();
        }
    }

}


