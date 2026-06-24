package com.library.dao;

import com.library.config.DatabaseConnection;
import com.library.model.Transaction;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class TransactionDAO {

    /**
     * Borrows a book. Decrements available_quantity of the book and inserts a transaction.
     * Uses a database transaction to ensure both operations succeed or roll back.
     */
    public boolean borrowBook(int bookId, int memberId, LocalDate dueDate) {
        Connection conn = null;
        PreparedStatement checkStmt = null;
        PreparedStatement updateBookStmt = null;
        PreparedStatement insertTransStmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false); // Start transaction

            // 1. Check availability of the book
            String checkSql = "SELECT available_quantity FROM books WHERE id = ? FOR UPDATE";
            checkStmt = conn.prepareStatement(checkSql);
            checkStmt.setInt(1, bookId);
            rs = checkStmt.executeQuery();

            if (!rs.next() || rs.getInt("available_quantity") <= 0) {
                conn.rollback();
                return false; // Book not available
            }

            // 2. Decrement available copies
            String updateBookSql = "UPDATE books SET available_quantity = available_quantity - 1 WHERE id = ?";
            updateBookStmt = conn.prepareStatement(updateBookSql);
            updateBookStmt.setInt(1, bookId);
            updateBookStmt.executeUpdate();

            // 3. Create transaction record
            String insertTransSql = "INSERT INTO transactions (book_id, member_id, borrow_date, due_date, status) VALUES (?, ?, ?, ?, 'BORROWED')";
            insertTransStmt = conn.prepareStatement(insertTransSql);
            insertTransStmt.setInt(1, bookId);
            insertTransStmt.setInt(2, memberId);
            insertTransStmt.setDate(3, Date.valueOf(LocalDate.now()));
            insertTransStmt.setDate(4, Date.valueOf(dueDate));
            insertTransStmt.executeUpdate();

            conn.commit(); // Commit transaction
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            if (conn != null) {
                try {
                    conn.rollback(); // Rollback on error
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
        } finally {
            // Clean up resources
            try {
                if (rs != null) rs.close();
                if (checkStmt != null) checkStmt.close();
                if (updateBookStmt != null) updateBookStmt.close();
                if (insertTransStmt != null) insertTransStmt.close();
                if (conn != null) conn.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        return false;
    }

    /**
     * Returns a borrowed book. Increments available_quantity of the book and updates the transaction.
     * Uses a database transaction.
     */
    public boolean returnBook(int transactionId) {
        Connection conn = null;
        PreparedStatement checkStmt = null;
        PreparedStatement updateBookStmt = null;
        PreparedStatement updateTransStmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false); // Start transaction

            // 1. Fetch details of the transaction and lock
            String checkSql = "SELECT book_id, status FROM transactions WHERE id = ? FOR UPDATE";
            checkStmt = conn.prepareStatement(checkSql);
            checkStmt.setInt(1, transactionId);
            rs = checkStmt.executeQuery();

            if (!rs.next() || !"BORROWED".equals(rs.getString("status"))) {
                conn.rollback();
                return false; // Transaction not found or already returned
            }

            int bookId = rs.getInt("book_id");

            // 2. Increment available copies of the book
            String updateBookSql = "UPDATE books SET available_quantity = available_quantity + 1 WHERE id = ?";
            updateBookStmt = conn.prepareStatement(updateBookSql);
            updateBookStmt.setInt(1, bookId);
            updateBookStmt.executeUpdate();

            // 3. Update status and return_date of the transaction
            String updateTransSql = "UPDATE transactions SET status = 'RETURNED', return_date = ? WHERE id = ?";
            updateTransStmt = conn.prepareStatement(updateTransSql);
            updateTransStmt.setDate(1, Date.valueOf(LocalDate.now()));
            updateTransStmt.setInt(2, transactionId);
            updateTransStmt.executeUpdate();

            conn.commit(); // Commit transaction
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            if (conn != null) {
                try {
                    conn.rollback(); // Rollback on error
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
        } finally {
            try {
                if (rs != null) rs.close();
                if (checkStmt != null) checkStmt.close();
                if (updateBookStmt != null) updateBookStmt.close();
                if (updateTransStmt != null) updateTransStmt.close();
                if (conn != null) conn.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        return false;
    }

    public List<Transaction> getAllTransactions() {
        List<Transaction> transactions = new ArrayList<>();
        String sql = "SELECT t.id, t.book_id, b.title AS book_title, t.member_id, m.name AS member_name, " +
                "t.borrow_date, t.due_date, t.return_date, t.status " +
                "FROM transactions t " +
                "JOIN books b ON t.book_id = b.id " +
                "JOIN members m ON t.member_id = m.id " +
                "ORDER BY t.borrow_date DESC, t.id DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                transactions.add(mapResultSetToTransaction(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return transactions;
    }

    public List<Transaction> searchTransactions(String query) {
        List<Transaction> transactions = new ArrayList<>();
        String sql = "SELECT t.id, t.book_id, b.title AS book_title, t.member_id, m.name AS member_name, " +
                "t.borrow_date, t.due_date, t.return_date, t.status " +
                "FROM transactions t " +
                "JOIN books b ON t.book_id = b.id " +
                "JOIN members m ON t.member_id = m.id " +
                "WHERE b.title LIKE ? OR m.name LIKE ? OR t.status LIKE ? " +
                "ORDER BY t.borrow_date DESC, t.id DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            String searchPattern = "%" + query + "%";
            pstmt.setString(1, searchPattern);
            pstmt.setString(2, searchPattern);
            pstmt.setString(3, searchPattern);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    transactions.add(mapResultSetToTransaction(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return transactions;
    }

    public int getBorrowedCount() {
        String sql = "SELECT COUNT(*) FROM transactions WHERE status = 'BORROWED'";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public int getOverdueCount() {
        String sql = "SELECT COUNT(*) FROM transactions WHERE status = 'BORROWED' AND due_date < CURDATE()";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    private Transaction mapResultSetToTransaction(ResultSet rs) throws SQLException {
        Date retDateVal = rs.getDate("return_date");
        LocalDate returnDate = (retDateVal != null) ? retDateVal.toLocalDate() : null;

        return new Transaction(
                rs.getInt("id"),
                rs.getInt("book_id"),
                rs.getString("book_title"),
                rs.getInt("member_id"),
                rs.getString("member_name"),
                rs.getDate("borrow_date").toLocalDate(),
                rs.getDate("due_date").toLocalDate(),
                returnDate,
                rs.getString("status")
        );
    }
}
