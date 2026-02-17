package org.example.sablonpractic.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import org.example.sablonpractic.domain.Item;
import org.example.sablonpractic.domain.Status;
import org.example.sablonpractic.domain.exceptions.ValidationException;
import org.example.sablonpractic.service.Service;
import org.example.sablonpractic.utils.events.EntityChangeEvent;
import org.example.sablonpractic.utils.observer.Observer;

import java.time.LocalDateTime;

/**
 * Controller for the admin view.
 * Demonstrates TabPane layout and CRUD operations.
 */
public class AdminController implements Observer<EntityChangeEvent<Item>> {

    // ===== TAB 1: Items Management =====
    @FXML
    private TableView<Item> itemsTable;
    @FXML
    private TableColumn<Item, Integer> idColumn;
    @FXML
    private TableColumn<Item, String> nameColumn;
    @FXML
    private TableColumn<Item, Double> priceColumn;
    @FXML
    private TableColumn<Item, Status> statusColumn;

    // ===== Form Fields =====
    @FXML
    private TextField nameField;
    @FXML
    private TextField priceField;
    @FXML
    private ComboBox<Status> statusComboBox;

    // ===== Overlay =====
    @FXML
    private Label overlayLabel;

    private Service service;
    private ObservableList<Item> modelItems = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        // Setup table columns
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        priceColumn.setCellValueFactory(new PropertyValueFactory<>("price"));
        statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));

        itemsTable.setItems(modelItems);

        // Setup status combo box
        statusComboBox.setItems(FXCollections.observableArrayList(Status.values()));
        statusComboBox.setValue(Status.PENDING);

        // Load selected item into form on table selection
        itemsTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                loadItemIntoForm(newVal);
            }
        });
    }

    /**
     * Loads an item's data into the form fields.
     */
    private void loadItemIntoForm(Item item) {
        nameField.setText(item.getName());
        priceField.setText(String.valueOf(item.getPrice()));
        statusComboBox.setValue(item.getStatus());
    }

    /**
     * Clears the form fields.
     */
    @FXML
    private void handleClear() {
        nameField.clear();
        priceField.clear();
        statusComboBox.setValue(Status.PENDING);
        itemsTable.getSelectionModel().clearSelection();
    }

    /**
     * Adds a new item.
     */
    @FXML
    private void handleAdd() {
        try {
            Item item = createItemFromForm();
            service.addItem(item);
            showInfo("Success", "Item added successfully");
            handleClear();
        } catch (ValidationException e) {
            showError("Validation Error", e.getMessage());
        } catch (NumberFormatException e) {
            showError("Input Error", "Price must be a valid number");
        } catch (Exception e) {
            showError("Error", e.getMessage());
        }
    }

    /**
     * Updates the selected item.
     */
    @FXML
    private void handleUpdate() {
        Item selected = itemsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("Selection Required", "Please select an item to update");
            return;
        }

        try {
            Item updated = createItemFromForm();
            updated.setId(selected.getId());
            updated.setCreatedDate(selected.getCreatedDate());

            service.updateItem(updated);
            showInfo("Success", "Item updated successfully");
            handleClear();
        } catch (ValidationException e) {
            showError("Validation Error", e.getMessage());
        } catch (NumberFormatException e) {
            showError("Input Error", "Price must be a valid number");
        } catch (Exception e) {
            showError("Error", e.getMessage());
        }
    }

    /**
     * Deletes the selected item.
     */
    @FXML
    private void handleDelete() {
        Item selected = itemsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("Selection Required", "Please select an item to delete");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Delete");
        confirm.setHeaderText("Delete Item");
        confirm.setContentText("Are you sure you want to delete: " + selected.getName() + "?");

        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                try {
                    service.deleteItem(selected.getId());
                    showInfo("Success", "Item deleted successfully");
                    handleClear();
                } catch (Exception e) {
                    showError("Error", e.getMessage());
                }
            }
        });
    }

    /**
     * Creates an Item from form field values.
     */
    private Item createItemFromForm() {
        String name = nameField.getText().trim();
        double price = Double.parseDouble(priceField.getText().trim());
        Status status = statusComboBox.getValue();

        return new Item(null, name, price, status, LocalDateTime.now());
    }

    /**
     * Refreshes the table data.
     */
    private void refreshTable() {
        modelItems.setAll(service.getAllItems());
    }

    /**
     * Shows/hides the overlay (loading indicator demo).
     */
    @FXML
    private void toggleOverlay() {
        if (overlayLabel != null) {
            overlayLabel.setVisible(!overlayLabel.isVisible());
        }
    }

    public void setService(Service service) {
        this.service = service;
        service.addObserver(this);
        refreshTable();
    }

    @Override
    public void update(EntityChangeEvent<Item> event) {
        javafx.application.Platform.runLater(this::refreshTable);
    }

    private void showInfo(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
