
package com.abccompany;

import javax.swing.*;
import java.awt.*;
import java.io.FileWriter;
import java.sql.*;

public class PayrollReport extends JFrame {

    public PayrollReport() {

        setTitle("ABC Company - Payroll Reports");

        setSize(450, 250);

        setLocationRelativeTo(null);

        JPanel panel = new JPanel(
            new GridLayout(3, 1, 15, 15)
        );

        panel.setBorder(
            BorderFactory.createEmptyBorder(40, 50, 40, 50)
        );

        JLabel title = new JLabel(
            "PAYROLL REPORT CENTER",
            SwingConstants.CENTER
        );

        JButton export =
            new JButton("Export Payroll to CSV");

        JButton close =
            new JButton("Close");

        panel.add(title);
        panel.add(export);
        panel.add(close);

        add(panel);

        export.addActionListener(e -> exportReport());

        close.addActionListener(e -> dispose());
    }

    private void exportReport() {

        String file = "reports/payroll-report.csv";

        try {

            java.nio.file.Files.createDirectories(
                java.nio.file.Path.of("reports")
            );

            String sql = """
                SELECT
                    p.employeeID,
                    e.firstName,
                    e.lastName,
                    p.periodStart,
                    p.periodEnd,
                    p.gross,
                    p.medical,
                    p.stipend,
                    p.stateTax,
                    p.federalTax,
                    p.socialSecurity,
                    p.medicare,
                    p.net
                FROM payroll p
                JOIN employees e
                ON p.employeeID = e.employeeID
                ORDER BY p.id DESC
                """;

            try (Connection con = Database.connect();
                 Statement st = con.createStatement();
                 ResultSet rs = st.executeQuery(sql);
                 FileWriter writer = new FileWriter(file)) {

                writer.write(
                    "Employee ID,First Name,Last Name," +
                    "Start Date,End Date,Gross,Medical," +
                    "Stipend,State Tax,Federal Tax," +
                    "Social Security,Medicare,Net\n"
                );

                while (rs.next()) {

                    writer.write(
                        rs.getInt("employeeID") + "," +
                        rs.getString("firstName") + "," +
                        rs.getString("lastName") + "," +
                        rs.getString("periodStart") + "," +
                        rs.getString("periodEnd") + "," +
                        rs.getDouble("gross") + "," +
                        rs.getDouble("medical") + "," +
                        rs.getDouble("stipend") + "," +
                        rs.getDouble("stateTax") + "," +
                        rs.getDouble("federalTax") + "," +
                        rs.getDouble("socialSecurity") + "," +
                        rs.getDouble("medicare") + "," +
                        rs.getDouble("net") + "\n"
                    );
                }
            }

            JOptionPane.showMessageDialog(
                this,
                "Payroll report created:\n" + file
            );

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                this,
                "Unable to export report: " + e.getMessage()
            );
        }
    }
}