package com.hotelabc.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.stage.Stage;

import java.io.IOException;

public class AdminDashboardController {

    @FXML
    private Label welcomeLabel;

    @FXML
    private Button confirmReservationBtn;

    @FXML
    private Button guestManagementBtn;

    @FXML
    private Button roomManagementBtn;

    @FXML
    private Button reservationManagementBtn;

    @FXML
    private Button logoutBtn;

    @FXML
    public void initialize() {
        confirmReservationBtn.setOnAction(e -> navigateTo("/com/hotelabc/view/ConfirmReservation.fxml"));
        guestManagementBtn.setOnAction(e -> navigateTo("/com/hotelabc/view/AdminGuestManagement.fxml"));
        roomManagementBtn.setOnAction(e -> navigateTo("/com/hotelabc/view/AdminRoomManagement.fxml"));
        reservationManagementBtn.setOnAction(e -> navigateTo("/com/hotelabc/view/AdminReservationManagement.fxml"));
        logoutBtn.setOnAction(e -> navigateTo("/com/hotelabc/view/KioskMainScreen.fxml"));
    }

    private void navigateTo(String fxmlPath) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent root = loader.load();
            Stage stage = (Stage) confirmReservationBtn.getScene().getWindow();
            stage.setScene(new Scene(root));
        } catch (IOException ex) {
            ex.printStackTrace();
            // Optionally, show an alert dialog here to notify user of the failure.
        }
    }
}
