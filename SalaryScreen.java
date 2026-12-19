
package com.abccompany;

import javax.swing.*;
import java.awt.*;

public class SalaryScreen extends JFrame {

    private JTextArea display;

    public SalaryScreen() {

        setTitle("ABC Company - Salary Information");

        setSize(750, 450);

        setLocationRelativeTo(null);

        setLayout(new BorderLayout());

        JLabel title = new JLabel(
            "EMPLOYEE SALARY INFORMATION",
            SwingConstants.CENTER
        );

        display = new JTextArea();

        display.setEditable(false);

        JButton refresh = new JButton("Refresh");

        refresh.addActionListener(e -> loadSalary());

        add(title, BorderLayout.NORTH);

        add(new JScrollPane(display),
            BorderLayout.CENTER);

        add(refresh, BorderLayout.SOUTH);

        loadSalary();
    }

    private void loadSalary() {

        try {

            display.setText("");

            for (Employee emp : Database.getEmployees()) {

                display.append(
                    "Employee ID: " +
                    emp.getEmployeeID() +

                    "\nName: " +
                    emp.getFirstName() + " " +
                    emp.getLastName() +

                    "\nDepartment: " +
                    emp.getDepartment() +

                    "\nJob Title: " +
                    emp.getJobTitle() +

                    "\nStatus: " +
                    emp.getStatus() +

                    "\nPay Type: " +
                    emp.getPayType() +

                    "\nBase Pay: $" +
                    String.format("%.2f", emp.getBasePay()) +

                    "\nMedical: " +
                    emp.getMedical() +

                    "\nDependents: " +
                    emp.getDependents() +

                    "\n-----------------------------\n"
                );
            }

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                this, e.getMessage()
            );
        }
    }
}
