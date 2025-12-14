package com.hotelabc.controller;

import com.hotelabc.util.DatabaseConnection;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.TextFieldTableCell;
import javafx.stage.Stage;
import javafx.util.StringConverter;

import java.io.IOException;
import java.sql.*;

public class AdminReservationManagementController {

    @FXML
    private TextField searchField;
    @FXML
    private ComboBox<String> statusFilterComboBox;
    @FXML
    private Button filterBtn;
    @FXML
    private Button backToDashboardBtn;

    @FXML
    private TableView<Reservation> tableView;
    @FXML
    private TableColumn<Reservation, String> colReservationId;
    @FXML
    private TableColumn<Reservation, String> colGuestId;
    @FXML
    private TableColumn<Reservation, String> colRoomId;
    @FXML
    private TableColumn<Reservation, String> colCheckin;
    @FXML
    private TableColumn<Reservation, String> colCheckout;
    @FXML
    private TableColumn<Reservation, String> colNumberOfGuests;
    @FXML
    private TableColumn<Reservation, String> colStatus;
    @FXML
    private TableColumn<Reservation, Void> colActions;

    private final ObservableList<Reservation> reservationList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        // Configure table columns
        colReservationId.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getReservationId()));
        colGuestId.setCellValueFactory(data -> data.getValue().guestIdProperty());
        colRoomId.setCellValueFactory(data -> data.getValue().roomIdProperty());
        colCheckin.setCellValueFactory(data -> data.getValue().checkinProperty());
        colCheckout.setCellValueFactory(data -> data.getValue().checkoutProperty());
        colNumberOfGuests.setCellValueFactory(data -> data.getValue().numberOfGuestsProperty());
        colStatus.setCellValueFactory(data -> data.getValue().statusProperty());

        // Make editable columns editable
        tableView.setEditable(true);
        colGuestId.setCellFactory(TextFieldTableCell.forTableColumn());
        colRoomId.setCellFactory(TextFieldTableCell.forTableColumn());
        colCheckin.setCellFactory(TextFieldTableCell.forTableColumn());
        colCheckout.setCellFactory(TextFieldTableCell.forTableColumn());
        colNumberOfGuests.setCellFactory(TextFieldTableCell.forTableColumn());
        colStatus.setCellFactory(TextFieldTableCell.forTableColumn());

        // Save changes when edited
        colGuestId.setOnEditCommit(e -> updateReservationField(e.getRowValue(), "guest_id", e.getNewValue()));
        colRoomId.setOnEditCommit(e -> updateReservationField(e.getRowValue(), "room_id", e.getNewValue()));
        colCheckin.setOnEditCommit(e -> updateReservationField(e.getRowValue(), "checkin_date", e.getNewValue()));
        colCheckout.setOnEditCommit(e -> updateReservationField(e.getRowValue(), "checkout_date", e.getNewValue()));
        colNumberOfGuests.setOnEditCommit(e -> updateReservationField(e.getRowValue(), "number_of_guests", e.getNewValue()));
        colStatus.setOnEditCommit(e -> updateReservationField(e.getRowValue(), "status", e.getNewValue()));

        // Add delete buttons
        addDeleteButtonsToTable();

        // Populate status filter combo box
        statusFilterComboBox.getItems().addAll("All", "Booked", "Checked-in", "Checked-out", "Cancelled");
        statusFilterComboBox.getSelectionModel().selectFirst();

        // Load initial data
        loadReservations("", "All");
    }

    private void addDeleteButtonsToTable() {
        colActions.setCellFactory(col -> new TableCell<>() {
            private final Button deleteBtn = new Button("Delete");

            {
                deleteBtn.setOnAction(event -> {
                    Reservation res = getTableView().getItems().get(getIndex());
                    deleteReservation(res);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : deleteBtn);
            }
        });
    }

    private void loadReservations(String search, String statusFilter) {
        reservationList.clear();
        StringBuilder sql = new StringBuilder("SELECT reservation_id, guest_id, room_id, checkin_date, checkout_date, number_of_guests, status FROM reservations WHERE 1=1");

        if (search != null && !search.trim().isEmpty()) {
            sql.append(" AND (LOWER(guest_id) LIKE ? OR LOWER(reservation_id) LIKE ?)");
        }
        if (statusFilter != null && !"All".equalsIgnoreCase(statusFilter)) {
            sql.append(" AND LOWER(status) = ?");
        }

        System.out.println("SQL Query: " + sql);  // Debug print

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql.toString())) {

            int paramIndex = 1;
            if (search != null && !search.trim().isEmpty()) {
                String like = "%" + search.toLowerCase() + "%";
                stmt.setString(paramIndex++, like);
                stmt.setString(paramIndex++, like);
            }
            if (statusFilter != null && !"All".equalsIgnoreCase(statusFilter)) {
                stmt.setString(paramIndex++, statusFilter.toLowerCase());
            }

            System.out.println("Parameters set up to index: " + (paramIndex-1)); // Debug print

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                reservationList.add(new Reservation(
                        rs.getString("reservation_id"),
                        rs.getString("guest_id"),
                        rs.getString("room_id"),
                        rs.getString("checkin_date"),
                        rs.getString("checkout_date"),
                        rs.getString("number_of_guests"),
                        rs.getString("status")
                ));
            }

        } catch (SQLException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Database Error", "Failed to load reservations: " + e.getMessage());
        }

        tableView.setItems(reservationList);
    }


    private void updateReservationField(Reservation reservation, String fieldName, String newValue) {
        System.out.println("Updating reservation: " + reservation.getReservationId() + ", field: " + fieldName + ", newValue: " + newValue);
        String sql = "UPDATE reservations SET " + fieldName + " = ? WHERE reservation_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, newValue);
            stmt.setString(2, reservation.getReservationId());
            int affectedRows = stmt.executeUpdate();
            System.out.println("Rows affected: " + affectedRows);
            if (affectedRows > 0) {
                switch (fieldName) {
                    case "guest_id" -> reservation.setGuestId(newValue);
                    case "room_id" -> reservation.setRoomId(newValue);
                    case "checkin_date" -> reservation.setCheckin(newValue);
                    case "checkout_date" -> reservation.setCheckout(newValue);
                    case "number_of_guests" -> reservation.setNumberOfGuests(newValue);
                    case "status" -> reservation.setStatus(newValue);
                }
            } else {
                showAlert(Alert.AlertType.ERROR, "Update Failed", "No reservation found with ID: " + reservation.getReservationId());
            }
        } catch (SQLException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Database Error", "Failed to update reservation.");
        }
    }


    private void deleteReservation(Reservation res) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, "Delete reservation " + res.getReservationId() + "?", ButtonType.OK, ButtonType.CANCEL);
        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                try (Connection conn = DatabaseConnection.getConnection();
                     PreparedStatement stmt = conn.prepareStatement("DELETE FROM reservations WHERE reservation_id = ?")) {
                    stmt.setString(1, res.getReservationId());
                    if (stmt.executeUpdate() > 0) {
                        reservationList.remove(res);
                    } else {
                        showAlert(Alert.AlertType.ERROR, "Delete Failed", "No reservation deleted.");
                    }
                } catch (SQLException e) {
                    e.printStackTrace();
                    showAlert(Alert.AlertType.ERROR, "Database Error", "Failed to delete reservation.");
                }
            }
        });
    }

    @FXML
    private void onFilterClicked() {
        loadReservations(searchField.getText(), statusFilterComboBox.getValue());
    }

    @FXML
    private void onBackToDashboardClicked() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/hotelabc/view/AdminDashboard.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) backToDashboardBtn.getScene().getWindow();
            stage.setScene(new Scene(root));
        } catch (IOException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Navigation Error", "Failed to load Admin Dashboard.");
        }
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type, message, ButtonType.OK);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.showAndWait();
    }

    // Inner model class for Reservation
    public static class Reservation {
        private final String reservationId;
        private final SimpleStringProperty guestId;
        private final SimpleStringProperty roomId;
        private final SimpleStringProperty checkin;
        private final SimpleStringProperty checkout;
        private final SimpleStringProperty numberOfGuests;
        private final SimpleStringProperty status;

        public Reservation(String reservationId, String guestId, String roomId, String checkin, String checkout, String numberOfGuests, String status) {
            this.reservationId = reservationId;
            this.guestId = new SimpleStringProperty(guestId);
            this.roomId = new SimpleStringProperty(roomId);
            this.checkin = new SimpleStringProperty(checkin);
            this.checkout = new SimpleStringProperty(checkout);
            this.numberOfGuests = new SimpleStringProperty(numberOfGuests);
            this.status = new SimpleStringProperty(status);
        }

        public String getReservationId() { return reservationId; }
        public String getGuestId() { return guestId.get(); }
        public void setGuestId(String value) { guestId.set(value); }
        public SimpleStringProperty guestIdProperty() { return guestId; }

        public String getRoomId() { return roomId.get(); }
        public void setRoomId(String value) { roomId.set(value); }
        public SimpleStringProperty roomIdProperty() { return roomId; }

        public String getCheckin() { return checkin.get(); }
        public void setCheckin(String value) { checkin.set(value); }
        public SimpleStringProperty checkinProperty() { return checkin; }

        public String getCheckout() { return checkout.get(); }
        public void setCheckout(String value) { checkout.set(value); }
        public SimpleStringProperty checkoutProperty() { return checkout; }

        public String getNumberOfGuests() { return numberOfGuests.get(); }
        public void setNumberOfGuests(String value) { numberOfGuests.set(value); }
        public SimpleStringProperty numberOfGuestsProperty() { return numberOfGuests; }

        public String getStatus() { return status.get(); }
        public void setStatus(String value) { status.set(value); }
        public SimpleStringProperty statusProperty() { return status; }
    }
}
