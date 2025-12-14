package com.hotelabc.controller;

import com.hotelabc.util.DatabaseConnection;
import com.hotelabc.util.ReservationIdGenerator;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.stage.Stage;
import javafx.scene.Node;
import javafx.event.ActionEvent;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

public class NumberOfGuestsController {

    private static final Logger logger = Logger.getLogger(NumberOfGuestsController.class.getName());

    @FXML
    private Spinner<Integer> numberOfGuestsSpinner;

    @FXML
    private Button backToMainBtn;

    @FXML
    private Button checkinDateBtn;

    // You must set these before showing this scene
    private String guestId;
    private String reservationId;

    // Setter for guestId - call this before loading the scene
    public void setGuestId(String guestId) {
        this.guestId = guestId;
    }

    // Setter for reservationId - call this before loading the scene
    public void setReservationId(String reservationId) {
        this.reservationId = reservationId;
    }

    @FXML
    private void initialize() {
        // Initialize spinner with min=1, max=10, initial=1
        SpinnerValueFactory<Integer> valueFactory =
                new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 10, 1);
        numberOfGuestsSpinner.setValueFactory(valueFactory);
    }

    @FXML
    private void handleBackToMain(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/hotelabc/view/KioskMainScreen.fxml"));
            Scene mainScene = new Scene(loader.load());

            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(mainScene);
            stage.setTitle("Hotel ABC Kiosk");
            stage.show();

        } catch (IOException e) {
            logger.log(Level.SEVERE, "Failed to load KioskMainScreen.fxml", e);
        }
    }

    @FXML
    private void handleCheckinDateButton(ActionEvent event) {
        // Validate spinner value
        int numGuests = numberOfGuestsSpinner.getValue();
        if (guestId == null) {
            guestId = ReservationIdGenerator.generateGuestId();
        }
        if (reservationId == null) {
            reservationId = ReservationIdGenerator.generateReservationId();
        }



        try (Connection conn = DatabaseConnection.getConnection()) {
            String guestSql = "INSERT INTO guests (guest_id) VALUES (?)";
            PreparedStatement guestPs = conn.prepareStatement(guestSql);
            guestPs.setString(1, guestId);
            guestPs.executeUpdate();

            String sql = "INSERT INTO reservations (reservation_id, guest_id, number_of_guests) VALUES (?, ?, ?)";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, reservationId);
            ps.setString(2, guestId);
            ps.setInt(3, numGuests);
            ps.executeUpdate();

            // Then load CheckInDate screen (pass guestId and reservationId as well)
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/hotelabc/view/CheckinDate.fxml"));
            Parent root = loader.load();

            CheckinDateController controller = loader.getController();
            controller.setGuestId(guestId);
            controller.setReservationId(reservationId);

            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Check-in Date");

        } catch (SQLException | IOException e) {
            e.printStackTrace();
            // Alert or log
        }
    }

}

