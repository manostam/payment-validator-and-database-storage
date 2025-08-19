package com.example.demo;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class DatabaseHandler {

    private static final String DB_URL = "jdbc:sqlite:payments.db"; // "jdbc:sqlite:" → tells Java "use the SQLite JDBC
                                                                    // driver"
                                                                    // "payments.db" → the name of the database file
                                                                    // (SQLite will create it in the working directory
                                                                    // if it doesn’t exist)

    public void initializeDatabase() {
        Connection conn = null;
        Statement stmt = null;

        try {
            conn = DriverManager.getConnection(DB_URL); // Calls JDBC’s DriverManager to open an actual (live)
                                                        // connection to the SQLite DB file from DB_URL, from here I can
                                                        // send SQL commands. If payments.db doesn’t exist yet, SQLite
                                                        // will create it.
            stmt = conn.createStatement(); // create a Statement object - like getting a "cursor" or "command pad" to
                                           // send SQL text to the DB

            String sql = "CREATE TABLE IF NOT EXISTS MY_PAYMENTS ("
                    + "CASE_ID INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + "TIME_STAMP DATETIME DEFAULT CURRENT_TIMESTAMP NOT NULL,"
                    + "ACCOUNT NUMBER NOT NULL,"
                    + "DESCRIPTION TEXT(50),"
                    + "PAY_DATE DATE NOT NULL,"
                    + "PAY_AMOUNT NUMERIC(10, 2) NOT NULL,"
                    + "BALANCE NUMERIC(10, 2) NOT NULL,"
                    + "CURRENCY TEXT(3) NOT NULL,"
                    + "BALANCE_CURRENCY NUMERIC(10, 2),"
                    + "PAY_AMOUNT_CURRENCY NUMERIC(10, 2)"
                    + ");";

            stmt.execute(sql); // Sends the SQL text to the database using the Statement object and actually
                               // executes it

        } catch (SQLException e) {
            e.printStackTrace(); // sends the full stack trace of the exception e to the standard error output
                                 // (usually the console)
        } finally {
            // Close resources manually
            if (stmt != null) {
                try {
                    stmt.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
            if (conn != null) {
                try {
                    conn.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }



    public List<Payment> writePayments(List<Payment> payments) {
        List<Payment> invalidPaymentsDuringDB = new ArrayList<>();
        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = DriverManager.getConnection(DB_URL);

            String sql = "INSERT INTO MY_PAYMENTS (ACCOUNT, DESCRIPTION, PAY_DATE, PAY_AMOUNT, BALANCE, CURRENCY, BALANCE_CURRENCY, PAY_AMOUNT_CURRENCY) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?, ?);";

            pstmt = conn.prepareStatement(sql);

            for (Payment p : payments) {
                try {
                    pstmt.setString(1, p.getAccountNumber());
                    pstmt.setString(2, p.getDescription());
                    pstmt.setString(3, p.getPaydate());
                    pstmt.setDouble(4, p.getPayAmount());
                    pstmt.setDouble(5, p.getBalance());
                    pstmt.setString(6, p.getCurrency());
                    pstmt.setDouble(7, p.getBalanceCurrency());
                    pstmt.setDouble(8, p.getPayAmountCurrency());

                    pstmt.executeUpdate();
                } catch (SQLException e) {
                    // Catch individual row failures
                    invalidPaymentsDuringDB.add(p);
                    System.err.println(
                            "Failed to insert payment for account " + p.getAccountNumber() + ": " + e.getMessage());
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            // Close resources manually
            if (pstmt != null) {
                try {
                    pstmt.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
            if (conn != null) {
                try {
                    conn.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }

        return invalidPaymentsDuringDB;
    }

    public void printAllPayments() {
        String sql = "SELECT * FROM MY_PAYMENTS;";
        try (Connection conn = DriverManager.getConnection(DB_URL);
                Statement stmt = conn.createStatement();
                var rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                System.out.println(
                        rs.getInt("CASE_ID") + " | " +
                                rs.getString("ACCOUNT") + " | " +
                                rs.getString("DESCRIPTION") + " | " +
                                rs.getString("PAY_DATE") + " | " +
                                rs.getDouble("PAY_AMOUNT") + " | " +
                                rs.getDouble("BALANCE") + " | " +
                                rs.getString("CURRENCY") + " | " +
                                rs.getDouble("BALANCE_CURRENCY") + " | " +
                                rs.getDouble("PAY_AMOUNT_CURRENCY") + " | " +
                                rs.getString("TIME_STAMP"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

}
