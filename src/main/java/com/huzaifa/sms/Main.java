package com.huzaifa.sms;

import com.huzaifa.sms.db.DatabaseManager;
import com.huzaifa.sms.ui.MainFrame;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        // Force the DB connection + schema creation up front so any
        // startup failure shows a clear dialog instead of a silent crash.
        try {
            DatabaseManager.getConnection();
        } catch (RuntimeException e) {
            JOptionPane.showMessageDialog(null,
                    "Could not initialize database:\n" + e.getMessage(),
                    "Startup Error", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }

        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
                // fall back to default look and feel
            }
            new MainFrame().setVisible(true);
        });

        Runtime.getRuntime().addShutdownHook(new Thread(DatabaseManager::close));
    }
}
