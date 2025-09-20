package org.diad.jdbc;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

public abstract class BaseDao<T, ID> {
    protected final JdbcTemplate jdbcTemplate;

    protected BaseDao(Connection connection) {
        this.jdbcTemplate = new JdbcTemplate(connection);
    }

    protected BaseDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public abstract T findById(ID id) throws SQLException;
    public abstract List<T> findAll() throws SQLException;
    public abstract T save(T entity) throws SQLException;
    public abstract T update(T entity) throws SQLException;
    public abstract boolean delete(ID id) throws SQLException;

    protected T queryForObject(String sql, Map<String, Object> params, RowMapper<T> rowMapper) throws SQLException {
        return jdbcTemplate.queryForObject(sql, params, rowMapper);
    }

    protected List<T> query(String sql, Map<String, Object> params, RowMapper<T> rowMapper) throws SQLException {
        return jdbcTemplate.query(sql, params, rowMapper);
    }

    protected int update(String sql, Map<String, Object> params) throws SQLException {
        return jdbcTemplate.update(sql, params);
    }

    public JdbcTemplate getJdbcTemplate() {
        return jdbcTemplate;
    }
}