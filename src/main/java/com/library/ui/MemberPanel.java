package com.library.ui;

import com.library.dao.MemberDAO;
import com.library.model.Member;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.time.LocalDate;
import java.util.List;

public class MemberPanel extends JPanel {
    private final DashboardFrame parentFrame;
    private final MemberDAO memberDAO = new MemberDAO();

    private JTable membersTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;

    public MemberPanel(DashboardFrame parentFrame) {
        this.parentFrame = parentFrame;
        setLayout(new BorderLayout(0, 15));
        setOpaque(false);
        setBorder(new EmptyBorder(10, 0, 10, 0));

        // --- HEADER ---
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);

        JLabel headerTitle = new JLabel("Library Member Directory");
        headerTitle.setFont(new Font("Segoe UI", Font.BOLD, 24));
        headerTitle.setForeground(Color.WHITE);

        JLabel headerSub = new JLabel("Manage library registrations, track contact details, and view registration dates.");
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
        searchField.putClientProperty("JTextField.placeholderText", "Search by Name, Email, Phone...");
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

        JButton addBtn = new JButton("Register Member");
        addBtn.setBackground(new Color(46, 125, 50)); // Green
        addBtn.setForeground(Color.WHITE);
        addBtn.setPreferredSize(new Dimension(140, 32));
        addBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        addBtn.addActionListener(e -> showMemberFormDialog(null));

        JButton editBtn = new JButton("Edit Selected");
        editBtn.setBackground(new Color(25, 118, 210)); // Blue
        editBtn.setForeground(Color.WHITE);
        editBtn.setPreferredSize(new Dimension(120, 32));
        editBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        editBtn.addActionListener(e -> {
            int selectedRow = membersTable.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this, "Please select a member to edit.", "No Member Selected", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int memberId = (int) membersTable.getValueAt(selectedRow, 0);
            Member member = memberDAO.getMemberById(memberId);
            if (member != null) {
                showMemberFormDialog(member);
            }
        });

        JButton deleteBtn = new JButton("Remove Selected");
        deleteBtn.setBackground(new Color(198, 40, 40)); // Red
        deleteBtn.setForeground(Color.WHITE);
        deleteBtn.setPreferredSize(new Dimension(140, 32));
        deleteBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        deleteBtn.addActionListener(e -> {
            int selectedRow = membersTable.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this, "Please select a member to remove.", "No Member Selected", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int memberId = (int) membersTable.getValueAt(selectedRow, 0);
            String name = (String) membersTable.getValueAt(selectedRow, 1);

            int response = JOptionPane.showConfirmDialog(
                    this,
                    "Are you sure you want to remove member '" + name + "'?\nThis will also delete all their borrow history records.",
                    "Confirm Deletion",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE
            );

            if (response == JOptionPane.YES_OPTION) {
                if (memberDAO.deleteMember(memberId)) {
                    JOptionPane.showMessageDialog(this, "Member removed successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
                    parentFrame.refreshAllData();
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to remove member.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        actionPanel.add(addBtn);
        actionPanel.add(editBtn);
        actionPanel.add(deleteBtn);

        controlBar.add(searchPanel, BorderLayout.WEST);
        controlBar.add(actionPanel, BorderLayout.EAST);
        add(controlBar, BorderLayout.NORTH);

        // --- MEMBERS TABLE ---
        String[] columns = {"ID", "Name", "Email", "Phone", "Registration Date"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        membersTable = new JTable(tableModel);
        membersTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        membersTable.setRowHeight(25);
        membersTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        membersTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scrollPane = new JScrollPane(membersTable);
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
        List<Member> searchResults = memberDAO.searchMembers(query);
        for (Member m : searchResults) {
            tableModel.addRow(new Object[]{
                    m.getId(),
                    m.getName(),
                    m.getEmail(),
                    m.getPhone(),
                    m.getJoinedDate().toString()
            });
        }
    }

    public void refreshData() {
        tableModel.setRowCount(0);
        List<Member> members = memberDAO.getAllMembers();
        for (Member m : members) {
            tableModel.addRow(new Object[]{
                    m.getId(),
                    m.getName(),
                    m.getEmail(),
                    m.getPhone(),
                    m.getJoinedDate().toString()
            });
        }
    }

    private void showMemberFormDialog(Member member) {
        boolean isEdit = (member != null);
        JDialog dialog = new JDialog(parentFrame, isEdit ? "Edit Member Details" : "Register New Member", true);
        dialog.setSize(380, 260);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(new EmptyBorder(15, 20, 15, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Labels & Fields
        JLabel nameLbl = new JLabel("Full Name:");
        JTextField nameTxt = new JTextField(15);

        JLabel emailLbl = new JLabel("Email Address:");
        JTextField emailTxt = new JTextField(15);

        JLabel phoneLbl = new JLabel("Phone Number:");
        JTextField phoneTxt = new JTextField(15);

        // Populate fields if editing
        if (isEdit) {
            nameTxt.setText(member.getName());
            emailTxt.setText(member.getEmail());
            phoneTxt.setText(member.getPhone());
        }

        // Layout construction
        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(nameLbl, gbc);
        gbc.gridx = 1;
        formPanel.add(nameTxt, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(emailLbl, gbc);
        gbc.gridx = 1;
        formPanel.add(emailTxt, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(phoneLbl, gbc);
        gbc.gridx = 1;
        formPanel.add(phoneTxt, gbc);

        dialog.add(formPanel, BorderLayout.CENTER);

        // Buttons Action Bar
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        JButton saveBtn = new JButton(isEdit ? "Update" : "Register");
        saveBtn.setBackground(new Color(53, 116, 240));
        saveBtn.setForeground(Color.WHITE);

        JButton cancelBtn = new JButton("Cancel");

        saveBtn.addActionListener(e -> {
            String name = nameTxt.getText().trim();
            String email = emailTxt.getText().trim();
            String phone = phoneTxt.getText().trim();

            if (name.isEmpty() || email.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Name and Email are required fields.", "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Simple email validation
            if (!email.contains("@") || !email.contains(".")) {
                JOptionPane.showMessageDialog(dialog, "Please enter a valid email address.", "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (isEdit) {
                member.setName(name);
                member.setEmail(email);
                member.setPhone(phone);

                if (memberDAO.updateMember(member)) {
                    dialog.dispose();
                    parentFrame.refreshAllData();
                } else {
                    JOptionPane.showMessageDialog(dialog, "Failed to update member. Email must be unique.", "Database Error", JOptionPane.ERROR_MESSAGE);
                }
            } else {
                Member newMember = new Member(name, email, phone, LocalDate.now());
                if (memberDAO.addMember(newMember)) {
                    dialog.dispose();
                    parentFrame.refreshAllData();
                } else {
                    JOptionPane.showMessageDialog(dialog, "Failed to register member. Email must be unique.", "Database Error", JOptionPane.ERROR_MESSAGE);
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
