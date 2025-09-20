package org.diad.jdbc.service;

import org.diad.jdbc.dao.TransactionDao;
import org.diad.jdbc.dao.UserDao;
import org.diad.jdbc.model.Transaction;
import org.diad.jdbc.model.User;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Date;
import java.util.List;

public class TransferService {
    private final UserDao userDao;
    private final TransactionDao transactionDao;
    private final Connection connection;

    public TransferService(Connection connection) {
        this.connection = connection;
        this.userDao = new UserDao(connection);
        this.transactionDao = new TransactionDao(connection);
    }

    public void transferMoney(Long fromUserId, Long toUserId, BigDecimal amount, String description)
            throws SQLException, InsufficientFundsException {

        boolean autoCommit = connection.getAutoCommit();
        try {
            connection.setAutoCommit(false);

            User fromUser = userDao.findById(fromUserId);
            if (fromUser.getBalance().compareTo(amount) < 0) {
                throw new InsufficientFundsException("Saldo insuficiente para la transferencia");
            }

            userDao.updateBalance(fromUserId, amount.negate());
            userDao.updateBalance(toUserId, amount);

            Transaction transaction = new Transaction();
            transaction.setFromUserId(fromUserId);
            transaction.setToUserId(toUserId);
            transaction.setAmount(amount);
            transaction.setTimestamp(new Date());
            transaction.setDescription(description);
            transactionDao.save(transaction);

            connection.commit();

            System.out.println("Transferencia completada exitosamente: " + amount + " de " +
                    fromUserId + " a " + toUserId);

        } catch (SQLException e) {
            connection.rollback();
            throw new SQLException("Error en la transferencia, se realizó rollback", e);
        } finally {
            connection.setAutoCommit(autoCommit);
        }
    }

    public void showBalances() throws SQLException {
        List<User> users = userDao.findAll();
        System.out.println("=== Saldos Actuales ===");
        for (User user : users) {
            System.out.println(user.getUsername() + ": " + user.getBalance());
        }
    }
}