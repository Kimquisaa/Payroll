
package com.abccompany;

import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.time.LocalDate;
import java.util.*;

public class PayrollCalculator extends JFrame {

    private JTextField startDate;
    private JTextField endDate;
    private JTextArea results;

    public PayrollCalculator() {

        setTitle("ABC Company - Payroll Calculator");

        setSize(750, 550);

        setLocationRelativeTo(null);

        setLayout(new BorderLayout(10, 10));

        JPanel top = new JPanel();

        startDate = new JTextField(10);
        endDate = new JTextField(10);

        JButton calculate = new JButton("Calculate Payroll");

        top.add(new JLabel("Start Date:"));
        top.add(startDate);

        top.add(new JLabel("End Date:"));
        top.add(endDate);

        top.add(calculate);

        results = new JTextArea();

        results.setEditable(false);

        add(top, BorderLayout.NORTH);

        add(new JScrollPane(results), BorderLayout.CENTER);

        calculate.addActionListener(e -> calculatePayroll());
    }

    public static class PayResult {

        public double gross;
        public double medical;
        public double stipend;
        public double stateTax;
        public double federalTax;
        public double socialSecurity;
        public double medicare;
        public double net;

        public double employerFederal;
        public double employerSS;
        public double employerMedicare;
    }

    private PayResult calculateEmployee(
            Employee emp,
            LocalDate start,
            LocalDate end) throws SQLException {

        PayResult result = new PayResult();

        double regularPay = 0;
        double overtimePay = 0;
        double ptoPay = 0;

        if (emp.getPayType().equalsIgnoreCase("Salary")) {

            // Annual salary divided into 52 weekly pay periods.
            result.gross = emp.getBasePay() / 52.0;

        } else {

            Map<LocalDate, double[]> entries = new HashMap<>();

            String sql = """
                SELECT workDate, hours, pto
                FROM timeEntries
                WHERE employeeID = ?
                AND workDate BETWEEN ? AND ?
                """;

            try (Connection con = Database.connect();
                 PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, emp.getEmployeeID());
                ps.setString(2, start.toString());
                ps.setString(3, end.toString());

                ResultSet rs = ps.executeQuery();

                while (rs.next()) {

                    LocalDate date = LocalDate.parse(
                        rs.getString("workDate")
                    );

                    double[] values = entries.computeIfAbsent(
                        date, d -> new double[2]
                    );

                    values[0] += rs.getDouble("hours");
                    values[1] += rs.getDouble("pto");
                }
            }

            for (LocalDate date = start;
                 !date.isAfter(end);
                 date = date.plusDays(1)) {

                double[] values = entries.getOrDefault(
                    date, new double[]{0, 0}
                );

                double hours = values[0];
                double pto = values[1];

                double rate = emp.getBasePay();

                if (date.getDayOfWeek()
                        == java.time.DayOfWeek.SATURDAY) {

                    overtimePay += hours * rate * 1.5;

                } else {

                    regularPay += Math.min(hours, 8) * rate;

                    overtimePay +=
                        Math.max(0, hours - 8) * rate * 1.5;
                }

                // PTO is paid at the employee's regular rate.
                ptoPay += pto * rate;
            }

            result.gross =
                regularPay + overtimePay + ptoPay;
        }

        // Medical deduction is pretax.
        result.medical =
            emp.getMedical().equalsIgnoreCase("Family")
            ? 100.00 : 50.00;

        // Dependent stipend.
        result.stipend =
            emp.getDependents() * 45.00;

        double taxableIncome =
            Math.max(0, result.gross - result.medical);

        // Employee deductions.
        result.stateTax = taxableIncome * 0.0315;

        result.federalTax = taxableIncome * 0.0765;

        result.socialSecurity = taxableIncome * 0.062;

        result.medicare = taxableIncome * 0.0145;

        // Employer contributions.
        result.employerFederal = taxableIncome * 0.0765;

        result.employerSS = taxableIncome * 0.062;

        result.employerMedicare = taxableIncome * 0.0145;

