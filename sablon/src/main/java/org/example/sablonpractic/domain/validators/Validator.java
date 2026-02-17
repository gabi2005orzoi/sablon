package org.example.sablonpractic.domain.validators;

import org.example.sablonpractic.domain.exceptions.ValidationException;

/**
 * Generic validator interface.
 * 
 * @param <T> The type of entity to validate
 */
public interface Validator<T> {
    /**
     * Validates the given entity.
     * 
     * @param entity The entity to validate
     * @throws ValidationException if the entity is invalid
     */
    void validate(T entity) throws ValidationException;
}
