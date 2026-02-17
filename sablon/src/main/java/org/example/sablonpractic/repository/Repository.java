package org.example.sablonpractic.repository;

import org.example.sablonpractic.domain.Entity;

import java.util.Optional;

/**
 * CRUD operations repository interface.
 * 
 * @param <ID> The type of the entity identifier
 * @param <E>  The type of entity stored in the repository
 */
public interface Repository<ID, E extends Entity<ID>> {

    /**
     * Finds an entity by its ID.
     * 
     * @param id The entity ID (must not be null)
     * @return Optional containing the entity, or empty if not found
     */
    Optional<E> findOne(ID id);

    /**
     * Returns all entities.
     * 
     * @return Iterable of all entities
     */
    Iterable<E> findAll();

    /**
     * Saves a new entity.
     * 
     * @param entity The entity to save (must not be null)
     * @return Optional.empty() if saved successfully, otherwise the entity (if ID
     *         exists)
     */
    Optional<E> save(E entity);

    /**
     * Deletes an entity by its ID.
     * 
     * @param id The entity ID (must not be null)
     * @return Optional containing the deleted entity, or empty if not found
     */
    Optional<E> delete(ID id);

    /**
     * Updates an existing entity.
     * 
     * @param entity The entity to update (must not be null)
     * @return Optional.empty() if updated successfully, otherwise the entity (if ID
     *         not found)
     */
    Optional<E> update(E entity);
}
