
package com.abccompany;

import javax.swing.SwingUtilities;

public class Main {

    public static void main(String[] args) {

        // Initialize database
        Database.initialize();

        // Open application
        SwingUtilities.invokeLater(() -> {
            LoginFrame login = new LoginFrame();
            login.setVisible(true);
        });
    }
}
