package com.vehiclerental;

import com.vehiclerental.services.DemoDataSeeder;
import com.vehiclerental.ui.frames.LoginFrame;
import com.vehiclerental.ui.theme.AutoWorldTheme;

import javax.swing.*;

public class Main {

    public static void main(String[] args) {
        AutoWorldTheme.setup();

        try {
            new DemoDataSeeder().seedIfEmpty();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null,
                "Database initialization failed:\n" + e.getMessage(),
                "AutoWorld Startup Error",
                JOptionPane.ERROR_MESSAGE);
            return;
        }

        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}