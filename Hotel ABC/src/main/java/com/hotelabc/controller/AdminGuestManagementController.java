package com.hotelabc.controller;

import com.hotelabc.util.DatabaseConnection;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.value.ObservableValue;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.TextFieldTableCell;
import javafx.stage.Stage;
import javafx.util.Callback;
import javafx.util.converter.DefaultStringConverter;

import java.io.IOException;
import java.sql.*;

public class AdminGuestManagementController {

    @FXML
    private TextField searchField;

    @FXML
    private Button searchBtn;

    @FXML
    private Button clearBtn;

    @FXML
    private TableView<Guest> tableView;

    @FXML
    private TableColumn<Guest, String> colGuestId;

    @FXML
    private TableColumn<Guest, String> colName;

    @FXML
    private TableColumn<Guest, String> colPhone;

    @FXML
    private TableColumn<Guest, String> colEmail;

    @FXML
    private TableColumn<Guest, String> colAddress;

    @FXML
    private TableColumn<Guest, Void> colActions;

    @FXML
    private Button backToDashboardBtn;

    private final ObservableList<Guest> guestList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        // Set up table columns

        colGuestId.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getGuestId()));
        colName.setCellValueFactory(data -> data.getValue().nameProperty());
        colPhone.setCellValueFactory(data -> data.getValue().phoneProperty());
        colEmail.setCellValueFactory(data -> data.getValue().emailProperty());
        colAddress.setCellValueFactory(data -> data.getValue().addressProperty());

        // Make editable columns editable
        tableView.setEditable(true);
        colName.setCellFactory(TextFieldTableCell.forTableColumn());
        colPhone.setCellFactory(TextFieldTableCell.forTableColumn());
        colEmail.setCellFactory(TextFieldTableCell.forTableColumn());
        colAddress.setCellFactory(TextFieldTableCell.forTableColumn());

        // Add listeners to save changes on edit commit
        colName.setOnEditCommit(event -> {
            Guest guest = event.getRowValue();
            String newName = event.getNewValue();
            guest.setName(newName);
            updateGuestField(guest.getGuestId(), "name", newName);
        });
        colPhone.setOnEditCommit(event -> {
            Guest guest = event.getRowValue();
            String newPhone = event.getNewValue();
            guest.setPhone(newPhone);
            updateGuestField(guest.getGuestId(), "phone", newPhone);
        });
        colEmail.setOnEditCommit(event -> {
            Guest guest = event.getRowValue();
            String newEmail = event.getNewValue();
            guest.setEmail(newEmail);
            updateGuestField(guest.getGuestId(), "email", newEmail);
        });
        colAddress.setOnEditCommit(event -> {
            Guest guest = event.getRowValue();
            String newAddress = event.getNewValue();
            guest.setAddress(newAddress);
            updateGuestField(guest.getGuestId(), "address", newAddress);
        });

        // Setup actions column with buttons
        addDeleteButtonsToTable();

        // Initially load all guests
        loadGuests("");
    }

    private void addDeleteButtonsToTable() {
        colActions.setCellFactory(col -> new TableCell<>() {
            private final Button deleteBtn = new Button("Delete");

            {
                deleteBtn.setOnAction(event -> {
                    Guest guest = getTableView().getItems().get(getIndex());
                    deleteGuest(guest);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    setGraphic(deleteBtn);
                }
            }
        });
    }

    private void loadGuests(String filter) {
        guestList.clear();

        String sql = "SELECT guest_id, name, phone, email, address FROM guests";

        if (filter != null && !filter.trim().isEmpty()) {
            sql += " WHERE LOWER(name) LIKE ? OR phone LIKE ?";
        }

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            if (filter != null && !filter.trim().isEmpty()) {
                String likeFilter = "%" + filter.toLowerCase() + "%";
                stmt.setString(1, likeFilter);
                stmt.setString(2, likeFilter);
            }

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Guest guest = new Guest(
                        rs.getString("guest_id"),
                        rs.getString("name"),
                        rs.getString("phone"),
                        rs.getString("email"),
                        rs.getString("address")
                );
                guestList.add(guest);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Database Error", "Failed to load guests.");
        }

        tableView.setItems(guestList);
    }

    private void updateGuestField(String guestId, String fieldName, String newValue) {
        String sql = "UPDATE guests SET " + fieldName + " = ? WHERE guest_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, newValue);
            stmt.setString(2, guestId);
            int rowsUpdated = stmt.executeUpdate();
            if (rowsUpdated == 0) {
                showAlert(Alert.AlertType.ERROR, "Update Failed", "No guest found with ID: " + guestId);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Database Error", "Failed to update guest.");
        }
    }

    private void deleteGuest(Guest guest) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Delete");
        confirm.setHeaderText(null);
        confirm.setContentText("Are you sure you want to delete guest: " + guest.getName() + "?");

        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                String sql = "DELETE FROM guests WHERE guest_id = ?";

                try (Connection conn = DatabaseConnection.getConnection();
                     PreparedStatement stmt = conn.prepareStatement(sql)) {
                    stmt.setString(1, guest.getGuestId());
                    int rowsDeleted = stmt.executeUpdate();
                    if (rowsDeleted > 0) {
                        guestList.remove(guest);
                    } else {
                        showAlert(Alert.AlertType.ERROR, "Delete Failed", "Failed to delete guest.");
                    }
                } catch (SQLException e) {
                    e.printStackTrace();
                    showAlert(Alert.AlertType.ERROR, "Database Error", "Failed to delete guest.");
                }
            }
        });
    }

    @FXML
    private void onSearchClicked(ActionEvent event) {
        String filter = searchField.getText();
        loadGuests(filter);
    }

    @FXML
    private void onClearClicked(ActionEvent event) {
        searchField.clear();
        loadGuests("");
    }

    @FXML
    private void onBackToDashboardClicked(ActionEvent event) {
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
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }


    // Inner class representing a Guest, with JavaFX properties for table binding
    public static class Guest {
        private final String guestId;
        private final SimpleStringProperty name;
        private final SimpleStringProperty phone;
        private final SimpleStringProperty email;
        private final SimpleStringProperty address;

        public Guest(String guestId, String name, String phone, String email, String address) {
            this.guestId = guestId;
            this.name = new SimpleStringProperty(name);
            this.phone = new SimpleStringProperty(phone);
            this.email = new SimpleStringProperty(email);
            this.address = new SimpleStringProperty(address);
        }

        public String getGuestId() {
            return guestId;
        }

        public String getName() {
            return name.get();
        }

        public SimpleStringProperty nameProperty() {
            return name;
        }

        public void setName(String name) {
            this.name.set(name);
        }

        public String getPhone() {
            return phone.get();
        }

        public SimpleStringProperty phoneProperty() {
            return phone;
        }

        public void setPhone(String phone) {
            this.phone.set(phone);
        }

        public String getEmail() {
            return email.get();
        }

        public SimpleStringProperty emailProperty() {
            return email;
        }

        public void setEmail(String email) {
            this.email.set(email);
        }

        public String getAddress() {
            return address.get();
        }

        public SimpleStringProperty addressProperty() {
            return address;
        }

        public void setAddress(String address) {
            this.address.set(address);
        }
    }
}
