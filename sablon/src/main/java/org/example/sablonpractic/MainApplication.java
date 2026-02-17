package org.example.sablonpractic;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.example.sablonpractic.controller.LoginController;
import org.example.sablonpractic.domain.validators.ItemValidator;
import org.example.sablonpractic.repository.ItemRepository;
import org.example.sablonpractic.service.Service;

import java.io.IOException;

/**
 * Main entry point for the application.
 * Initializes the database connection, services, and displays the login view.
 */
public class MainApplication extends Application {

    private static Service service;

    @Override
    public void start(Stage stage) throws IOException {
        // Initialize Repository and Service
        ItemRepository itemRepository = new ItemRepository(new ItemValidator());
        service = new Service(itemRepository);

        // Load login view
        FXMLLoader fxmlLoader = new FXMLLoader(MainApplication.class.getResource("views/login-view.fxml"));
        Parent root = fxmlLoader.load();

        // Set service in controller
        LoginController controller = fxmlLoader.getController();
        controller.setService(service);

        // Configure and show stage
        Scene scene = new Scene(root, 400, 300);
        stage.setTitle("Ultimate MAP Skeleton - Login");
        stage.setScene(scene);
        stage.show();
    }

    /**
     * Gets the shared service instance.
     * 
     * @return The application service
     */
    public static Service getService() {
        return service;
    }

    public static void main(String[] args) {
        launch(args);
    }
}
