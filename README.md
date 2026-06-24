# Library Management System

A desktop-based **Library Management System** built with **Java (Swing)**, **JDBC**, and **MySQL**. It features a modern, clean dark interface using the **FlatLaf** theme, implementing solid Object-Oriented Programming (OOP) principles, relational schema optimization, and ACID-safe database transactions for issuing and returning books.

---

## 🚀 Key Features

*   **Modular OOP Design**: Decoupled MVC/DAO (Model-View-Controller / Data Access Object) architecture.
*   **Full CRUD Capabilities**: Manage the complete lifecycle of books and library members.
*   **Database Transactions (ACID)**: Core borrow/return actions are wrapped in SQL transactions to ensure stock quantities and borrow records stay synchronized without concurrency conflicts.
*   **Optimized Schema**: Includes proper foreign keys, constraints, and indexes on search-intensive fields (e.g. Title, Author, ISBN, Email, Status) to ensure fast relational query executions.
*   **Modern Desktop UI**: Styled with **FlatLaf Dark** theme for a sleek dashboard design. Contains:
    *   **Dashboard Panel**: Live visual statistics cards and a table showing pending action-required loans.
    *   **Book Catalog**: Searchable inventory table with add, edit, and delete forms.
    *   **Member Directory**: Searchable registrations directory with contact info.
    *   **Transactions History**: Log of borrowing history with search, status filters (All, Borrowed, Returned), and issue/return forms.
*   **Auto-Initialization & Mock Seeding**: Creates tables and populates sample books, members, and transactions on the first launch if the database is empty.

---

## 🛠️ Tech Stack

*   **Language**: Java (JDK 20+)
*   **Database**: MySQL (9.0+)
*   **UI Library**: Java Swing (standard) + [FlatLaf Look and Feel](https://github.com/DevChute/FlatLaf)
*   **Database Driver**: MySQL Connector/J

---

## 📂 Project Structure

```text
n1/
├── lib/
│   ├── mysql-connector-j-9.0.0.jar  (JDBC database driver)
│   └── flatlaf-3.5.jar              (Modern Swing theme)
├── db/
│   └── schema.sql                   (MySQL Schema definition)
├── src/
│   └── main/
│       └── java/
│           └── com/
│               └── library/
│                   ├── Main.java             (Main entry point)
│                   ├── config/
│                   │   └── DatabaseConnection.java (JDBC manager & DB seeder)
│                   ├── model/
│                   │   ├── Book.java         (Book entity)
│                   │   ├── Member.java       (Member entity)
│                   │   └── Transaction.java  (Transaction entity)
│                   ├── dao/
│                   │   ├── BookDAO.java      (Book CRUD operations)
│                   │   ├── MemberDAO.java    (Member CRUD operations)
│                   │   └── TransactionDAO.java (ACID borrow/return operations)
│                   └── ui/
│                       ├── DashboardFrame.java (Main sidebar navigation layout)
│                       ├── DashboardPanel.java (Metrics card overview)
│                       ├── BookPanel.java      (Book management views)
│                       ├── MemberPanel.java    (Member directory views)
│                       ├── TransactionPanel.java (Borrow/return logging views)
│                       └── component/
│                           └── StatCard.java   (Custom rounded metric component)
├── compile.sh                       (Executable compilation script)
└── run.sh                           (Executable launch script)
```

---

## ⚙️ Getting Started

### Prerequisites

1.  **Java JDK**: Ensure Java is installed (version 20 or higher recommended).
    ```bash
    java -version
    ```
2.  **MySQL Server**: Ensure MySQL is running on `localhost:3306`.
    ```bash
    mysql -u root
    ```
    *Note: The system connects to MySQL using the default user `root` with no password. This can be configured in `DatabaseConnection.java`.*

### Installation & Execution

1.  **Clone the Repository**:
    ```bash
    git clone https://github.com/your-username/library-management-system.git
    cd library-management-system
    ```

2.  **Compile the Project**:
    Make the compilation script executable and run it:
    ```bash
    chmod +x compile.sh run.sh
    ./compile.sh
    ```
    This compiles all java sources and places class files under the `bin/` directory.

3.  **Run the Application**:
    Launch the GUI desktop window:
    ```bash
    ./run.sh
    ```
    The application will automatically connect to MySQL, create the `library_db` database, initialize the tables, seed initial sample data, and open the modern Dark Dashboard UI!
