package com.hotelabc.controller;

import com.hotelabc.util.DatabaseConnection;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.stage.Stage;
import java.sql.ResultSet;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.*;
import java.util.Map;

public class SelectRoomsController {

    @FXML
    private Spinner<Integer> spinnerSingleRoom;

    @FXML
    private Spinner<Integer> spinnerDoubleRoom;

    @FXML
    private Spinner<Integer> spinnerDeluxeRoom;

    @FXML
    private Spinner<Integer> spinnerPentHouse;

    @FXML
    private Label estimatePriceLabel;

    @FXML
    private Button checkoutBtn;

    @FXML
    private Button enterDetailsBtn;

    // These IDs should be passed/set when booking starts (e.g. from KioskMainScreenController)
    private String guestId;
    private String reservationId;

    // Room prices (could also come from DB)
    private static final int PRICE_SINGLE = 100;
    private static final int PRICE_DOUBLE = 180;
    private static final int PRICE_DELUXE = 250;
    private static final int PRICE_PENTHOUSE = 400;

    public void initialize() {
        // Initialize spinners with 0 to 5 rooms selectable
        spinnerSingleRoom.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 10, 0));
        spinnerDoubleRoom.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 10, 0));
        spinnerDeluxeRoom.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 10, 0));
        spinnerPentHouse.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 10, 0));

        // Add listeners to update price on spinner changes
        spinnerSingleRoom.valueProperty().addListener((obs, oldVal, newVal) -> updateEstimatePrice());
        spinnerDoubleRoom.valueProperty().addListener((obs, oldVal, newVal) -> updateEstimatePrice());
        spinnerDeluxeRoom.valueProperty().addListener((obs, oldVal, newVal) -> updateEstimatePrice());
        spinnerPentHouse.valueProperty().addListener((obs, oldVal, newVal) -> updateEstimatePrice());
    }

    private void updateEstimatePrice() {
        int totalPrice = spinnerSingleRoom.getValue() * PRICE_SINGLE
                + spinnerDoubleRoom.getValue() * PRICE_DOUBLE
                + spinnerDeluxeRoom.getValue() * PRICE_DELUXE
                + spinnerPentHouse.getValue() * PRICE_PENTHOUSE;

        estimatePriceLabel.setText("Estimated Price: $" + totalPrice);
    }

    @FXML
    private void handleBackToCheckoutDate(ActionEvent event) throws IOException {
        // Load checkout date scene
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/hotelabc/view/CheckoutDate.fxml"));
        Scene scene = new Scene(loader.load());
        Stage stage = (Stage) checkoutBtn.getScene().getWindow();
        stage.setScene(scene);
    }

    @FXML
    private void handleEnterDetails(ActionEvent event) {
        int totalRooms = spinnerSingleRoom.getValue() + spinnerDoubleRoom.getValue() + spinnerDeluxeRoom.getValue() + spinnerPentHouse.getValue();
        if (totalRooms == 0) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Room Selection");
            alert.setHeaderText(null);
            alert.setContentText("Please select at least one room.");
            alert.showAndWait();
            return;
        }
        Map<String, Integer> requestedRooms = new HashMap<>();
        requestedRooms.put("SINGLE", spinnerSingleRoom.getValue());
        requestedRooms.put("DOUBLE", spinnerDoubleRoom.getValue());
        requestedRooms.put("DELUXE", spinnerDeluxeRoom.getValue());
        requestedRooms.put("PENTHOUSE", spinnerPentHouse.getValue());

        try (Connection conn = DatabaseConnection.getConnection()) {
            boolean success = assignRoomsToReservation(conn, reservationId, requestedRooms);
            if (!success) {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Room Selection Error");
                alert.setHeaderText(null);
                alert.setContentText("Sorry, there was a problem saving your room selections. Please try again.");
                alert.showAndWait();
                return;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Database Error");
            alert.setHeaderText(null);
            alert.setContentText("Failed to save room selections. Please try again.");
            alert.showAndWait();
            return;
        }

        // Navigate to next screen (guest info)
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/hotelabc/view/GuestInfo.fxml"));
            Scene scene = new Scene(loader.load());
            Stage stage = (Stage) enterDetailsBtn.getScene().getWindow();

            GuestInfoController controller = loader.getController();
            controller.setGuestId(guestId);
            controller.setReservationId(reservationId);
            stage.setScene(scene);
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            // Optionally show alert here
        }
    }



    // Setters to receive guestId and reservationId from previous controller

    public void setGuestId(String guestId) {
        this.guestId = guestId;
    }

    public void setReservationId(String reservationId) {
        this.reservationId = reservationId;
    }

    public boolean assignRoomsToReservation(Connection conn, String reservationId, Map<String, Integer> requestedRooms) throws SQLException {
        // First, clear any existing room assignments for this reservation
        String deleteSql = "DELETE FROM reservation_rooms WHERE reservation_id = ?";
        try (PreparedStatement deletePs = conn.prepareStatement(deleteSql)) {
            deletePs.setString(1, reservationId);
            deletePs.executeUpdate();
        }

        // Prepare SQL statements for selecting available rooms, inserting assignments, and updating status
        String selectRoomsSql = "SELECT room_id FROM rooms WHERE room_type = ? AND status = 'AVAILABLE' LIMIT ?";
        String insertReservationRoomSql = "INSERT INTO reservation_rooms (reservation_id, room_id, room_type, quantity) VALUES (?, ?, ?, ?)";
        String updateRoomStatusSql = "UPDATE rooms SET status = 'BOOKED' WHERE room_id = ?";

        for (Map.Entry<String, Integer> entry : requestedRooms.entrySet()) {
            String roomType = entry.getKey();
            int quantity = entry.getValue();

            if (quantity <= 0) continue; // skip if none requested

            // Step 1: Find available rooms for this room type
            List<String> availableRoomIds = new ArrayList<>();
            try (PreparedStatement selectPs = conn.prepareStatement(selectRoomsSql)) {
                selectPs.setString(1, roomType);
                selectPs.setInt(2, quantity);

                ResultSet rs = selectPs.executeQuery();
                while (rs.next()) {
                    availableRoomIds.add(rs.getString("room_id"));
                }
            }

            // Step 2: Check if enough rooms are available
            if (availableRoomIds.size() < quantity) {
                // Not enough rooms available, rollback or throw error
                return false;
            }

            // Step 3: Assign rooms (insert into reservation_rooms and update rooms status)
            try (PreparedStatement insertPs = conn.prepareStatement(insertReservationRoomSql);
                 PreparedStatement updatePs = conn.prepareStatement(updateRoomStatusSql)) {

                for (String roomId : availableRoomIds) {
                    // Insert reservation_room
                    insertPs.setString(1, reservationId);
                    insertPs.setString(2, roomId);
                    insertPs.setString(3, roomType);
                    insertPs.setInt(4, quantity);

                    insertPs.addBatch();

                    // Update room status
                    updatePs.setString(1, roomId);
                    updatePs.addBatch();
                }

                insertPs.executeBatch();
                updatePs.executeBatch();
            }
        }
        return true; // success
    }

}
