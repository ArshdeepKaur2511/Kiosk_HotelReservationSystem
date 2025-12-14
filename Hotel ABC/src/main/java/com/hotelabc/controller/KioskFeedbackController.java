package com.hotelabc.controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.event.ActionEvent;
import javafx.stage.Stage;
import javafx.scene.Scene;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;

import java.sql.*;

public class KioskFeedbackController {

    @FXML
    private TextField phoneNumberField;

    @FXML
    private TextField reservationIdField;

    @FXML
    private ComboBox<Integer> ratingComboBox;

    @FXML
    private TextArea commentsArea;

    @FXML
    private Label messageLabel;

    @FXML
    private Button backToMainBtn;

    @FXML
    private Button submitFeedbackBtn;

    private Connection connection;

    @FXML
    public void initialize() {
        // Populate rating choices 1–5
        ratingComboBox.getItems().addAll(1, 2, 3, 4, 5);

        // Initialize DB connection
        try {
            connection = DriverManager.getConnection("jdbc:mysql://localhost:3306/hotelabc", "root", "");
        } catch (SQLException e) {
            e.printStackTrace();
            messageLabel.setText("Database connection failed!");
        }
    }

    @FXML
    private void handleSubmitFeedback(ActionEvent event) {
        System.out.println("Submit button clicked");
        messageLabel.setText("");
        try {
            String phoneNumber = phoneNumberField.getText().trim();
            String reservationIdText = reservationIdField.getText().trim();
            Integer rating = ratingComboBox.getValue();
            String comments = commentsArea.getText().trim();

            if (phoneNumber.isEmpty() || rating == null || comments.isEmpty()) {
                messageLabel.setText("Please fill in phone, rating, and comments.");
                return;
            }

            // guestId as String now
            String guestId = getGuestIdByPhone(phoneNumber);
            if (guestId == null) {
                messageLabel.setText("No guest found with that phone number.");
                return;
            }

            Integer reservationId = reservationIdText.isEmpty() ? null : Integer.parseInt(reservationIdText);

            String sql = "INSERT INTO feedback (guest_id, reservation_id, rating, comments) VALUES (?, ?, ?, ?)";
            try (PreparedStatement stmt = connection.prepareStatement(sql)) {
                stmt.setString(1, guestId); // guest_id is String

                if (reservationId != null) {
                    stmt.setInt(2, reservationId);
                } else {
                    stmt.setNull(2, Types.INTEGER);
                }
                stmt.setInt(3, rating);
                stmt.setString(4, comments);

                int rows = stmt.executeUpdate();
                System.out.println("Rows inserted: " + rows);

                if (rows > 0) {
                    messageLabel.setText("Thank you for your feedback!");
                    clearForm();
                } else {
                    messageLabel.setText("Failed to save feedback.");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            messageLabel.setText("Error saving feedback.");
        } catch (NumberFormatException e) {
            messageLabel.setText("Reservation ID must be a number.");
        } catch (Exception e) {
            e.printStackTrace();
            messageLabel.setText("Unexpected error: " + e.getMessage());
        }
    }

    // Now returns String guest_id instead of int
    private String getGuestIdByPhone(String phone) throws SQLException {
        String sql = "SELECT guest_id FROM guests WHERE phone = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, phone);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getString("guest_id"); // Use getString here!
            }
        }
        return null; // not found
    }

    private void clearForm() {
        phoneNumberField.clear();
        reservationIdField.clear();
        ratingComboBox.setValue(null);
        commentsArea.clear();
    }

    @FXML
    private void handleBackToMain(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/hotelabc/view/KioskMainScreen.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) backToMainBtn.getScene().getWindow();
            stage.setScene(new Scene(root));
        } catch (Exception e) {
            e.printStackTrace();
            messageLabel.setText("Error loading main screen.");
        }
    }
}
