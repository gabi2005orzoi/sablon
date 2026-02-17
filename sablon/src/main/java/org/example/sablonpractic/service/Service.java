package org.example.sablonpractic.service;

import org.example.sablonpractic.domain.Item;
import org.example.sablonpractic.domain.exceptions.ServiceException;
import org.example.sablonpractic.repository.ItemRepository;
import org.example.sablonpractic.utils.events.ChangeEventType;
import org.example.sablonpractic.utils.events.EntityChangeEvent;
import org.example.sablonpractic.utils.observer.Observable;
import org.example.sablonpractic.utils.observer.Observer;
import org.example.sablonpractic.utils.paging.Page;
import org.example.sablonpractic.utils.paging.Pageable;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Service layer implementing business logic and observer notifications.
 * Adapt for your specific domain entities.
 */
public class Service implements Observable<EntityChangeEvent<Item>> {

    private final ItemRepository itemRepository;
    private final List<Observer<EntityChangeEvent<Item>>> observers = new ArrayList<>();

    public Service(ItemRepository itemRepository) {
        this.itemRepository = itemRepository;
    }

    // ===========================================
    // OBSERVER PATTERN IMPLEMENTATION
    // ===========================================

    @Override
    public void addObserver(Observer<EntityChangeEvent<Item>> observer) {
        observers.add(observer);
    }

    @Override
    public void removeObserver(Observer<EntityChangeEvent<Item>> observer) {
        observers.remove(observer);
    }

    @Override
    public void notifyObservers(EntityChangeEvent<Item> event) {
        observers.forEach(observer -> observer.update(event));
    }

    // ===========================================
    // CRUD OPERATIONS
    // ===========================================

    /**
     * Returns all items (unpaginated).
     */
    public List<Item> getAllItems() {
        List<Item> items = new ArrayList<>();
        itemRepository.findAll().forEach(items::add);
        return items;
    }

    /**
     * Returns a page of items using SQL pagination.
     * 
     * @param pageable Page request with number and size
     * @return Page containing items and total count
     */
    public Page<Item> getItemsPage(Pageable pageable) {
        return itemRepository.findAll(pageable);
    }

    /**
     * Finds an item by ID.
     */
    public Optional<Item> findItem(Integer id) {
        return itemRepository.findOne(id);
    }

    /**
     * Adds a new item and notifies observers.
     * 
     * @param item The item to add
     * @return The saved item with generated ID
     */
    public Item addItem(Item item) {
        Optional<Item> result = itemRepository.save(item);
        if (result.isPresent()) {
            throw new ServiceException("Failed to save item - ID may already exist");
        }

        // Notify observers of the addition
        notifyObservers(new EntityChangeEvent<>(ChangeEventType.ADD, item));

        return item;
    }

    /**
     * Deletes an item and notifies observers.
     * 
     * @param id The ID of the item to delete
     * @return The deleted item
     */
    public Item deleteItem(Integer id) {
        Optional<Item> deleted = itemRepository.delete(id);
        if (deleted.isEmpty()) {
            throw new ServiceException("Item not found with ID: " + id);
        }

        // Notify observers of the deletion
        notifyObservers(new EntityChangeEvent<>(ChangeEventType.DELETE, deleted.get()));

        return deleted.get();
    }

    /**
     * Updates an item and notifies observers.
     * 
     * @param item The item to update
     * @return The updated item
     */
    public Item updateItem(Item item) {
        Optional<Item> oldItem = itemRepository.findOne(item.getId());
        if (oldItem.isEmpty()) {
            throw new ServiceException("Item not found with ID: " + item.getId());
        }

        Optional<Item> result = itemRepository.update(item);
        if (result.isPresent()) {
            throw new ServiceException("Failed to update item");
        }

        // Notify observers of the update (with old data for comparison)
        notifyObservers(new EntityChangeEvent<>(ChangeEventType.UPDATE, item, oldItem.get()));

        return item;
    }

    /**
     * Returns total count of items.
     */
    public int getItemCount() {
        return itemRepository.count();
    }
}
