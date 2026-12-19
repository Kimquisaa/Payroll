
package com.abccompany;

import javax.swing.*;
import java.awt.*;

public class AdminDashboard extends JFrame {

    public AdminDashboard() {

        setTitle("ABC Company - Admin Dashboard");

        setSize(650, 450);

        setLocationRelativeTo(null);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel panel = new JPanel(
            new GridLayout(7, 1, 12, 12)
        );

        panel.setBorder(
            BorderFactory.createEmptyBorder(30, 100, 30, 100)
        );

        JLabel title = new JLabel(
            "ADMINISTRATOR DASHBOARD",
            SwingConstants.CENTER
        );

        JButton employees =
            new JButton("Employee Management");

        JButton salary =
            new JButton("Salary Information");

        JButton payroll =
            new JButton("Calculate Payroll");

        JButton reports =
            new JButton("Payroll Reports");

        JButton logout =
            new JButton("Logout");

        panel.add(title);
        panel.add(employees);
        panel.add(salary);
        panel.add(payroll);
        panel.add(reports);
        panel.add(logout);

        employees.addActionListener(e ->
            new EmployeeManagement().setVisible(true)
        );

        salary.addActionListener(e ->
            new SalaryScreen().setVisible(true)
        );

        payroll.addActionListener(e ->
            new PayrollCalculator().setVisible(true)
        );

        reports.addActionListener(e ->
            new PayrollReport().setVisible(true)
        );

        logout.addActionListener(e -> {

            dispose();

            new LoginFrame().setVisible(true);
        });

        add(panel);
    }
}
