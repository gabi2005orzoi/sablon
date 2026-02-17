package org.example.sablonpractic.utils.observer;

import org.example.sablonpractic.utils.events.Event;

/**
 * Observer interface for receiving event notifications.
 * 
 * @param <E> The type of event to observe
 */
public interface Observer<E extends Event> {
    /**
     * Called when an observed event occurs.
     * 
     * @param event The event that occurred
     */
    void update(E event);
}
