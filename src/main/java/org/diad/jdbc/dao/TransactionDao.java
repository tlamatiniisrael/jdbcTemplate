package org.diad.jdbc.dao;

import org.diad.jdbc.BaseDao;
import org.diad.jdbc.BeanPropertyRowMapper;
import org.diad.jdbc.model.Transaction;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.Collections;
import java.util.List;
import java.util.Map;

public class TransactionDao extends BaseDao<Transaction, Long> {

    public TransactionDao(Connection connection) {
        super(connection);
    }

    @Override
    public Transaction findById(Long id) throws SQLException {
        String sql = "SELECT id, from_user_id, to_user_id, amount, timestamp, description FROM transactions WHERE id = :id";
        Map<String, Object> params = Map.of("id", id);
        return queryForObject(sql, params, new BeanPropertyRowMapper<>(Transaction.class));
    }

    @Override
    public List<Transaction> findAll() throws SQLException {
        String sql = "SELECT id, from_user_id, to_user_id, amount, timestamp, description FROM transactions";
        return query(sql, Collections.emptyMap(), new BeanPropertyRowMapper<>(Transaction.class));
    }

    @Override
    public Transaction save(Transaction transaction) throws SQLException {
        String sql = "INSERT INTO transactions (from_user_id, to_user_id, amount, timestamp, description) " +
                "VALUES (:fromUserId, :toUserId, :amount, :timestamp, :description)";
        Map<String, Object> params = Map.of(
                "fromUserId", transaction.getFromUserId(),
                "toUserId", transaction.getToUserId(),
                "amount", transaction.getAmount(),
                "timestamp", new Timestamp(transaction.getTimestamp().getTime()),
                "description", transaction.getDescription()
        );
        int affectedRows = update(sql, params);
//        if (affectedRows > 0) {
//            try (ResultSet rs = getJdbcTemplate().getConnection().createStatement()
//                    .executeQuery("SELECT IDENTITY()")) {
//                if (rs.next()) {
//                    transaction.setId(rs.getLong(1));
//                }
//            }
//        }
        return transaction;
    }

    @Override
    public Transaction update(Transaction transaction) throws SQLException {
        String sql = "UPDATE transactions SET from_user_id = :fromUserId, to_user_id = :toUserId, " +
                "amount = :amount, timestamp = :timestamp, description = :description WHERE id = :id";
        Map<String, Object> params = Map.of(
                "id", transaction.getId(),
                "fromUserId", transaction.getFromUserId(),
                "toUserId", transaction.getToUserId(),
                "amount", transaction.getAmount(),
                "timestamp", new Timestamp(transaction.getTimestamp().getTime()),
                "description", transaction.getDescription()
        );
        update(sql, params);
        return transaction;
    }

    @Override
    public boolean delete(Long id) throws SQLException {
        String sql = "DELETE FROM transactions WHERE id = :id";
        int affectedRows = update(sql, Map.of("id", id));
        return affectedRows > 0;
    }
}