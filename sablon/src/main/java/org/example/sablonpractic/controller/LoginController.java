package org.example.sablonpractic.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.example.sablonpractic.service.Service;
import org.example.sablonpractic.utils.SceneManager;

/**
 * Controller for the login view.
 * Simulates authentication and navigates to client/admin views.
 */
public class LoginController {

    @FXML
    private TextField userIdField;

    @FXML
    private Button loginButton;

    @FXML
    private Button adminButton;

    private Service service;

    @FXML
    public void initialize() {
        // Any initialization logic
    }

    /**
     * Sets the service reference.
     * 
     * @param service The application service
     */
    public void setService(Service service) {
        this.service = service;
    }

    /**
     * Handles login button click - opens client view.
     */
    @FXML
    private void handleLogin() {
        String userId = userIdField.getText().trim();

        if (userId.isEmpty()) {
            showAlert("Error", "Please enter a user ID");
            return;
        }

        // Simulate authentication (adapt for real validation)
        System.out.println("User logged in with ID: " + userId);

        // Open client view
        var loader = SceneManager.openNewWindow("views/client-view.fxml", "Client - " + userId, 1000, 700);
        ClientController controller = loader.getController();
        controller.setService(service);
        controller.setUserId(userId);

        // Close login window
        Stage stage = (Stage) loginButton.getScene().getWindow();
        stage.close();
    }

    /**
     * Handles admin button click - opens admin view.
     */
    @FXML
    private void handleAdminLogin() {
        var loader = SceneManager.openNewWindow("views/admin-view.fxml", "Admin Panel", 900, 600);
        AdminController controller = loader.getController();
        controller.setService(service);

        // Optionally close login window
        // Stage stage = (Stage) adminButton.getScene().getWindow();
        // stage.close();
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
