package com.hotelabc.controller;

import javafx.fxml.FXML;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.scene.Node;
import com.hotelabc.util.*;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

public class KioskMainScreenController {

    private static final Logger logger = Logger.getLogger(KioskMainScreenController.class.getName());

    @FXML
    private Button startNewBookingBtn;

    @FXML
    private Button manageReservationsBtn;

    @FXML
    private Button leaveFeedbackBtn;

    @FXML
    private void initialize() {
        // You can add initialization code here if needed
    }

    @FXML
    private void handleStartNewBooking(ActionEvent event) {
        try {
            logger.info("Guest started a new booking from kiosk.");

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/hotelabc/view/NumberOfGuests.fxml"));
            Scene bookingScene = new Scene(loader.load());

            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(bookingScene);
            stage.setTitle("Booking - Number of Guests");
            stage.show();

        } catch (IOException e) {
            logger.log(Level.SEVERE, "Failed to load NumberOfGuests scene", e);
        }
    }

    @FXML
    private void handleManageReservations(ActionEvent event) {
        try {
            String guestId = ReservationIdGenerator.generateGuestId();
            String reservationId = ReservationIdGenerator.generateReservationId();

            try (Connection conn = DatabaseConnection.getConnection()) {
                // Insert guest with generated guestId (other fields null/empty)
                String guestInsert = "INSERT INTO guests (guest_id) VALUES (?)";
                PreparedStatement guestStmt = conn.prepareStatement(guestInsert);
                guestStmt.setString(1, guestId);
                guestStmt.executeUpdate();

                // Insert reservation with generated reservationId and guestId, status 'IN_PROGRESS'
                String resInsert = "INSERT INTO reservations (reservation_id, guest_id, status) VALUES (?, ?, ?)";
                PreparedStatement resStmt = conn.prepareStatement(resInsert);
                resStmt.setString(1, reservationId);
                resStmt.setString(2, guestId);
                resStmt.setString(3, "IN_PROGRESS");
                resStmt.executeUpdate();

                // Load NumberOfGuests screen and pass IDs
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/hotelabc/view/Login.fxml"));
                Parent root = loader.load();

//                ConfirmReservationController controller = loader.getController();
//                controller.setGuestId(guestId);
//                controller.setReservationId(reservationId);

                Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
                stage.setScene(new Scene(root));
                stage.setTitle("Number of Guests");


            } catch (IOException e) {
                logger.log(Level.SEVERE, "Failed to load AdminLogin scene", e);
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        } finally {

        }
    }


    @FXML
    private void handleLeaveFeedback(ActionEvent event) {
        try {
            logger.info("Guest accessing feedback form from kiosk.");

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/hotelabc/view/KioskFeedback.fxml"));
            Scene feedbackScene = new Scene(loader.load());

            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(feedbackScene);
            stage.setTitle("Guest Feedback");
            stage.show();

        } catch (IOException e) {
            logger.log(Level.SEVERE, "Failed to load GuestFeedbackForm scene", e);
        }
    }
}



