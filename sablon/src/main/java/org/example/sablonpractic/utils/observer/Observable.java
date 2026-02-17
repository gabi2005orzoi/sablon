package org.example.sablonpractic.utils.observer;

import org.example.sablonpractic.utils.events.Event;

/**
 * Observable interface for subjects that can be observed.
 * 
 * @param <E> The type of event to notify
 */
public interface Observable<E extends Event> {
    /**
     * Adds an observer to receive notifications.
     * 
     * @param observer The observer to add
     */
    void addObserver(Observer<E> observer);

    /**
     * Removes an observer from receiving notifications.
     * 
     * @param observer The observer to remove
     */
    void removeObserver(Observer<E> observer);

    /**
     * Notifies all registered observers of an event.
     * 
     * @param event The event to notify
     */
    void notifyObservers(E event);
}
