package org.diad.jdbc.dao;

import org.diad.jdbc.BaseDao;
import org.diad.jdbc.BeanPropertyRowMapper;
import org.diad.jdbc.model.User;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Collections;
import java.util.List;
import java.util.Map;

public class UserDao extends BaseDao<User, Long> {

    public UserDao(Connection connection) {
        super(connection);
    }

    @Override
    public User findById(Long id) throws SQLException {
        String sql = "SELECT id, username, email, balance FROM users WHERE id = :id";
        Map<String, Object> params = Map.of("id", id);
        return queryForObject(sql, params, new BeanPropertyRowMapper<>(User.class));
    }

    @Override
    public List<User> findAll() throws SQLException {
        String sql = "SELECT id, username, email, balance FROM users";
        return query(sql, Collections.emptyMap(), new BeanPropertyRowMapper<>(User.class));
    }

    @Override
    public User save(User user) throws SQLException {
        String sql = "INSERT INTO users (username, email, balance) VALUES (:username, :email, :balance)";
        Map<String, Object> params = Map.of(
                "username", user.getUsername(),
                "email", user.getEmail(),
                "balance", user.getBalance()
        );
        int affectedRows = update(sql, params);
//        if (affectedRows > 0) {
//            try (ResultSet rs = getJdbcTemplate().getConnection().createStatement()
//                    .executeQuery("SELECT IDENTITY()")) {
//                if (rs.next()) {
//                    user.setId(rs.getLong(1));
//                }
//            }
//        }
        return user;
    }

    @Override
    public User update(User user) throws SQLException {
        String sql = "UPDATE users SET username = :username, email = :email, balance = :balance WHERE id = :id";
        Map<String, Object> params = Map.of(
                "id", user.getId(),
                "username", user.getUsername(),
                "email", user.getEmail(),
                "balance", user.getBalance()
        );
        update(sql, params);
        return user;
    }

    @Override
    public boolean delete(Long id) throws SQLException {
        String sql = "DELETE FROM users WHERE id = :id";
        int affectedRows = update(sql, Map.of("id", id));
        return affectedRows > 0;
    }

    public boolean updateBalance(Long userId, BigDecimal amount) throws SQLException {
        String sql = "UPDATE users SET balance = balance + :amount WHERE id = :userId";
        Map<String, Object> params = Map.of(
                "userId", userId,
                "amount", amount
        );
        int affectedRows = update(sql, params);
        return affectedRows > 0;
    }
}