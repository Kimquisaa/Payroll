
package com.abccompany;

import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame {

    private JTextField userID;
    private JPasswordField password;
    private JComboBox<String> userType;

    public LoginFrame() {

        setTitle("ABC Company Payroll System");

        setSize(450, 350);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridLayout(5, 2, 10, 10));

        panel.setBorder(
            BorderFactory.createEmptyBorder(30, 30, 30, 30)
        );

        JLabel title = new JLabel(
            "ABC COMPANY PAYROLL LOGIN"
        );

        userID = new JTextField();

        password = new JPasswordField();

        userType = new JComboBox<>(
            new String[]{"Admin", "Employee"}
        );

        JButton loginButton = new JButton("Login");

        JButton exitButton = new JButton("Exit");

        panel.add(title);
        panel.add(new JLabel(""));

        panel.add(new JLabel("User ID:"));
        panel.add(userID);

        panel.add(new JLabel("Password:"));
        panel.add(password);

        panel.add(new JLabel("User Type:"));
        panel.add(userType);

        panel.add(loginButton);
        panel.add(exitButton);

        add(panel);

        loginButton.addActionListener(e -> login());

        exitButton.addActionListener(e ->
            System.exit(0)
        );
    }

    private void login() {

        String id = userID.getText().trim();

        String pass =
            new String(password.getPassword());

        String type =
            userType.getSelectedItem().toString();

        String[] result =
            Database.authenticate(id, pass, type);

        if (result == null) {

            JOptionPane.showMessageDialog(
                this,
                "Invalid User ID or Password."
            );

            return;
        }

        dispose();

        if (type.equals("Admin")) {

            new AdminDashboard().setVisible(true);

        } else {

            int employeeID = Integer.parseInt(result[1]);

            new EmployeeDashboard(employeeID).setVisible(true);
        }
    }
}
