package org.example.sablonpractic.utils;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.example.sablonpractic.MainApplication;

import java.io.IOException;

/**
 * Utility class for managing scenes and windows.
 * Simplifies scene switching and creating new Stage windows.
 */
public class SceneManager {

    private static FXMLLoader lastLoader;

    /**
     * Switches the scene on an existing stage.
     * 
     * @param stage    The stage to switch scene on
     * @param fxmlPath Path to FXML file (relative to resources, e.g.,
     *                 "views/login-view.fxml")
     * @return The FXMLLoader used (to access the controller)
     */
    public static FXMLLoader switchScene(Stage stage, String fxmlPath) {
        try {
            FXMLLoader loader = new FXMLLoader(MainApplication.class.getResource(fxmlPath));
            Parent root = loader.load();

            Scene scene = new Scene(root);
            stage.setScene(scene);

            lastLoader = loader;
            return loader;

        } catch (IOException e) {
            throw new RuntimeException("Error loading FXML: " + fxmlPath, e);
        }
    }

    /**
     * Opens a new window (Stage) with the specified FXML.
     * 
     * @param fxmlPath Path to FXML file
     * @param title    Window title
     * @return The FXMLLoader used (to access the controller)
     */
    public static FXMLLoader openNewWindow(String fxmlPath, String title) {
        return openNewWindow(fxmlPath, title, 800, 600);
    }

    /**
     * Opens a new window with specified dimensions.
     * 
     * @param fxmlPath Path to FXML file
     * @param title    Window title
     * @param width    Window width
     * @param height   Window height
     * @return The FXMLLoader used (to access the controller)
     */
    public static FXMLLoader openNewWindow(String fxmlPath, String title, int width, int height) {
        try {
            FXMLLoader loader = new FXMLLoader(MainApplication.class.getResource(fxmlPath));
            Parent root = loader.load();

            Stage stage = new Stage();
            stage.setTitle(title);
            stage.setScene(new Scene(root, width, height));
            stage.show();

            lastLoader = loader;
            return loader;

        } catch (IOException e) {
            throw new RuntimeException("Error loading FXML: " + fxmlPath, e);
        }
    }

    /**
     * Opens a modal dialog window.
     * 
     * @param fxmlPath   Path to FXML file
     * @param title      Window title
     * @param ownerStage The parent stage
     * @return The FXMLLoader used
     */
    public static FXMLLoader openModalWindow(String fxmlPath, String title, Stage ownerStage) {
        try {
            FXMLLoader loader = new FXMLLoader(MainApplication.class.getResource(fxmlPath));
            Parent root = loader.load();

            Stage stage = new Stage();
            stage.setTitle(title);
            stage.setScene(new Scene(root));
            stage.initModality(Modality.WINDOW_MODAL);
            stage.initOwner(ownerStage);
            stage.showAndWait();

            lastLoader = loader;
            return loader;

        } catch (IOException e) {
            throw new RuntimeException("Error loading FXML: " + fxmlPath, e);
        }
    }

    /**
     * Gets the controller from the last loaded FXML.
     * 
     * @param <T> The controller type
     * @return The controller instance
     */
    @SuppressWarnings("unchecked")
    public static <T> T getLastController() {
        return lastLoader != null ? lastLoader.getController() : null;
    }

    /**
     * Closes the stage containing the given node.
     * 
     * @param stage The stage to close
     */
    public static void closeWindow(Stage stage) {
        if (stage != null) {
            stage.close();
        }
    }
}
