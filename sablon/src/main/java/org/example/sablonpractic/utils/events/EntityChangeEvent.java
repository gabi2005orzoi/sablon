package org.example.sablonpractic.utils.events;

import org.example.sablonpractic.domain.Entity;

/**
 * Event fired when an entity is created, updated, or deleted.
 * 
 * @param <E> The type of entity involved in the event
 */
public class EntityChangeEvent<E extends Entity<?>> implements Event {
    private ChangeEventType type;
    private E data;
    private E oldData; // For updates, holds the previous state

    public EntityChangeEvent(ChangeEventType type, E data) {
        this.type = type;
        this.data = data;
        this.oldData = null;
    }

    public EntityChangeEvent(ChangeEventType type, E data, E oldData) {
        this.type = type;
        this.data = data;
        this.oldData = oldData;
    }

    public ChangeEventType getType() {
        return type;
    }

    public E getData() {
        return data;
    }

    public E getOldData() {
        return oldData;
    }

    @Override
    public String toString() {
        return "EntityChangeEvent{type=" + type + ", data=" + data + "}";
    }
}
