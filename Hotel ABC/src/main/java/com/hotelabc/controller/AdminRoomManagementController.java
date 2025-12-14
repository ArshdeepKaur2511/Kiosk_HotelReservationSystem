package com.hotelabc.controller;

import com.hotelabc.util.DatabaseConnection;
import javafx.beans.property.*;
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
import javafx.util.converter.DoubleStringConverter;
import javafx.util.converter.IntegerStringConverter;
import javafx.scene.layout.GridPane;


import java.io.IOException;
import java.sql.*;
import java.util.Optional;

public class AdminRoomManagementController {

    @FXML
    private ComboBox<String> typeFilterComboBox;

    @FXML
    private ComboBox<String> statusFilterComboBox;

    @FXML
    private Button filterBtn;

    @FXML
    private TableView<Room> tableView;

    @FXML
    private TableColumn<Room, String> colRoomId;

    @FXML
    private TableColumn<Room, String> colRoomType;

    @FXML
    private TableColumn<Room, Integer> colBeds;

    @FXML
    private TableColumn<Room, Double> colPrice;

    @FXML
    private TableColumn<Room, String> colStatus;

    @FXML
    private TableColumn<Room, Void> colActions;

    @FXML
    private Button addNewRoomBtn;

    @FXML
    private Button backToDashboardBtn;

    private final ObservableList<Room> roomsList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        // Populate filters - adjust these to your actual types/statuses in DB
        typeFilterComboBox.getItems().addAll("ALL", "Single", "Double", "PentHouse", "Deluxe");
        typeFilterComboBox.setValue("ALL");

        statusFilterComboBox.getItems().addAll("ALL", "AVAILABLE", "BOOKED", "MAINTENANCE");
        statusFilterComboBox.setValue("ALL");

