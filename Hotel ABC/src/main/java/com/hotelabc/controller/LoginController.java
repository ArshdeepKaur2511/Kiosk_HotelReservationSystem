package com.hotelabc.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import javafx.event.ActionEvent;
import javafx.scene.Node;

import java.sql.*;
import java.io.IOException;
import java.util.logging.*;

public class LoginController {

    private static final Logger logger = Logger.getLogger(LoginController.class.getName());

    // Database connection parameters
    private static final String DB_URL = "jdbc:mysql://localhost:3306/hotelabc";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = ""; // Change if you have a password

    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Button loginBtn;

    @FXML
    private Label messageLabel;

    // Initialize logger with file handler and rotation
    static {
        try {
            FileHandler fileHandler = new FileHandler("system_logs.%g.log", 1024 * 1024, 10, true);
            fileHandler.setFormatter(new SimpleFormatter());
            logger.addHandler(fileHandler);
            logger.setLevel(Level.ALL);
        } catch (IOException e) {
            System.err.println("Failed to initialize logger: " + e.getMessage());
        }
    }

    @FXML
    private void handleLogin(ActionEvent event) {
        String username = usernameField.getText().trim();
        String password = passwordField.getText();

        if (username.isEmpty() || password.isEmpty()) {
            showAlert(Alert.AlertType.ERROR, "Login Error", "Please enter both username and password.");
            logger.warning("Login attempt with empty username or password.");
            return;
        }

        try {
            if (authenticateAdmin(username, password)) {
                logger.info("Admin logged in successfully: " + username);
               // messageLabel.setText("Login successful. Redirecting...");

                // Load Admin Dashboard scene
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/hotelabc/view/AdminDashboard.fxml"));
                Scene adminScene = new Scene(loader.load());

                // Get current stage from event source
                Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
                stage.setScene(adminScene);
                stage.setTitle("Admin Dashboard - Hotel ABC");
                stage.show();
            } else {
                showAlert(Alert.AlertType.ERROR, "Login Failed", "Invalid username or password.");
                logger.warning("Failed login attempt for username: " + username);
            }
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Exception during login process", e);
            showAlert(Alert.AlertType.ERROR, "Error", "An error occurred during login. Please try again.");
        }
    }

    private boolean authenticateAdmin(String username, String password) throws SQLException {
        logger.info("Authenticating user: " + username);
        String query = "SELECT * FROM admins WHERE username = ? AND password_hash = ?";

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setString(1, username);
            stmt.setString(2, password);

            try (ResultSet rs = stmt.executeQuery()) {
                boolean userExists = rs.next();
                logger.info("User exists: " + userExists);
                return userExists;
            }
        }
    }


    private void showAlert(Alert.AlertType alertType, String title, String message) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
