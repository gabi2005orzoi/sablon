package org.example.sablonpractic.repository;

import org.example.sablonpractic.config.DataSource;
import org.example.sablonpractic.domain.Entity;
import org.example.sablonpractic.domain.exceptions.RepositoryException;
import org.example.sablonpractic.domain.validators.Validator;
import org.example.sablonpractic.utils.paging.Page;
import org.example.sablonpractic.utils.paging.Pageable;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Abstract database repository implementing PagingRepository.
 * Uses template method pattern - subclasses implement SQL-specific methods.
 * 
 * @param <E> The type of entity (must extend Entity<Integer>)
 */
public abstract class AbstractDbRepository<E extends Entity<Integer>> implements PagingRepository<Integer, E> {

    protected final Validator<E> validator;

    public AbstractDbRepository(Validator<E> validator) {
        this.validator = validator;
    }

    // ===========================================
    // TEMPLATE METHODS - Implement in subclasses
    // ===========================================

    /**
     * Creates an entity from a ResultSet row.
     * 
     * @param rs The ResultSet positioned at the current row
     * @return The created entity
     * @throws SQLException if database access error occurs
     */
    protected abstract E createEntity(ResultSet rs) throws SQLException;

    /**
     * Returns the table name for this repository.
     * 
     * @return Table name (e.g., "items", "orders", "users")
     */
    protected abstract String getTableName();

    /**
     * Creates a PreparedStatement for saving an entity.
     * 
     * @param connection The database connection
     * @param entity     The entity to save
     * @return PreparedStatement ready to execute
     * @throws SQLException if database access error occurs
     */
    protected abstract PreparedStatement createSaveStatement(Connection connection, E entity) throws SQLException;

    /**
     * Creates a PreparedStatement for updating an entity.
     * 
     * @param connection The database connection
     * @param entity     The entity to update
     * @return PreparedStatement ready to execute
     * @throws SQLException if database access error occurs
     */
    protected abstract PreparedStatement createUpdateStatement(Connection connection, E entity) throws SQLException;

    // ===========================================
    // IMPLEMENTED METHODS
    // ===========================================

    @Override
    public Optional<E> findOne(Integer id) {
        if (id == null) {
            throw new RepositoryException("ID cannot be null");
        }

        String sql = "SELECT * FROM " + getTableName() + " WHERE id = ?";

        try (Connection connection = DataSource.getInstance().getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, id);
            ResultSet rs = statement.executeQuery();

            if (rs.next()) {
                return Optional.of(createEntity(rs));
            }
            return Optional.empty();

        } catch (SQLException e) {
            throw new RepositoryException("Error finding entity by ID: " + id, e);
        }
    }

    @Override
    public Iterable<E> findAll() {
        List<E> entities = new ArrayList<>();
        String sql = "SELECT * FROM " + getTableName();

        try (Connection connection = DataSource.getInstance().getConnection();
                PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet rs = statement.executeQuery()) {

            while (rs.next()) {
                entities.add(createEntity(rs));
            }

        } catch (SQLException e) {
            throw new RepositoryException("Error finding all entities", e);
        }

        return entities;
    }

    @Override
    public Page<E> findAll(Pageable pageable) {
        List<E> entities = new ArrayList<>();

        // CRITICAL: Use LIMIT and OFFSET in SQL - do NOT load entire table!
        String sql = "SELECT * FROM " + getTableName() + " ORDER BY id LIMIT ? OFFSET ?";

        try (Connection connection = DataSource.getInstance().getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, pageable.getPageSize());
            statement.setInt(2, pageable.getOffset());

            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    entities.add(createEntity(rs));
                }
            }

        } catch (SQLException e) {
            throw new RepositoryException("Error finding paginated entities", e);
        }

        int totalCount = count();
        return new Page<>(entities, totalCount);
    }

    @Override
    public int count() {
        String sql = "SELECT COUNT(*) FROM " + getTableName();

        try (Connection connection = DataSource.getInstance().getConnection();
                PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet rs = statement.executeQuery()) {

            if (rs.next()) {
                return rs.getInt(1);
            }
            return 0;

        } catch (SQLException e) {
            throw new RepositoryException("Error counting entities", e);
        }
    }

    @Override
    public Optional<E> save(E entity) {
        if (entity == null) {
            throw new RepositoryException("Entity cannot be null");
        }

        validator.validate(entity);

        try (Connection connection = DataSource.getInstance().getConnection();
                PreparedStatement statement = createSaveStatement(connection, entity)) {

            int result = statement.executeUpdate();

            // Get generated ID
            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    entity.setId(generatedKeys.getInt(1));
                }
            }

            return Optional.empty(); // Success

        } catch (SQLException e) {
            return Optional.of(entity); // Failure - return entity
        }
    }

    @Override
    public Optional<E> delete(Integer id) {
        if (id == null) {
            throw new RepositoryException("ID cannot be null");
        }

        Optional<E> existing = findOne(id);
        if (existing.isEmpty()) {
            return Optional.empty();
        }

        String sql = "DELETE FROM " + getTableName() + " WHERE id = ?";

        try (Connection connection = DataSource.getInstance().getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, id);
            statement.executeUpdate();
            return existing;

        } catch (SQLException e) {
            throw new RepositoryException("Error deleting entity with ID: " + id, e);
        }
    }

    @Override
    public Optional<E> update(E entity) {
        if (entity == null) {
            throw new RepositoryException("Entity cannot be null");
        }

        validator.validate(entity);

        Optional<E> existing = findOne(entity.getId());
        if (existing.isEmpty()) {
            return Optional.of(entity); // Entity not found
        }

        try (Connection connection = DataSource.getInstance().getConnection();
                PreparedStatement statement = createUpdateStatement(connection, entity)) {

            statement.executeUpdate();
            return Optional.empty(); // Success

        } catch (SQLException e) {
            throw new RepositoryException("Error updating entity", e);
        }
    }
}
