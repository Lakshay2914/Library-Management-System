package com.library.ui;

import com.library.dao.BookDAO;
import com.library.dao.MemberDAO;
import com.library.dao.TransactionDAO;
import com.library.model.Book;
import com.library.model.Member;
import com.library.model.Transaction;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

public class TransactionPanel extends JPanel {
    private final DashboardFrame parentFrame;
    private final TransactionDAO transactionDAO = new TransactionDAO();
    private final BookDAO bookDAO = new BookDAO();
    private final MemberDAO memberDAO = new MemberDAO();

    private JTable transTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;
    private JComboBox<String> filterCombo;

    public TransactionPanel(DashboardFrame parentFrame) {
        this.parentFrame = parentFrame;
        setLayout(new BorderLayout(0, 15));
        setOpaque(false);
        setBorder(new EmptyBorder(10, 0, 10, 0));

        // --- HEADER ---
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);

        JLabel headerTitle = new JLabel("Borrow & Return Transactions");
        headerTitle.setFont(new Font("Segoe UI", Font.BOLD, 24));
        headerTitle.setForeground(Color.WHITE);

        JLabel headerSub = new JLabel("Issue books to members, record returns, view borrow logs, and identify overdue copies.");
        headerSub.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        headerSub.setForeground(Color.LIGHT_GRAY);

        headerPanel.add(headerTitle, BorderLayout.NORTH);
        headerPanel.add(headerSub, BorderLayout.SOUTH);
        add(headerPanel, BorderLayout.NORTH);

        // --- CONTROL BAR ---
        JPanel controlBar = new JPanel(new BorderLayout(15, 0));
        controlBar.setOpaque(false);

        // Search & Filter Panel
        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        leftPanel.setOpaque(false);

        searchField = new JTextField(15);
        searchField.putClientProperty("JTextField.placeholderText", "Search by Book, Member...");
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        searchField.setPreferredSize(new Dimension(200, 32));
        searchField.addActionListener(e -> performSearchAndFilter());

        filterCombo = new JComboBox<>(new String[]{"All Records", "Borrowed (Active)", "Returned (History)"});
        filterCombo.setPreferredSize(new Dimension(150, 32));
        filterCombo.addActionListener(e -> performSearchAndFilter());

        JButton searchBtn = new JButton("Search");
        searchBtn.setPreferredSize(new Dimension(80, 32));
        searchBtn.addActionListener(e -> performSearchAndFilter());

        leftPanel.add(searchField);
        leftPanel.add(filterCombo);
        leftPanel.add(searchBtn);

        // Actions Panel
        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        rightPanel.setOpaque(false);

        JButton borrowBtn = new JButton("Borrow Book");
        borrowBtn.setBackground(new Color(53, 116, 240)); // Blue
        borrowBtn.setForeground(Color.WHITE);
        borrowBtn.setPreferredSize(new Dimension(130, 32));
        borrowBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        borrowBtn.addActionListener(e -> showBorrowDialog());

        JButton returnBtn = new JButton("Return Selected Book");
        returnBtn.setBackground(new Color(46, 125, 50)); // Green
        returnBtn.setForeground(Color.WHITE);
        returnBtn.setPreferredSize(new Dimension(180, 32));
        returnBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        returnBtn.addActionListener(e -> handleReturnBook());

        rightPanel.add(borrowBtn);
        rightPanel.add(returnBtn);

        controlBar.add(leftPanel, BorderLayout.WEST);
        controlBar.add(rightPanel, BorderLayout.EAST);
        add(controlBar, BorderLayout.NORTH);

