package com.library;

import com.formdev.flatlaf.FlatDarkLaf;
import com.library.config.DatabaseConnection;
import com.library.ui.DashboardFrame;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        // Initialize MySQL Database tables & seed mock data on first launch
        DatabaseConnection.initializeDatabase();

        // Configure modern FlatLaf Dark theme
        try {
            UIManager.setLookAndFeel(new FlatDarkLaf());
        } catch (Exception e) {
            System.err.println("Failed to apply FlatLaf theme. Falling back to default.");
        }

        // Start the desktop UI
        SwingUtilities.invokeLater(() -> {
            DashboardFrame frame = new DashboardFrame();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}
