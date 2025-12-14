package com.hotelabc.controller;

import com.hotelabc.util.DatabaseConnection;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ConfirmReservationController {

    @FXML
    private TextField reservationIdField;

    @FXML
    private TextField guestNameField;

    @FXML
    private TextField guestPhoneField;

    @FXML
    private TextField guestEmailField;

    @FXML
    private TextField guestAddressField;

    @FXML
    private TextField provinceField;

    @FXML
    private TextField countryField;

    @FXML
    private TextField postalCodeField;

    @FXML
    private Button backToDashboardBtn;

    @FXML
    private Button clearBtn;

    @FXML
    private Button bookBtn;

    private String guestId;
    // To hold guestId fetched from reservationId
    private String reservationId;

    @FXML
    public void initialize() {
        // When reservationId changes or Enter pressed, fetch guest info:
        reservationIdField.setOnAction(e -> fetchGuestInfoByReservationId());

        // Also, fetch guest info when focus lost or button pressed (optional)
        // You can add a button or detect focus lost event as needed.

        backToDashboardBtn.setOnAction(e -> goBackToDashboard());
        clearBtn.setOnAction(e -> clearForm());
        bookBtn.setOnAction(e -> bookGuestDetails());
    }

    public void setGuestId(String guestId) {
        this.guestId = guestId;
    }

    public void setReservationId(String reservationId) {
        this.reservationId = reservationId;
    }

    private void fetchGuestInfoByReservationId() {
        String reservationId = reservationIdField.getText().trim();
        if (reservationId.isEmpty()) {
            showAlert(Alert.AlertType.ERROR, "Please enter a reservation ID.");
            return;
        }

        try (Connection conn = DatabaseConnection.getConnection()) {
            // Get guest_id from reservations table
            String sql = "SELECT guest_id FROM reservations WHERE reservation_id = ?";
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, reservationId);
                ResultSet rs = stmt.executeQuery();

                if (rs.next()) {
                    guestId = rs.getString("guest_id");
                    // Now get guest name and phone from guests table
                    loadGuestBasicInfo(conn, guestId);
                } else {
                    showAlert(Alert.AlertType.ERROR, "No reservation found with the given ID.");
                    clearGuestBasicInfo();
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Database error while fetching reservation info.");
        }
    }

    private void loadGuestBasicInfo(Connection conn, String guestId) throws SQLException {
        String sql = "SELECT name, phone FROM guests WHERE guest_id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, guestId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                guestNameField.setText(rs.getString("name"));
                guestPhoneField.setText(rs.getString("phone"));
            } else {
                // No guest found with this ID
                clearGuestBasicInfo();
            }
        }
    }

    private void clearGuestBasicInfo() {
        guestNameField.clear();
        guestPhoneField.clear();
    }

    private void clearForm() {
        reservationIdField.clear();
        guestNameField.clear();
        guestPhoneField.clear();
        guestEmailField.clear();
        guestAddressField.clear();
        provinceField.clear();
        countryField.clear();
        postalCodeField.clear();
        guestId = null;
    }

    private void bookGuestDetails() {
        if (guestId == null) {
            showAlert(Alert.AlertType.ERROR, "Please enter a valid reservation ID and load guest info first.");
            return;
        }

        // Validate required fields (name and phone already fetched)
        String email = guestEmailField.getText().trim();
        String address = guestAddressField.getText().trim();
        String province = provinceField.getText().trim();
        String country = countryField.getText().trim();
        String postalCode = postalCodeField.getText().trim();

        // You can add more validations here if needed

        try (Connection conn = DatabaseConnection.getConnection()) {
            // Update the guests table with the additional info
            String sql = "UPDATE guests SET email = ?, address = ?, province = ?, country = ?, postal_code = ? WHERE guest_id = ?";
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, email);
                stmt.setString(2, address);
                stmt.setString(3, province);
                stmt.setString(4, country);
                stmt.setString(5, postalCode);
                stmt.setString(6, guestId);

                int rowsUpdated = stmt.executeUpdate();
                if (rowsUpdated == 0) {
                    showAlert(Alert.AlertType.ERROR, "Failed to update guest details. Please check the reservation ID.");
                    return;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Database error while saving guest details.");
            return;
        }

        // On success, navigate to BillSummaryPage, passing guestId and reservationId
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/hotelabc/view/BillSummary.fxml"));
            Parent root = loader.load();

            BillSummaryController controller = loader.getController();
            controller.setGuestId(guestId);
            controller.setReservationId(reservationIdField.getText().trim());
            controller.setGuestAndReservationId(guestId, reservationIdField.getText().trim());

            Stage stage = (Stage) bookBtn.getScene().getWindow();
            stage.setScene(new Scene(root));
        } catch (IOException ex) {
            ex.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Error loading Bill Summary page.");
        }
    }

    private void goBackToDashboard() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/hotelabc/view/AdminDashboard.fxml"));
            Parent root = loader.load();

            Stage stage = (Stage) backToDashboardBtn.getScene().getWindow();
            stage.setScene(new Scene(root));
        } catch (IOException ex) {
            ex.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Error loading Admin Dashboard.");
        }
    }

    private void showAlert(Alert.AlertType type, String msg) {
        Alert alert = new Alert(type);
        alert.setTitle(type == Alert.AlertType.ERROR ? "Error" : "Information");
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}