        // Final employee net pay.
        result.net =
            taxableIncome
            + result.stipend
            - result.stateTax
            - result.federalTax
            - result.socialSecurity
            - result.medicare;

        return result;
    }

    private void calculatePayroll() {

        try {

            LocalDate start =
                LocalDate.parse(startDate.getText());

            LocalDate end =
                LocalDate.parse(endDate.getText());

            if (end.isBefore(start) ||
                java.time.temporal.ChronoUnit.DAYS
                    .between(start, end) != 6) {

                throw new IllegalArgumentException(
                    "Enter a complete seven-day pay period."
                );
            }

            int confirm = JOptionPane.showConfirmDialog(
                this,
                "Calculate and lock payroll for this period?",
                "Confirm Payroll",
                JOptionPane.YES_NO_OPTION
            );

            if (confirm != JOptionPane.YES_OPTION) {
                return;
            }

            results.setText("ABC COMPANY PAYROLL REPORT\n\n");

            for (Employee emp : Database.getEmployees()) {

                if (!emp.getStatus().equalsIgnoreCase("Active")) {
                    continue;
                }

                PayResult r =
                    calculateEmployee(emp, start, end);

                results.append(
                    "Employee: " +
                    emp.getFirstName() + " " +
                    emp.getLastName() + "\n"
                );

                results.append(
                    "Gross Pay: $" +
                    String.format("%.2f", r.gross) + "\n"
                );

                results.append(
                    "Medical: $" +
                    String.format("%.2f", r.medical) + "\n"
                );

                results.append(
                    "Dependent Stipend: $" +
                    String.format("%.2f", r.stipend) + "\n"
                );

                results.append(
                    "Indiana Tax: $" +
                    String.format("%.2f", r.stateTax) + "\n"
                );

                results.append(
                    "Federal Tax: $" +
                    String.format("%.2f", r.federalTax) + "\n"
                );

                results.append(
                    "Social Security: $" +
                    String.format("%.2f", r.socialSecurity) + "\n"
                );

                results.append(
                    "Medicare: $" +
                    String.format("%.2f", r.medicare) + "\n"
                );

                results.append(
                    "NET PAY: $" +
                    String.format("%.2f", r.net) + "\n"
                );

                results.append(
                    "Employer Federal: $" +
                    String.format("%.2f", r.employerFederal) + "\n"
                );

                results.append(
                    "Employer Social Security: $" +
                    String.format("%.2f", r.employerSS) + "\n"
                );

                results.append(
                    "Employer Medicare: $" +
                    String.format("%.2f", r.employerMedicare) + "\n"
                );

                results.append(
                    "--------------------------------\n"
                );

                saveResult(emp, start, end, r);
            }

            lockTimeEntries(start, end);

            JOptionPane.showMessageDialog(
                this,
                "Payroll calculated successfully. Time entries are locked."
            );

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                this,
                "Payroll calculation error: " + e.getMessage()
            );
        }
    }

    private void saveResult(
            Employee emp,
            LocalDate start,
            LocalDate end,
            PayResult r) throws SQLException {

        String sql = """
            INSERT INTO payroll
            (employeeID, periodStart, periodEnd, gross,
             medical, stipend, stateTax, federalTax,
             socialSecurity, medicare, net)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;

        try (Connection con = Database.connect();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, emp.getEmployeeID());
            ps.setString(2, start.toString());
            ps.setString(3, end.toString());
            ps.setDouble(4, r.gross);
            ps.setDouble(5, r.medical);
            ps.setDouble(6, r.stipend);
            ps.setDouble(7, r.stateTax);
            ps.setDouble(8, r.federalTax);
            ps.setDouble(9, r.socialSecurity);
            ps.setDouble(10, r.medicare);
            ps.setDouble(11, r.net);

            ps.executeUpdate();
        }
    }

    private void lockTimeEntries(
            LocalDate start,
            LocalDate end) throws SQLException {

        String sql = """
            UPDATE timeEntries
            SET locked = 1
            WHERE workDate BETWEEN ? AND ?
            """;

        try (Connection con = Database.connect();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, start.toString());
            ps.setString(2, end.toString());

            ps.executeUpdate();
        }
    }
}
