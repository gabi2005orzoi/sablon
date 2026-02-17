package org.example.sablonpractic.repository;

import org.example.sablonpractic.domain.Entity;
import org.example.sablonpractic.utils.paging.Page;
import org.example.sablonpractic.utils.paging.Pageable;

/**
 * Repository interface with pagination support.
 * 
 * @param <ID> The type of the entity identifier
 * @param <E>  The type of entity stored in the repository
 */
public interface PagingRepository<ID, E extends Entity<ID>> extends Repository<ID, E> {

    /**
     * Returns a page of entities.
     * Implementation MUST use SQL LIMIT and OFFSET for efficiency.
     * 
     * @param pageable The page request containing page number and size
     * @return A Page containing the entities and total count
     */
    Page<E> findAll(Pageable pageable);

    /**
     * Returns the total count of entities.
     * 
     * @return Total number of entities in the repository
     */
    int count();
}