        // --- TRANSACTIONS TABLE ---
        String[] columns = {"ID", "Book Title", "Member Name", "Borrow Date", "Due Date", "Return Date", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        transTable = new JTable(tableModel);
        transTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        transTable.setRowHeight(25);
        transTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        transTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scrollPane = new JScrollPane(transTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(60, 60, 60)));
        add(scrollPane, BorderLayout.CENTER);
    }

    private void performSearchAndFilter() {
        String query = searchField.getText().trim();
        String filter = (String) filterCombo.getSelectedItem();

        tableModel.setRowCount(0);
        List<Transaction> transactions;
        if (query.isEmpty()) {
            transactions = transactionDAO.getAllTransactions();
        } else {
            transactions = transactionDAO.searchTransactions(query);
        }

        // Apply drop down filter
        if ("Borrowed (Active)".equals(filter)) {
            transactions = transactions.stream()
                    .filter(t -> "BORROWED".equals(t.getStatus()))
                    .collect(Collectors.toList());
        } else if ("Returned (History)".equals(filter)) {
            transactions = transactions.stream()
                    .filter(t -> "RETURNED".equals(t.getStatus()))
                    .collect(Collectors.toList());
        }

        for (Transaction t : transactions) {
            String retDateStr = (t.getReturnDate() != null) ? t.getReturnDate().toString() : "-";
            String status = t.isOverdue() ? "OVERDUE" : t.getStatus();
            tableModel.addRow(new Object[]{
                    t.getId(),
                    t.getBookTitle(),
                    t.getMemberName(),
                    t.getBorrowDate().toString(),
                    t.getDueDate().toString(),
                    retDateStr,
                    status
            });
        }
    }

    public void refreshData() {
        // Keeps search field and filters active while refreshing
        performSearchAndFilter();
    }

    private void handleReturnBook() {
        int selectedRow = transTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select an active borrow record to return.", "No Row Selected", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int transId = (int) transTable.getValueAt(selectedRow, 0);
        String status = (String) transTable.getValueAt(selectedRow, 6);

        if ("RETURNED".equals(status)) {
            JOptionPane.showMessageDialog(this, "This book has already been returned.", "Already Returned", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int response = JOptionPane.showConfirmDialog(
                this,
                "Confirm return of book for transaction ID " + transId + "?",
                "Confirm Return",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );

        if (response == JOptionPane.YES_OPTION) {
            if (transactionDAO.returnBook(transId)) {
                JOptionPane.showMessageDialog(this, "Book returned successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
                parentFrame.refreshAllData();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to register book return.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void showBorrowDialog() {
        List<Book> availableBooks = bookDAO.getAllBooks().stream()
                .filter(b -> b.getAvailableQuantity() > 0)
                .collect(Collectors.toList());

        List<Member> members = memberDAO.getAllMembers();

        if (availableBooks.isEmpty()) {
            JOptionPane.showMessageDialog(this, "There are no books currently available in stock to borrow.", "No Copies Available", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (members.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No registered members found. Please register members first.", "No Members Registered", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JDialog dialog = new JDialog(parentFrame, "Issue Book to Member", true);
        dialog.setSize(420, 260);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(new EmptyBorder(15, 20, 15, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Custom Helper classes for ComboBox items
        class BookComboItem {
            final int id;
            final String displayText;
            BookComboItem(Book b) {
                this.id = b.getId();
                this.displayText = b.getTitle() + " (" + b.getAvailableQuantity() + " left)";
            }
            @Override public String toString() { return displayText; }
        }

        class MemberComboItem {
            final int id;
            final String name;
            MemberComboItem(Member m) {
                this.id = m.getId();
                this.name = m.getName() + " (ID: " + m.getId() + ")";
            }
            @Override public String toString() { return name; }
        }

        JLabel bookLbl = new JLabel("Select Book:");
        JComboBox<BookComboItem> bookCombo = new JComboBox<>();
        for (Book b : availableBooks) {
            bookCombo.addItem(new BookComboItem(b));
        }

        JLabel memberLbl = new JLabel("Select Member:");
        JComboBox<MemberComboItem> memberCombo = new JComboBox<>();
        for (Member m : members) {
            memberCombo.addItem(new MemberComboItem(m));
        }

        JLabel dateLbl = new JLabel("Due Date:");
        // Default due date: 14 days from now
        LocalDate defaultDueDate = LocalDate.now().plusDays(14);
        Date defaultDateVal = Date.from(defaultDueDate.atStartOfDay(ZoneId.systemDefault()).toInstant());
        
        SpinnerDateModel dateModel = new SpinnerDateModel(defaultDateVal, null, null, java.util.Calendar.DAY_OF_MONTH);
        JSpinner dateSpinner = new JSpinner(dateModel);
        JSpinner.DateEditor dateEditor = new JSpinner.DateEditor(dateSpinner, "yyyy-MM-dd");
        dateSpinner.setEditor(dateEditor);

        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(bookLbl, gbc);
        gbc.gridx = 1;
        formPanel.add(bookCombo, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(memberLbl, gbc);
        gbc.gridx = 1;
        formPanel.add(memberCombo, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(dateLbl, gbc);
        gbc.gridx = 1;
        formPanel.add(dateSpinner, gbc);

        dialog.add(formPanel, BorderLayout.CENTER);

        // Buttons Panel
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        JButton issueBtn = new JButton("Issue Book");
        issueBtn.setBackground(new Color(53, 116, 240));
        issueBtn.setForeground(Color.WHITE);
        JButton cancelBtn = new JButton("Cancel");

        issueBtn.addActionListener(e -> {
            BookComboItem selectedBook = (BookComboItem) bookCombo.getSelectedItem();
            MemberComboItem selectedMember = (MemberComboItem) memberCombo.getSelectedItem();
            Date spinnerDate = (Date) dateSpinner.getValue();
            LocalDate dueDate = spinnerDate.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();

            if (dueDate.isBefore(LocalDate.now())) {
                JOptionPane.showMessageDialog(dialog, "Due date cannot be in the past.", "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (selectedBook != null && selectedMember != null) {
                if (transactionDAO.borrowBook(selectedBook.id, selectedMember.id, dueDate)) {
                    dialog.dispose();
                    parentFrame.refreshAllData();
                } else {
                    JOptionPane.showMessageDialog(dialog, "Failed to issue book. The book might have run out of copies.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        cancelBtn.addActionListener(e -> dialog.dispose());

        btnPanel.add(issueBtn);
        btnPanel.add(cancelBtn);
        dialog.add(btnPanel, BorderLayout.SOUTH);

        dialog.setVisible(true);
    }
}
