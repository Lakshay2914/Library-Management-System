package com.library.ui;

import com.library.dao.BookDAO;
import com.library.dao.MemberDAO;
import com.library.dao.TransactionDAO;
import com.library.model.Transaction;
import com.library.ui.component.StatCard;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.stream.Collectors;

public class DashboardPanel extends JPanel {
    private final DashboardFrame parentFrame;
    private final BookDAO bookDAO = new BookDAO();
    private final MemberDAO memberDAO = new MemberDAO();
    private final TransactionDAO transactionDAO = new TransactionDAO();

    // Stats card components
    private StatCard uniqueBooksCard;
    private StatCard totalCopiesCard;
    private StatCard membersCard;
    private StatCard activeLoansCard;
    private StatCard overdueCard;

    // Active loans table components
    private JTable activeLoansTable;
    private DefaultTableModel tableModel;

    public DashboardPanel(DashboardFrame parentFrame) {
        this.parentFrame = parentFrame;
        setLayout(new BorderLayout(0, 20));
        setOpaque(false);
        setBorder(new EmptyBorder(10, 0, 10, 0));

        // --- HEADER ---
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        
        JLabel headerTitle = new JLabel("Library Analytics & Overview");
        headerTitle.setFont(new Font("Segoe UI", Font.BOLD, 24));
        headerTitle.setForeground(Color.WHITE);
        
        JLabel headerSub = new JLabel("Real-time library stock, member registrations, and borrowing tracking.");
        headerSub.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        headerSub.setForeground(Color.LIGHT_GRAY);

        headerPanel.add(headerTitle, BorderLayout.NORTH);
        headerPanel.add(headerSub, BorderLayout.SOUTH);
        add(headerPanel, BorderLayout.NORTH);

        // --- STATS CARDS PANEL ---
        JPanel statsPanel = new JPanel(new GridLayout(1, 5, 12, 0));
        statsPanel.setOpaque(false);

        uniqueBooksCard = new StatCard("Unique Titles", "0", new Color(41, 121, 255, 35), new Color(41, 121, 255));
        totalCopiesCard = new StatCard("Total Copies", "0", new Color(0, 200, 83, 35), new Color(0, 200, 83));
        membersCard = new StatCard("Registered Members", "0", new Color(170, 0, 255, 35), new Color(170, 0, 255));
        activeLoansCard = new StatCard("Active Borrowings", "0", new Color(255, 171, 0, 35), new Color(255, 171, 0));
        overdueCard = new StatCard("Overdue Books", "0", new Color(255, 23, 68, 35), new Color(255, 23, 68));

        statsPanel.add(uniqueBooksCard);
        statsPanel.add(totalCopiesCard);
        statsPanel.add(membersCard);
        statsPanel.add(activeLoansCard);
        statsPanel.add(overdueCard);

        // --- TABLE PANEL FOR ACTIVE LOANS ---
        JPanel tableContainer = new JPanel(new BorderLayout(0, 10));
        tableContainer.setOpaque(false);

        JLabel tableTitle = new JLabel("Pending Borrow Records (Action Required)");
        tableTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        tableTitle.setForeground(Color.WHITE);
        tableContainer.add(tableTitle, BorderLayout.NORTH);

        // Set up active loans table
        String[] columns = {"ID", "Book Name", "Borrower", "Borrow Date", "Due Date", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // read-only table
            }
        };

        activeLoansTable = new JTable(tableModel);
        activeLoansTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        activeLoansTable.setRowHeight(25);
        activeLoansTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        
        JScrollPane scrollPane = new JScrollPane(activeLoansTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(60, 60, 60)));
        tableContainer.add(scrollPane, BorderLayout.CENTER);

        // Combine cards & table in center
        JPanel centerPanel = new JPanel(new BorderLayout(0, 25));
        centerPanel.setOpaque(false);
        centerPanel.add(statsPanel, BorderLayout.NORTH);
        centerPanel.add(tableContainer, BorderLayout.CENTER);

        add(centerPanel, BorderLayout.CENTER);
    }

    public void refreshData() {
        // Refresh Stat Cards
        uniqueBooksCard.setValue(String.valueOf(bookDAO.getUniqueBooksCount()));
        totalCopiesCard.setValue(String.valueOf(bookDAO.getTotalBooksCount()));
        membersCard.setValue(String.valueOf(memberDAO.getMembersCount()));
        
        int borrowedCount = transactionDAO.getBorrowedCount();
        int overdueCount = transactionDAO.getOverdueCount();
        
        activeLoansCard.setValue(String.valueOf(borrowedCount));
        overdueCard.setValue(String.valueOf(overdueCount));

        // Refresh Active Loans Table
        tableModel.setRowCount(0);
        List<Transaction> allTrans = transactionDAO.getAllTransactions();
        List<Transaction> activeTrans = allTrans.stream()
                .filter(t -> "BORROWED".equals(t.getStatus()))
                .collect(Collectors.toList());

        for (Transaction t : activeTrans) {
            String status = t.isOverdue() ? "OVERDUE" : "BORROWED";
            tableModel.addRow(new Object[]{
                    t.getId(),
                    t.getBookTitle(),
                    t.getMemberName(),
                    t.getBorrowDate().toString(),
                    t.getDueDate().toString(),
                    status
            });
        }
    }
}
