package org.example.sablonpractic.domain;

/**
 * Abstract base class for all domain entities.
 * 
 * @param <ID> The type of the entity's identifier
 */
public abstract class Entity<ID> {
    private ID id;

    public ID getId() {
        return id;
    }

    public void setId(ID id) {
        this.id = id;
    }

    @Override
    public String toString() {
        return "Entity{id=" + id + "}";
    }
}
