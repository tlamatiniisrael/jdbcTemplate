package org.diad.jdbc.service;

import java.sql.Connection;
import java.sql.SQLException;

public class TransactionManager {

    public static <T> T executeInTransaction(Connection connection, TransactionCallback<T> callback)
            throws SQLException {

        boolean autoCommit = connection.getAutoCommit();
        try {
            connection.setAutoCommit(false);
            T result = callback.doInTransaction(connection);
            connection.commit();
            return result;
        } catch (SQLException e) {
            connection.rollback();
            throw e;
        } finally {
            connection.setAutoCommit(autoCommit);
        }
    }

    @FunctionalInterface
    public interface TransactionCallback<T> {
        T doInTransaction(Connection connection) throws SQLException;
    }
}