package com.hotelabc.controller;

import com.hotelabc.util.DatabaseConnection;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.LinkedHashMap;
import java.util.Map;

public class BillSummaryController {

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
    private Label confirmEstimatedTotalLabel;

    @FXML
    private Label messageLabel;

    @FXML
    private Button confirmBookingBtn;

    @FXML
    private Button backBtn;

    @FXML
    private Label taxLabel;

    @FXML
    private Label totalLabel;

    @FXML
    private Label confirmTaxLabel;

    @FXML
    private Label confirmTotalLabel;

    @FXML
    private TextField discountField;

    private String guestId;
    private String reservationId;

    private static final double TAX_RATE = 0.13; // 13%

    private double subtotal = 0.0; // keep subtotal to recalc after discount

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
    @FXML
    private void initialize() {
        // Listen for Enter key press on discountField to apply discount
        discountField.setOnAction(event -> {
            String discountText = discountField.getText();
            handleDiscountChange(discountText);
        });
    }

    private void loadSummaryData() {
        try (Connection conn = DatabaseConnection.getConnection()) {

            // Get Guest info
            String guestSql = "SELECT name, phone FROM guests WHERE guest_id = ?";
            try (PreparedStatement stmt = conn.prepareStatement(guestSql)) {
                stmt.setString(1, guestId);
                ResultSet rs = stmt.executeQuery();
                if (rs.next()) {
                    confirmGuestNameLabel.setText(rs.getString("name") + " (" + rs.getString("phone") + ")");
                }
            }

            // Get Reservation info (dates & guests)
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

            // Get Room details & prices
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
            long nights = ChronoUnit.DAYS.between(checkinDate, checkoutDate);

            subtotal = 0.0;
            for (RoomSelection room : roomSummary.values()) {
                double roomCost = room.pricePerNight * room.quantity * nights;
                roomTypesText.append(room.type)
                        .append(" x ").append(room.quantity)
                        .append(" @ ").append(room.pricePerNight).append("/night\n");
                subtotal += roomCost;
            }

            confirmRoomTypeTextArea.setText(roomTypesText.toString().trim());
            confirmEstimatedTotalLabel.setText(String.format("%.2f", subtotal));

            // Initial tax & total with no discount
            updateTotals(0.0);

            // Listen for discount field text changes to recalc totals
            discountField.textProperty().addListener((obs, oldVal, newVal) -> {
                handleDiscountChange(newVal);
            });

        } catch (SQLException e) {
            e.printStackTrace();
            Alert alert = new Alert(Alert.AlertType.ERROR, "Error loading bill summary.");
            alert.showAndWait();
        }
    }

    private void handleDiscountChange(String newVal) {
        double discount = 0.0;
        if (newVal != null && !newVal.isEmpty()) {
            try {
                discount = Double.parseDouble(newVal);
                if (discount < 0 || discount > 100) {
                    discountField.setText("Discount must be between 0 and 100.");
                    return;
                }
                discountField.setText(newVal);
            } catch (NumberFormatException e) {
                discountField.setText("Invalid discount value.");
                return;
            }
        }
        updateTotals(discount);
    }

    private void updateTotals(double discountPercent) {
        double discountAmount = subtotal * (discountPercent / 100.0);
        double discountedSubtotal = subtotal - discountAmount;
        double tax = discountedSubtotal * TAX_RATE;
        double total = discountedSubtotal + tax;

        confirmEstimatedTotalLabel.setText(String.format("%.2f", discountedSubtotal));
        confirmTaxLabel.setText(String.format("%.2f", tax));
        confirmTotalLabel.setText(String.format("%.2f", total));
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
    private void backToConfirmReservation(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/hotelabc/view/ConfirmReservation.fxml"));
            Parent root = loader.load();

            ConfirmReservationController controller = loader.getController();
            controller.setGuestId(guestId);
            controller.setReservationId(reservationId);

            Stage stage = (Stage) backBtn.getScene().getWindow();
            stage.setScene(new Scene(root));
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }

    @FXML
    private void confirmBooking(ActionEvent event) {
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
            Alert alert = new Alert(Alert.AlertType.ERROR, "Error confirming booking. Please try again.");
            alert.showAndWait();
        }
    }
}