        // Setup TableView columns
        colRoomId.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getRoomId()));
        colRoomType.setCellValueFactory(data -> data.getValue().roomTypeProperty());
        colBeds.setCellValueFactory(data -> data.getValue().bedsProperty().asObject());
        colPrice.setCellValueFactory(data -> data.getValue().priceProperty().asObject());
        colStatus.setCellValueFactory(data -> data.getValue().statusProperty());

        // Make table editable except for RoomId
        tableView.setEditable(true);
        colRoomType.setCellFactory(TextFieldTableCell.forTableColumn());
        colBeds.setCellFactory(TextFieldTableCell.forTableColumn(new IntegerStringConverter()));
        colPrice.setCellFactory(TextFieldTableCell.forTableColumn(new DoubleStringConverter()));
        colStatus.setCellFactory(TextFieldTableCell.forTableColumn());

        // Add listeners for edit commit to update DB
        colRoomType.setOnEditCommit(event -> {
            Room room = event.getRowValue();
            String newType = event.getNewValue();
            room.setRoomType(newType);
            updateRoomField(room.getRoomId(), "room_type", newType);
        });

        colBeds.setOnEditCommit(event -> {
            Room room = event.getRowValue();
            Integer newBeds = event.getNewValue();
            if (newBeds != null && newBeds > 0) {
                room.setBeds(newBeds);
                updateRoomField(room.getRoomId(), "number_of_beds", newBeds);
            } else {
                showAlert(Alert.AlertType.ERROR, "Invalid Beds", "Number of beds must be positive.");
                tableView.refresh();
            }
        });

        colPrice.setOnEditCommit(event -> {
            Room room = event.getRowValue();
            Double newPrice = event.getNewValue();
            if (newPrice != null && newPrice >= 0) {
                room.setPrice(newPrice);
                updateRoomField(room.getRoomId(), "price", newPrice);
            } else {
                showAlert(Alert.AlertType.ERROR, "Invalid Price", "Price must be non-negative.");
                tableView.refresh();
            }
        });

        colStatus.setOnEditCommit(event -> {
            Room room = event.getRowValue();
            String newStatus = event.getNewValue().toUpperCase();
            // Optional: validate status against known list
            if (statusFilterComboBox.getItems().contains(newStatus)) {
                room.setStatus(newStatus);
                updateRoomField(room.getRoomId(), "status", newStatus);
            } else {
                showAlert(Alert.AlertType.ERROR, "Invalid Status", "Status must be one of: " + statusFilterComboBox.getItems());
                tableView.refresh();
            }
        });

        // Add actions buttons (Modify not needed since inline editing, just Delete)
        addActionButtonsToTable();

        // Load initial data
        loadRooms("ALL", "ALL");

        filterBtn.setOnAction(this::onFilterClicked);
        addNewRoomBtn.setOnAction(this::onAddNewRoomClicked);
        backToDashboardBtn.setOnAction(this::onBackToDashboardClicked);
    }

    private void addActionButtonsToTable() {
        colActions.setCellFactory(col -> new TableCell<>() {
            private final Button deleteBtn = new Button("Delete");

            {
                deleteBtn.setOnAction(event -> {
                    Room room = getTableView().getItems().get(getIndex());
                    deleteRoom(room);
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

    private void loadRooms(String typeFilter, String statusFilter) {
        roomsList.clear();

        StringBuilder sql = new StringBuilder("SELECT * FROM rooms ");
        boolean hasWhere = false;

        if (!"ALL".equalsIgnoreCase(typeFilter)) {
            sql.append("WHERE room_type = ?");
            hasWhere = true;
        }

        if (!"ALL".equalsIgnoreCase(statusFilter)) {
            if (hasWhere) sql.append(" AND ");
            else {
                sql.append("WHERE ");
                hasWhere = true;
            }
            sql.append("status = ?");
        }

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql.toString())) {

            int paramIndex = 1;
            if (!"ALL".equalsIgnoreCase(typeFilter)) {
                stmt.setString(paramIndex++, typeFilter);
            }
            if (!"ALL".equalsIgnoreCase(statusFilter)) {
                stmt.setString(paramIndex, statusFilter);
            }

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Room room = new Room(
                        rs.getString("room_id"),
                        rs.getString("room_type"),
                        rs.getInt("number_of_beds"),
                        rs.getDouble("price"),
                        rs.getString("status")
                );
                roomsList.add(room);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Database Error", "Failed to load rooms.");
        }

        tableView.setItems(roomsList);
    }

    private void updateRoomField(String roomId, String fieldName, Object newValue) {
        String sql = "UPDATE rooms SET " + fieldName + " = ? WHERE room_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            if (newValue instanceof String) {
                stmt.setString(1, (String) newValue);
            } else if (newValue instanceof Integer) {
                stmt.setInt(1, (Integer) newValue);
            } else if (newValue instanceof Double) {
                stmt.setDouble(1, (Double) newValue);
            } else {
                stmt.setObject(1, newValue);
            }
            stmt.setString(2, roomId);

            int updated = stmt.executeUpdate();
            if (updated == 0) {
                showAlert(Alert.AlertType.ERROR, "Update Failed", "No room found with ID: " + roomId);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Database Error", "Failed to update room.");
        }
    }

    private void deleteRoom(Room room) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Delete");
        confirm.setHeaderText(null);
        confirm.setContentText("Are you sure you want to delete room: " + room.getRoomId() + "?");

        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            String sql = "DELETE FROM rooms WHERE room_id = ?";

            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, room.getRoomId());
                int deleted = stmt.executeUpdate();
                if (deleted > 0) {
                    roomsList.remove(room);
                } else {
                    showAlert(Alert.AlertType.ERROR, "Delete Failed", "Failed to delete room.");
                }
            } catch (SQLException e) {
                e.printStackTrace();
                showAlert(Alert.AlertType.ERROR, "Database Error", "Failed to delete room.");
            }
        }
    }

    private void onAddNewRoomClicked(ActionEvent event) {
        // Show dialog first with empty/default values
        showAddRoomDialog();
    }

    private void showAddRoomDialog() {
        Dialog<Room> dialog = new Dialog<>();
        dialog.setTitle("Add New Room");
        dialog.setHeaderText("Enter new room details");

        Label roomIdLabel = new Label("Room ID:");
        TextField roomIdField = new TextField();

        Label typeLabel = new Label("Room Type:");
        ComboBox<String> typeComboBox = new ComboBox<>();
        typeComboBox.getItems().addAll("Single", "Double", "Penthouse", "Deluxe");
        typeComboBox.setValue("Single");

        Label bedsLabel = new Label("Beds:");
        TextField bedsField = new TextField();

        Label priceLabel = new Label("Price:");
        TextField priceField = new TextField();

        Label statusLabel = new Label("Status:");
        ComboBox<String> statusComboBox = new ComboBox<>();
        statusComboBox.getItems().addAll("AVAILABLE", "BOOKED", "MAINTENANCE");
        statusComboBox.setValue("AVAILABLE");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.add(roomIdLabel, 0, 0);
        grid.add(roomIdField, 1, 0);
        grid.add(typeLabel, 0, 1);
        grid.add(typeComboBox, 1, 1);
        grid.add(bedsLabel, 0, 2);
        grid.add(bedsField, 1, 2);
        grid.add(priceLabel, 0, 3);
        grid.add(priceField, 1, 3);
        grid.add(statusLabel, 0, 4);
        grid.add(statusComboBox, 1, 4);

        dialog.getDialogPane().setContent(grid);

        ButtonType saveBtnType = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveBtnType, ButtonType.CANCEL);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == saveBtnType) {
                try {
                    String roomIdStr = roomIdField.getText().trim();
                    String type = typeComboBox.getValue();
                    int beds = Integer.parseInt(bedsField.getText().trim());
                    double price = Double.parseDouble(priceField.getText().trim());
                    String status = statusComboBox.getValue();

                    if (roomIdStr.isEmpty()) {
                        showAlert(Alert.AlertType.ERROR, "Invalid Input", "Room ID cannot be empty.");
                        return null;
                    }
                    if (beds <= 0) {
                        showAlert(Alert.AlertType.ERROR, "Invalid Input", "Number of beds must be positive.");
                        return null;
                    }
                    if (price < 0) {
                        showAlert(Alert.AlertType.ERROR, "Invalid Input", "Price must be non-negative.");
                        return null;
                    }

                    // You may want to validate that roomId is a number or a valid string depending on your DB schema
                    // Here assuming roomId is a String, so no parseInt needed
                    return new Room(roomIdStr, type, beds, price, status);

                } catch (NumberFormatException e) {
                    showAlert(Alert.AlertType.ERROR, "Invalid Input", "Please enter valid numbers for beds and price.");
                    return null;
                }
            }
            return null;
        });

        Optional<Room> result = dialog.showAndWait();

        result.ifPresent(room -> {
            // Insert new room to DB first
            if (insertNewRoomToDB(room)) {
                // If insert successful, add to UI list
                roomsList.add(room);
                tableView.scrollTo(room);
                tableView.getSelectionModel().select(room);
            }
        });
    }

    private boolean insertNewRoomToDB(Room room) {
        String insertSql = "INSERT INTO rooms (room_id, room_type, number_of_beds, price, status) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(insertSql)) {

            stmt.setString(1, room.getRoomId());
            stmt.setString(2, room.getRoomType());
            stmt.setInt(3, room.getBeds());
            stmt.setDouble(4, room.getPrice());
            stmt.setString(5, room.getStatus());

            int affectedRows = stmt.executeUpdate();
            if (affectedRows == 0) {
                showAlert(Alert.AlertType.ERROR, "Insert Failed", "Failed to add new room.");
                return false;
            }
            return true;

        } catch (SQLException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Database Error", "Failed to add new room. Possible duplicate Room ID?");
            return false;
        }
    }

    @FXML
    private void onFilterClicked(ActionEvent event) {
        loadRooms(typeFilterComboBox.getValue(), statusFilterComboBox.getValue());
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

    // Room model class for TableView
    public static class Room {
        private final SimpleStringProperty roomId;
        private final SimpleStringProperty roomType;
        private final SimpleIntegerProperty beds;
        private final SimpleDoubleProperty price;
        private final SimpleStringProperty status;

        public Room(String roomId, String roomType, int beds, double price, String status) {
            this.roomId = new SimpleStringProperty(roomId);
            this.roomType = new SimpleStringProperty(roomType);
            this.beds = new SimpleIntegerProperty(beds);
            this.price = new SimpleDoubleProperty(price);
            this.status = new SimpleStringProperty(status);
        }

        public String getRoomId() {
            return roomId.get();
        }

        public void setRoomId(String roomId) {
            this.roomId.set(roomId);
        }

        public SimpleStringProperty roomIdProperty() {
            return roomId;
        }

        public String getRoomType() {
            return roomType.get();
        }

        public void setRoomType(String roomType) {
            this.roomType.set(roomType);
        }

        public SimpleStringProperty roomTypeProperty() {
            return roomType;
        }

        public int getBeds() {
            return beds.get();
        }

        public void setBeds(int beds) {
            this.beds.set(beds);
        }

        public void setRoomId(int roomId) {
            this.roomId.set(String.valueOf(roomId));
        }

        public SimpleIntegerProperty bedsProperty() {
            return beds;
        }

        public double getPrice() {
            return price.get();
        }

        public void setPrice(double price) {
            this.price.set(price);
        }

        public SimpleDoubleProperty priceProperty() {
            return price;
        }

        public String getStatus() {
            return status.get();
        }

        public void setStatus(String status) {
            this.status.set(status);
        }

        public SimpleStringProperty statusProperty() {
            return status;
        }
    }
}
