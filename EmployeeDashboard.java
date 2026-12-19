
package com.abccompany;

import javax.swing.*;
import java.awt.*;

public class EmployeeDashboard extends JFrame {

    private int employeeID;

    public EmployeeDashboard(int employeeID) {

        this.employeeID = employeeID;

        setTitle("ABC Company - Employee Dashboard");

        setSize(550, 350);

        setLocationRelativeTo(null);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel panel = new JPanel(
            new GridLayout(4, 1, 15, 15)
        );

        panel.setBorder(
            BorderFactory.createEmptyBorder(40, 100, 40, 100)
        );

        JLabel title = new JLabel(
            "EMPLOYEE SELF-SERVICE",
            SwingConstants.CENTER
        );

        JButton timeEntry =
            new JButton("Enter Hours and PTO");

        JButton payInfo =
            new JButton("View Pay Information");

        JButton logout =
            new JButton("Logout");

        panel.add(title);
        panel.add(timeEntry);
        panel.add(payInfo);
        panel.add(logout);

        timeEntry.addActionListener(e ->
            new TimeEntryScreen(employeeID).setVisible(true)
        );

        payInfo.addActionListener(e ->
            JOptionPane.showMessageDialog(
                this,
                "Contact HR for your finalized paycheck information."
            )
        );

        logout.addActionListener(e -> {

            dispose();

            new LoginFrame().setVisible(true);
        });

        add(panel);
    }
}
