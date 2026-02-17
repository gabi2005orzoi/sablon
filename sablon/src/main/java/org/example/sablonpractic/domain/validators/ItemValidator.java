package org.example.sablonpractic.domain.validators;

import org.example.sablonpractic.domain.Item;
import org.example.sablonpractic.domain.exceptions.ValidationException;

/**
 * Validator for Item entities.
 * Adapt validation rules for your specific requirements.
 */
public class ItemValidator implements Validator<Item> {
    @Override
    public void validate(Item entity) throws ValidationException {
        StringBuilder errors = new StringBuilder();

        if (entity == null) {
            throw new ValidationException("Entity cannot be null");
        }

        if (entity.getName() == null || entity.getName().trim().isEmpty()) {
            errors.append("Name cannot be empty; ");
        }

        if (entity.getPrice() == null || entity.getPrice() <= 0) {
            errors.append("Price must be greater than 0; ");
        }

        if (entity.getStatus() == null) {
            errors.append("Status cannot be null; ");
        }

        if (!errors.isEmpty()) {
            throw new ValidationException(errors.toString());
        }
    }
}
