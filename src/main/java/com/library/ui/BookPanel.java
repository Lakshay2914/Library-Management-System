package com.library.ui;

import com.library.dao.BookDAO;
import com.library.model.Book;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.List;

public class BookPanel extends JPanel {
    private final DashboardFrame parentFrame;
    private final BookDAO bookDAO = new BookDAO();
    
    private JTable booksTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;

    public BookPanel(DashboardFrame parentFrame) {
        this.parentFrame = parentFrame;
        setLayout(new BorderLayout(0, 15));
        setOpaque(false);
        setBorder(new EmptyBorder(10, 0, 10, 0));

        // --- HEADER ---
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        
        JLabel headerTitle = new JLabel("Book Catalog Management");
        headerTitle.setFont(new Font("Segoe UI", Font.BOLD, 24));
        headerTitle.setForeground(Color.WHITE);
        
        JLabel headerSub = new JLabel("View, search, add, edit, or remove books from the library inventory.");
        headerSub.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        headerSub.setForeground(Color.LIGHT_GRAY);

        headerPanel.add(headerTitle, BorderLayout.NORTH);
        headerPanel.add(headerSub, BorderLayout.SOUTH);
        add(headerPanel, BorderLayout.NORTH);

        // --- CONTROL BAR (Search & Buttons) ---
        JPanel controlBar = new JPanel(new BorderLayout(15, 0));
        controlBar.setOpaque(false);

        // Search Panel
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        searchPanel.setOpaque(false);
        
        searchField = new JTextField(20);
        searchField.putClientProperty("JTextField.placeholderText", "Search by Title, Author, ISBN, Genre...");
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        searchField.setPreferredSize(new Dimension(300, 32));
        
        // Live search on typing
        searchField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                performSearch();
            }
        });

        JButton searchBtn = new JButton("Search");
        searchBtn.setPreferredSize(new Dimension(80, 32));
        searchBtn.addActionListener(e -> performSearch());

        JButton clearBtn = new JButton("Clear");
        clearBtn.setPreferredSize(new Dimension(70, 32));
        clearBtn.addActionListener(e -> {
            searchField.setText("");
            refreshData();
        });

        searchPanel.add(searchField);
        searchPanel.add(Box.createRigidArea(new Dimension(5, 0)));
        searchPanel.add(searchBtn);
        searchPanel.add(Box.createRigidArea(new Dimension(5, 0)));
        searchPanel.add(clearBtn);

        // Action Buttons Panel
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actionPanel.setOpaque(false);

        JButton addBtn = new JButton("Add New Book");
        addBtn.setBackground(new Color(46, 125, 50)); // Green
        addBtn.setForeground(Color.WHITE);
        addBtn.setPreferredSize(new Dimension(130, 32));
        addBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        addBtn.addActionListener(e -> showBookFormDialog(null));

        JButton editBtn = new JButton("Edit Selected");
        editBtn.setBackground(new Color(25, 118, 210)); // Blue
        editBtn.setForeground(Color.WHITE);
        editBtn.setPreferredSize(new Dimension(120, 32));
        editBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        editBtn.addActionListener(e -> {
            int selectedRow = booksTable.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this, "Please select a book to edit.", "No Book Selected", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int bookId = (int) booksTable.getValueAt(selectedRow, 0);
            Book book = bookDAO.getBookById(bookId);
            if (book != null) {
                showBookFormDialog(book);
            }
        });

        JButton deleteBtn = new JButton("Delete Selected");
        deleteBtn.setBackground(new Color(198, 40, 40)); // Red
        deleteBtn.setForeground(Color.WHITE);
        deleteBtn.setPreferredSize(new Dimension(130, 32));
        deleteBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        deleteBtn.addActionListener(e -> {
            int selectedRow = booksTable.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this, "Please select a book to delete.", "No Book Selected", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int bookId = (int) booksTable.getValueAt(selectedRow, 0);
            String title = (String) booksTable.getValueAt(selectedRow, 1);
            
            int response = JOptionPane.showConfirmDialog(
                    this,
                    "Are you sure you want to delete book '" + title + "'?\nThis will also delete all associated borrow history.",
                    "Confirm Deletion",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE
            );

            if (response == JOptionPane.YES_OPTION) {
                if (bookDAO.deleteBook(bookId)) {
                    JOptionPane.showMessageDialog(this, "Book deleted successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
                    parentFrame.refreshAllData();
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to delete book.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        actionPanel.add(addBtn);
        actionPanel.add(editBtn);
        actionPanel.add(deleteBtn);

        controlBar.add(searchPanel, BorderLayout.WEST);
        controlBar.add(actionPanel, BorderLayout.EAST);
        add(controlBar, BorderLayout.NORTH);

        // --- BOOK TABLE ---
        String[] columns = {"ID", "Title", "Author", "ISBN", "Genre", "Total Qty", "Available Qty"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        booksTable = new JTable(tableModel);
        booksTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        booksTable.setRowHeight(25);
        booksTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        booksTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scrollPane = new JScrollPane(booksTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(60, 60, 60)));
        add(scrollPane, BorderLayout.CENTER);
    }

    private void performSearch() {
        String query = searchField.getText().trim();
        if (query.isEmpty()) {
            refreshData();
            return;
        }

        tableModel.setRowCount(0);
        List<Book> searchResults = bookDAO.searchBooks(query);
        for (Book b : searchResults) {
            tableModel.addRow(new Object[]{
                    b.getId(),
                    b.getTitle(),
                    b.getAuthor(),
                    b.getIsbn(),
                    b.getGenre(),
                    b.getQuantity(),
                    b.getAvailableQuantity()
            });
        }
    }

    public void refreshData() {
        tableModel.setRowCount(0);
        List<Book> books = bookDAO.getAllBooks();
        for (Book b : books) {
            tableModel.addRow(new Object[]{
                    b.getId(),
                    b.getTitle(),
                    b.getAuthor(),
                    b.getIsbn(),
                    b.getGenre(),
                    b.getQuantity(),
                    b.getAvailableQuantity()
            });
        }
    }

    private void showBookFormDialog(Book book) {
        boolean isEdit = (book != null);
        JDialog dialog = new JDialog(parentFrame, isEdit ? "Edit Book" : "Add Book", true);
        dialog.setSize(400, 320);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(new EmptyBorder(15, 20, 15, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Labels & Fields
        JLabel titleLbl = new JLabel("Title:");
        JTextField titleTxt = new JTextField(15);
        
        JLabel authorLbl = new JLabel("Author:");
        JTextField authorTxt = new JTextField(15);
        
        JLabel isbnLbl = new JLabel("ISBN:");
        JTextField isbnTxt = new JTextField(15);
        
        JLabel genreLbl = new JLabel("Genre:");
        JTextField genreTxt = new JTextField(15);
        
        JLabel qtyLbl = new JLabel("Total Quantity:");
        JSpinner qtySpinner = new JSpinner(new SpinnerNumberModel(1, 1, 1000, 1));

        // Populate fields if editing
        if (isEdit) {
            titleTxt.setText(book.getTitle());
            authorTxt.setText(book.getAuthor());
            isbnTxt.setText(book.getIsbn());
            genreTxt.setText(book.getGenre());
            qtySpinner.setValue(book.getQuantity());
        }

        // Layout construction
        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(titleLbl, gbc);
        gbc.gridx = 1;
        formPanel.add(titleTxt, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(authorLbl, gbc);
        gbc.gridx = 1;
        formPanel.add(authorTxt, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(isbnLbl, gbc);
        gbc.gridx = 1;
        formPanel.add(isbnTxt, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        formPanel.add(genreLbl, gbc);
        gbc.gridx = 1;
        formPanel.add(genreTxt, gbc);

        gbc.gridx = 0; gbc.gridy = 4;
        formPanel.add(qtyLbl, gbc);
        gbc.gridx = 1;
        formPanel.add(qtySpinner, gbc);

        dialog.add(formPanel, BorderLayout.CENTER);

        // Buttons Action Bar
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        JButton saveBtn = new JButton(isEdit ? "Update" : "Save");
        saveBtn.setBackground(new Color(53, 116, 240));
        saveBtn.setForeground(Color.WHITE);
        
        JButton cancelBtn = new JButton("Cancel");

        saveBtn.addActionListener(e -> {
            // Validation
            String title = titleTxt.getText().trim();
            String author = authorTxt.getText().trim();
            String isbn = isbnTxt.getText().trim();
            String genre = genreTxt.getText().trim();
            int qty = (int) qtySpinner.getValue();

            if (title.isEmpty() || author.isEmpty() || isbn.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Title, Author, and ISBN are required fields.", "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (isEdit) {
                book.setTitle(title);
                book.setAuthor(author);
                book.setIsbn(isbn);
                book.setGenre(genre);
                book.setQuantity(qty);

                if (bookDAO.updateBook(book)) {
                    dialog.dispose();
                    parentFrame.refreshAllData();
                } else {
                    JOptionPane.showMessageDialog(dialog, "Failed to update book. Make sure the ISBN is unique.", "Database Error", JOptionPane.ERROR_MESSAGE);
                }
            } else {
                Book newBook = new Book(title, author, isbn, genre, qty);
                if (bookDAO.addBook(newBook)) {
                    dialog.dispose();
                    parentFrame.refreshAllData();
                } else {
                    JOptionPane.showMessageDialog(dialog, "Failed to add book. Make sure the ISBN is unique.", "Database Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        cancelBtn.addActionListener(e -> dialog.dispose());

        btnPanel.add(saveBtn);
        btnPanel.add(cancelBtn);
        dialog.add(btnPanel, BorderLayout.SOUTH);

        dialog.setVisible(true);
    }
}
