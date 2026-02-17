package org.example.sablonpractic.controller;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import org.example.sablonpractic.domain.Item;
import org.example.sablonpractic.domain.Status;
import org.example.sablonpractic.service.Service;
import org.example.sablonpractic.utils.events.EntityChangeEvent;
import org.example.sablonpractic.utils.observer.Observer;
import org.example.sablonpractic.utils.paging.Page;
import org.example.sablonpractic.utils.paging.Pageable;

import java.time.LocalDate;

/**
 * Controller for the client view.
 * Demonstrates: TableView with Pagination, Slider, ComboBox, DatePicker,
 * ContextMenu, and concurrency with Platform.runLater().
 */
public class ClientController implements Observer<EntityChangeEvent<Item>> {

    // ===== TABLE =====
    @FXML
    private TableView<Item> tableView;
    @FXML
    private TableColumn<Item, Integer> idColumn;
    @FXML
    private TableColumn<Item, String> nameColumn;
    @FXML
    private TableColumn<Item, Double> priceColumn;
    @FXML
    private TableColumn<Item, Status> statusColumn;
    @FXML
    private TableColumn<Item, String> dateColumn;

    // ===== PAGINATION =====
    @FXML
    private Pagination pagination;
    private static final int PAGE_SIZE = 10;

    // ===== FILTERS =====
    @FXML
    private Slider priceSlider;
    @FXML
    private ComboBox<Status> statusCombo;
    @FXML
    private DatePicker datePicker;
    @FXML
    private Button filterButton;

    // ===== LOADING OVERLAY =====
    @FXML
    private Label loadingLabel;

    private Service service;
    private String userId;
    private ObservableList<Item> modelItems = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        // Setup table columns
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        priceColumn.setCellValueFactory(new PropertyValueFactory<>("price"));
        statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
        dateColumn.setCellValueFactory(new PropertyValueFactory<>("createdDate"));

        tableView.setItems(modelItems);

        // Setup ComboBox with Status enum values
        statusCombo.setItems(FXCollections.observableArrayList(Status.values()));
        statusCombo.getItems().add(0, null); // Add "All" option as null
        statusCombo.setPromptText("All Statuses");

        // Setup Slider with tick marks
        priceSlider.setShowTickMarks(true);
        priceSlider.setShowTickLabels(true);
        priceSlider.setMajorTickUnit(100);
        priceSlider.setMin(0);
        priceSlider.setMax(1000);

        // Setup Context Menu on table rows
        setupContextMenu();

        // Setup Pagination
        setupPagination();
    }

    /**
     * Sets up context menu for right-click actions on table rows.
     */
    private void setupContextMenu() {
        tableView.setRowFactory(tv -> {
            TableRow<Item> row = new TableRow<>();

            ContextMenu contextMenu = new ContextMenu();

            MenuItem viewItem = new MenuItem("View Details");
            viewItem.setOnAction(event -> {
                Item item = row.getItem();
                if (item != null) {
                    showInfo("Item Details", item.toString());
                }
            });

            MenuItem deleteItem = new MenuItem("Delete");
            deleteItem.setOnAction(event -> {
                Item item = row.getItem();
                if (item != null) {
                    handleDelete(item);
                }
            });

            MenuItem editItem = new MenuItem("Edit");
            editItem.setOnAction(event -> {
                Item item = row.getItem();
                if (item != null) {
                    showInfo("Edit", "Edit functionality - implement dialog here");
                }
            });

            contextMenu.getItems().addAll(viewItem, editItem, new SeparatorMenuItem(), deleteItem);

            // Only show menu for non-empty rows
            row.contextMenuProperty().bind(
                    javafx.beans.binding.Bindings.when(row.emptyProperty())
                            .then((ContextMenu) null)
                            .otherwise(contextMenu));

            return row;
        });
    }

    /**
     * Sets up pagination control linked to SQL paging.
     */
    private void setupPagination() {
        pagination.setPageFactory(pageIndex -> {
            loadPage(pageIndex);
            return new Label(""); // PageFactory needs a return, content is in TableView
        });
    }

    /**
     * Loads a specific page of data using SQL LIMIT/OFFSET.
     * 
     * @param pageIndex The page index (0-based)
     */
    private void loadPage(int pageIndex) {
        if (service == null)
            return;

        Pageable pageable = new Pageable(pageIndex, PAGE_SIZE);
        Page<Item> page = service.getItemsPage(pageable);

        modelItems.setAll(page.getContent());

        // Update pagination page count
        int totalPages = page.getTotalPages(PAGE_SIZE);
        if (totalPages == 0)
            totalPages = 1;
        pagination.setPageCount(totalPages);
    }

    /**
     * Initializes the model after service is set.
     */
    public void initModel() {
        if (service == null)
            return;

        // Calculate total pages
        int totalCount = service.getItemCount();
        int totalPages = (int) Math.ceil((double) totalCount / PAGE_SIZE);
        if (totalPages == 0)
            totalPages = 1;

        pagination.setPageCount(totalPages);
        pagination.setCurrentPageIndex(0);
        loadPage(0);
    }

    /**
     * Sets the service and registers as observer.
     */
    public void setService(Service service) {
        this.service = service;
        service.addObserver(this);
        initModel();
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    /**
     * Observer update - refresh table when data changes.
     */
    @Override
    public void update(EntityChangeEvent<Item> event) {
        // Refresh current page when data changes
        Platform.runLater(() -> {
            loadPage(pagination.getCurrentPageIndex());
        });
    }

    /**
     * Handles filter button click.
     */
    @FXML
    private void handleFilter() {
        // Get filter values
        Double maxPrice = priceSlider.getValue();
        Status selectedStatus = statusCombo.getValue();
        LocalDate selectedDate = datePicker.getValue();

        System.out.println("Filtering - Max Price: " + maxPrice +
                ", Status: " + selectedStatus +
                ", Date: " + selectedDate);

        // TODO: Implement filtering in Service/Repository
        // For now, just reload the first page
        loadPage(0);
        showInfo("Filter Applied", "Filters: Price <= " + maxPrice +
                ", Status = " + selectedStatus + ", Date = " + selectedDate);
    }

    /**
     * Demonstrates concurrency - simulates a long-running task.
     */
    @FXML
    private void handleLongTask() {
        if (loadingLabel != null) {
            loadingLabel.setVisible(true);
        }

        new Thread(() -> {
            try {
                System.out.println("Starting long task on thread: " + Thread.currentThread().getName());

                // Simulate long operation (e.g., waiting for order, network call)
                Thread.sleep(2000);

                // Update UI on JavaFX Application Thread
                Platform.runLater(() -> {
                    if (loadingLabel != null) {
                        loadingLabel.setVisible(false);
                    }
                    showInfo("Task Complete", "Long-running task finished successfully!");
                    loadPage(pagination.getCurrentPageIndex()); // Refresh data
                });

            } catch (InterruptedException e) {
                Platform.runLater(() -> {
                    if (loadingLabel != null) {
                        loadingLabel.setVisible(false);
                    }
                    showError("Error", "Task was interrupted");
                });
            }
        }).start();
    }

    /**
     * Handles delete action from context menu.
     */
    private void handleDelete(Item item) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Delete");
        confirm.setHeaderText("Delete Item");
        confirm.setContentText("Are you sure you want to delete: " + item.getName() + "?");

        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                try {
                    service.deleteItem(item.getId());
                    showInfo("Deleted", "Item deleted successfully");
                } catch (Exception e) {
                    showError("Error", "Failed to delete: " + e.getMessage());
                }
            }
        });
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
