package org.example.sablonpractic.repository;

import org.example.sablonpractic.domain.Item;
import org.example.sablonpractic.domain.Status;
import org.example.sablonpractic.domain.validators.Validator;

import java.sql.*;

/**
 * Repository implementation for Item entities.
 * Adapt SQL queries for your specific table structure.
 */
public class ItemRepository extends AbstractDbRepository<Item> {

    public ItemRepository(Validator<Item> validator) {
        super(validator);
    }

    @Override
    protected String getTableName() {
        return "items";
    }

    @Override
    protected Item createEntity(ResultSet rs) throws SQLException {
        Integer id = rs.getInt("id");
        String name = rs.getString("name");
        Double price = rs.getDouble("price");
        Status status = Status.valueOf(rs.getString("status"));
        Timestamp ts = rs.getTimestamp("created_date");

        return new Item(
                id,
                name,
                price,
                status,
                ts != null ? ts.toLocalDateTime() : null);
    }

    @Override
    protected PreparedStatement createSaveStatement(Connection connection, Item entity) throws SQLException {
        String sql = "INSERT INTO items (name, price, status, created_date) VALUES (?, ?, ?, ?)";
        PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);

        statement.setString(1, entity.getName());
        statement.setDouble(2, entity.getPrice());
        statement.setString(3, entity.getStatus().name());
        statement.setTimestamp(4, entity.getCreatedDate() != null
                ? Timestamp.valueOf(entity.getCreatedDate())
                : Timestamp.valueOf(java.time.LocalDateTime.now()));

        return statement;
    }

    @Override
    protected PreparedStatement createUpdateStatement(Connection connection, Item entity) throws SQLException {
        String sql = "UPDATE items SET name = ?, price = ?, status = ?, created_date = ? WHERE id = ?";
        PreparedStatement statement = connection.prepareStatement(sql);

        statement.setString(1, entity.getName());
        statement.setDouble(2, entity.getPrice());
        statement.setString(3, entity.getStatus().name());
        statement.setTimestamp(4, entity.getCreatedDate() != null
                ? Timestamp.valueOf(entity.getCreatedDate())
                : null);
        statement.setInt(5, entity.getId());

        return statement;
    }
}
