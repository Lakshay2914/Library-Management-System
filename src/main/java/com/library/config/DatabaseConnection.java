package com.library.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.ResultSet;

public class DatabaseConnection {
    private static final String URL = "jdbc:mysql://localhost:3306/library_db?useSSL=false&allowPublicKeyRetrieval=true";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    static {
        try {
            // Load the MySQL JDBC driver
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.err.println("MySQL JDBC Driver not found!");
            e.printStackTrace();
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    /**
     * Initializes database tables and seeds mock data if the tables are empty.
     */
    public static void initializeDatabase() {
        String createBooksTable = "CREATE TABLE IF NOT EXISTS books (" +
                "id INT AUTO_INCREMENT PRIMARY KEY," +
                "title VARCHAR(255) NOT NULL," +
                "author VARCHAR(255) NOT NULL," +
                "isbn VARCHAR(20) NOT NULL UNIQUE," +
                "genre VARCHAR(100)," +
                "quantity INT NOT NULL DEFAULT 1," +
                "available_quantity INT NOT NULL DEFAULT 1," +
                "INDEX idx_books_title (title)," +
                "INDEX idx_books_author (author)," +
                "INDEX idx_books_isbn (isbn)" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;";

        String createMembersTable = "CREATE TABLE IF NOT EXISTS members (" +
                "id INT AUTO_INCREMENT PRIMARY KEY," +
                "name VARCHAR(255) NOT NULL," +
                "email VARCHAR(191) NOT NULL UNIQUE," +
                "phone VARCHAR(20)," +
                "joined_date DATE NOT NULL," +
                "INDEX idx_members_name (name)," +
                "INDEX idx_members_email (email)" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;";

        String createTransactionsTable = "CREATE TABLE IF NOT EXISTS transactions (" +
                "id INT AUTO_INCREMENT PRIMARY KEY," +
                "book_id INT NOT NULL," +
                "member_id INT NOT NULL," +
                "borrow_date DATE NOT NULL," +
                "due_date DATE NOT NULL," +
                "return_date DATE DEFAULT NULL," +
                "status ENUM('BORROWED', 'RETURNED') NOT NULL DEFAULT 'BORROWED'," +
                "FOREIGN KEY (book_id) REFERENCES books(id) ON DELETE CASCADE," +
                "FOREIGN KEY (member_id) REFERENCES members(id) ON DELETE CASCADE," +
                "INDEX idx_transactions_status (status)," +
                "INDEX idx_transactions_due_date (due_date)," +
                "INDEX idx_transactions_borrow_date (borrow_date)" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            
            // Create tables
            stmt.execute(createBooksTable);
            stmt.execute(createMembersTable);
            stmt.execute(createTransactionsTable);

            // Check if seeding is needed (no books present)
            ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM books");
            if (rs.next() && rs.getInt(1) == 0) {
                System.out.println("Seeding database with initial mock data...");
                
                // Seed Books
                stmt.execute("INSERT INTO books (title, author, isbn, genre, quantity, available_quantity) VALUES " +
                        "('The Great Gatsby', 'F. Scott Fitzgerald', '9780743273565', 'Fiction', 5, 5)," +
                        "('To Kill a Mockingbird', 'Harper Lee', '9780446310789', 'Fiction', 3, 3)," +
                        "('1984', 'George Orwell', '9780451524935', 'Dystopian', 4, 3)," + // 1 borrowed
                        "('The Hobbit', 'J.R.R. Tolkien', '9780547928227', 'Fantasy', 6, 6)," +
                        "('Pride and Prejudice', 'Jane Austen', '9780141439518', 'Romance', 2, 1);"); // 1 borrowed

                // Seed Members
                stmt.execute("INSERT INTO members (name, email, phone, joined_date) VALUES " +
                        "('John Doe', 'john.doe@email.com', '1234567890', CURDATE())," +
                        "('Jane Smith', 'jane.smith@email.com', '9876543210', CURDATE())," +
                        "('Alice Johnson', 'alice.j@email.com', '5556667777', CURDATE() - INTERVAL 10 DAY)," +
                        "('Bob Brown', 'bob.brown@email.com', '4443332222', CURDATE() - INTERVAL 20 DAY);");

                // Seed Transactions (John Doe borrows 1984, Jane Smith borrows Pride and Prejudice)
                // Let's assume book IDs are 3 (1984) and 5 (Pride and Prejudice), and member IDs are 1 and 2
                stmt.execute("INSERT INTO transactions (book_id, member_id, borrow_date, due_date, status) VALUES " +
                        "(3, 1, CURDATE() - INTERVAL 5 DAY, CURDATE() + INTERVAL 9 DAY, 'BORROWED')," +
                        "(5, 2, CURDATE() - INTERVAL 12 DAY, CURDATE() - INTERVAL 2 DAY, 'BORROWED');"); // Overdue!

                // Let's decrement available quantities for borrowed books
                stmt.execute("UPDATE books SET available_quantity = available_quantity - 1 WHERE id IN (3, 5);");
                
                System.out.println("Database seeding completed.");
            }
        } catch (SQLException e) {
            System.err.println("Error initializing database tables/seeding!");
            e.printStackTrace();
        }
    }
}
