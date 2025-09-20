package org.diad.jdbc;

import java.sql.*;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class JdbcTemplate {
    private final Connection connection;

    public JdbcTemplate(Connection connection) {
        this.connection = Objects.requireNonNull(connection, "Connection cannot be null");
    }

    public Connection getConnection() {
        return connection;
    }

    public int update(String sql) throws SQLException {
        return update(sql, Collections.emptyMap());
    }

    public int update(String sql, Map<String, Object> paramMap) throws SQLException {
        try (PreparedStatement ps = createPreparedStatement(sql, paramMap)) {
            return ps.executeUpdate();
        }
    }

    public <T> T queryForObject(String sql, RowMapper<T> rowMapper) throws SQLException {
        return queryForObject(sql, Collections.emptyMap(), rowMapper);
    }

    public <T> T queryForObject(String sql, Map<String, Object> paramMap, RowMapper<T> rowMapper) throws SQLException {
        List<T> results = query(sql, paramMap, rowMapper);
        if (results.isEmpty()) {
            throw new SQLException("No results found");
        }
        if (results.size() > 1) {
            throw new SQLException("More than one result found");
        }
        return results.get(0);
    }

    public <T> List<T> query(String sql, RowMapper<T> rowMapper) throws SQLException {
        return query(sql, Collections.emptyMap(), rowMapper);
    }

    public <T> List<T> query(String sql, Map<String, Object> paramMap, RowMapper<T> rowMapper) throws SQLException {
        List<T> results = new ArrayList<>();
        try (PreparedStatement ps = createPreparedStatement(sql, paramMap);
             ResultSet rs = ps.executeQuery()) {
            int rowNum = 0;
            while (rs.next()) {
                results.add(rowMapper.mapRow(rs, rowNum++));
            }
        }
        return results;
    }

    public String queryForString(String sql) throws SQLException {
        return queryForString(sql, Collections.emptyMap());
    }

    public String queryForString(String sql, Map<String, Object> paramMap) throws SQLException {
        return queryForObject(sql, paramMap, (rs, rowNum) -> rs.getString(1));
    }

    public Integer queryForInt(String sql) throws SQLException {
        return queryForInt(sql, Collections.emptyMap());
    }

    public Integer queryForInt(String sql, Map<String, Object> paramMap) throws SQLException {
        return queryForObject(sql, paramMap, (rs, rowNum) -> rs.getInt(1));
    }

    public Long queryForLong(String sql) throws SQLException {
        return queryForLong(sql, Collections.emptyMap());
    }

    public Long queryForLong(String sql, Map<String, Object> paramMap) throws SQLException {
        return queryForObject(sql, paramMap, (rs, rowNum) -> rs.getLong(1));
    }

    public int[] batchUpdate(String sql, List<Map<String, Object>> batchParams) throws SQLException {
        String parsedSql = parseNamedParameters(sql);
        try (PreparedStatement ps = connection.prepareStatement(parsedSql)) {
            for (Map<String, Object> paramMap : batchParams) {
                setParameters(ps, parsedSql, paramMap);
                ps.addBatch();
            }
            return ps.executeBatch();
        }
    }

    private PreparedStatement createPreparedStatement(String sql, Map<String, Object> paramMap) throws SQLException {
        String parsedSql = parseNamedParameters(sql);
        PreparedStatement ps = connection.prepareStatement(parsedSql);
        //PreparedStatement ps = connection.prepareStatement(sql);
        //setParameters(ps, parsedSql, paramMap);
        setParameters(ps, sql, paramMap);
        return ps;
    }

    private String parseNamedParameters(String sql) {
        Pattern pattern = Pattern.compile(":([a-zA-Z][a-zA-Z0-9_]*)");
        Matcher matcher = pattern.matcher(sql);
        return matcher.replaceAll("?");
    }

    private void setParameters(PreparedStatement ps, String parsedSql, Map<String, Object> paramMap) throws SQLException {
        Pattern pattern = Pattern.compile(":([a-zA-Z][a-zA-Z0-9_]*)");
        Matcher matcher = pattern.matcher(parsedSql);

        int paramIndex = 1;
        while (matcher.find()) {
            String paramName = matcher.group(1);
            Object value = paramMap.get(paramName);
            if (value == null) {
                ps.setNull(paramIndex, Types.NULL);
            } else {
                ps.setObject(paramIndex, value);
            }
            paramIndex++;
        }
    }

    public void setAutoCommit(boolean autoCommit) throws SQLException {
        connection.setAutoCommit(autoCommit);
    }

    public void commit() throws SQLException {
        connection.commit();
    }

    public void rollback() throws SQLException {
        connection.rollback();
    }

    public void close() throws SQLException {
        if (connection != null && !connection.isClosed()) {
            connection.close();
        }
    }
}