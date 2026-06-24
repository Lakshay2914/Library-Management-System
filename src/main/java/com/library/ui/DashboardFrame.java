package com.library.ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;

public class DashboardFrame extends JFrame {
    private final CardLayout cardLayout;
    private final JPanel contentPanel;
    
    // Sub-panels
    private final DashboardPanel dashboardPanel;
    private final BookPanel bookPanel;
    private final MemberPanel memberPanel;
    private final TransactionPanel transactionPanel;

    private JButton lastSelectedBtn = null;

    public DashboardFrame() {
        setTitle("Antigravity Library Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 700);
        setMinimumSize(new Dimension(900, 600));

        // Create main container with BorderLayout
        JPanel mainPanel = new JPanel(new BorderLayout());
        setContentPane(mainPanel);

        // --- SIDEBAR PANEL ---
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(new Color(30, 31, 34)); // Darker sidebar background
        sidebar.setPreferredSize(new Dimension(220, getHeight()));
        sidebar.setBorder(new EmptyBorder(20, 15, 20, 15));

        // Sidebar Title
        JLabel titleLabel = new JLabel("LMS Dashboard");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(titleLabel);
        sidebar.add(Box.createRigidArea(new Dimension(0, 30)));

        // Sidebar Buttons
        JButton dashBtn = createSidebarButton("Dashboard", "dashboard");
        JButton booksBtn = createSidebarButton("Books Management", "books");
        JButton membersBtn = createSidebarButton("Members Management", "members");
        JButton transBtn = createSidebarButton("Borrow & Return", "transactions");

        sidebar.add(dashBtn);
        sidebar.add(Box.createRigidArea(new Dimension(0, 10)));
        sidebar.add(booksBtn);
        sidebar.add(Box.createRigidArea(new Dimension(0, 10)));
        sidebar.add(membersBtn);
        sidebar.add(Box.createRigidArea(new Dimension(0, 10)));
        sidebar.add(transBtn);
        sidebar.add(Box.createVerticalGlue());

        // Footer version info
        JLabel versionLabel = new JLabel("v1.0.0");
        versionLabel.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        versionLabel.setForeground(Color.GRAY);
        versionLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(versionLabel);

        mainPanel.add(sidebar, BorderLayout.WEST);

        // --- MAIN CONTENT PANEL ---
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBorder(new EmptyBorder(10, 20, 10, 20));

        // Initialize panels (passing this frame to allow child panels to trigger global updates)
        dashboardPanel = new DashboardPanel(this);
        bookPanel = new BookPanel(this);
        memberPanel = new MemberPanel(this);
        transactionPanel = new TransactionPanel(this);

        contentPanel.add(dashboardPanel, "dashboard");
        contentPanel.add(bookPanel, "books");
        contentPanel.add(memberPanel, "members");
        contentPanel.add(transactionPanel, "transactions");

        mainPanel.add(contentPanel, BorderLayout.CENTER);

        // Select the first tab by default
        selectTab(dashBtn, "dashboard");
    }

    private JButton createSidebarButton(String text, String cardName) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        btn.setForeground(new Color(200, 200, 200));
        btn.setBackground(new Color(30, 31, 34));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setOpaque(true);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setMaximumSize(new Dimension(190, 40));
        btn.setPreferredSize(new Dimension(190, 40));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        // Styling effect for hover
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                if (btn != lastSelectedBtn) {
                    btn.setBackground(new Color(43, 45, 48));
                    btn.setForeground(Color.WHITE);
                }
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                if (btn != lastSelectedBtn) {
                    btn.setBackground(new Color(30, 31, 34));
                    btn.setForeground(new Color(200, 200, 200));
                }
            }
        });

        btn.addActionListener((ActionEvent e) -> selectTab(btn, cardName));

        return btn;
    }

    private void selectTab(JButton button, String cardName) {
        if (lastSelectedBtn != null) {
            lastSelectedBtn.setBackground(new Color(30, 31, 34));
            lastSelectedBtn.setForeground(new Color(200, 200, 200));
            lastSelectedBtn.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        }

        // Apply active button styles
        button.setBackground(new Color(53, 116, 240)); // Flat Blue active indicator
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));

        lastSelectedBtn = button;
        cardLayout.show(contentPanel, cardName);
        
        // Trigger specific panel refreshes when switching tabs
        refreshAllData();
    }

    public void refreshAllData() {
        dashboardPanel.refreshData();
        bookPanel.refreshData();
        memberPanel.refreshData();
        transactionPanel.refreshData();
    }
}
