package org.diad.jdbc.example;

import org.diad.jdbc.dao.TransactionDao;
import org.diad.jdbc.model.Transaction;
import org.diad.jdbc.service.InsufficientFundsException;
import org.diad.jdbc.service.TransferService;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

public class TransactionExample {
    public static void main(String[] args) {
        String url = "jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1";
        String user = "sa";
        String password = "";

        try (Connection connection = DriverManager.getConnection(url, user, password)) {

            initializeDatabase(connection);

            TransferService transferService = new TransferService(connection);

            System.out.println("Saldos iniciales:");
            transferService.showBalances();

            try {
                transferService.transferMoney(1L, 2L, new BigDecimal("100.00"), "Transferencia de prueba");

                System.out.println("\nSaldos después de la transferencia:");
                transferService.showBalances();

            } catch (InsufficientFundsException e) {
                System.out.println("Error: " + e.getMessage());
                transferService.showBalances();
            }

            TransactionDao transactionDao = new TransactionDao(connection);
            List<Transaction> transactions = transactionDao.findAll();
            System.out.println("\n=== Transacciones Registradas ===");
            for (Transaction transaction : transactions) {
                System.out.println(transaction);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private static void initializeDatabase(Connection connection) throws SQLException {
        try (Statement stmt = connection.createStatement()) {
            stmt.execute("CREATE TABLE users (" +
                    "id BIGINT AUTO_INCREMENT PRIMARY KEY, " +
                    "username VARCHAR(50) NOT NULL, " +
                    "email VARCHAR(100) NOT NULL, " +
                    "balance DECIMAL(15,2) DEFAULT 0.00)");

            stmt.execute("CREATE TABLE transactions (" +
                    "id BIGINT AUTO_INCREMENT PRIMARY KEY, " +
                    "from_user_id BIGINT NOT NULL, " +
                    "to_user_id BIGINT NOT NULL, " +
                    "amount DECIMAL(15,2) NOT NULL, " +
                    "timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                    "description VARCHAR(255))");

            stmt.execute("DELETE FROM transactions");
            stmt.execute("DELETE FROM users");

            stmt.execute("INSERT INTO users (username, email, balance) VALUES " +
                    "('juan', 'juan@email.com', 500.00), " +
                    "('maria', 'maria@email.com', 300.00)");
        }
    }
}