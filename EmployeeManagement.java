
package com.abccompany;

import javax.swing.*;
import java.awt.*;

public class EmployeeManagement extends JFrame {

    private JTextArea employeeList;
    private JTextField searchID;

    public EmployeeManagement() {

        setTitle("Employee Management");

        setSize(700, 500);

        setLocationRelativeTo(null);

        setLayout(new BorderLayout(10, 10));

        employeeList = new JTextArea();

        employeeList.setEditable(false);

        searchID = new JTextField(10);

        JButton search = new JButton("Search");

        JButton viewAll = new JButton("View All");

        JButton add = new JButton("Add Employee");

        JButton edit = new JButton("Edit Employee");

        JButton delete = new JButton("Delete Employee");

        JPanel top = new JPanel();

        top.add(new JLabel("Employee ID:"));
        top.add(searchID);
        top.add(search);
        top.add(viewAll);

        JPanel bottom = new JPanel();

        bottom.add(add);
        bottom.add(edit);
        bottom.add(delete);

        add(top, BorderLayout.NORTH);

        add(new JScrollPane(employeeList),
            BorderLayout.CENTER);

        add(bottom, BorderLayout.SOUTH);

        search.addActionListener(e -> searchEmployee());

        viewAll.addActionListener(e -> loadEmployees());

        add.addActionListener(e -> employeeForm(false));

        edit.addActionListener(e -> employeeForm(true));

        delete.addActionListener(e -> deleteEmployee());

        loadEmployees();
    }

    private void loadEmployees() {

        try {

            employeeList.setText("");

            for (Employee emp : Database.getEmployees()) {

                employeeList.append(
                    emp.getEmployeeID() + " | " +
                    emp.getFirstName() + " " +
                    emp.getLastName() + " | " +
                    emp.getDepartment() + " | " +
                    emp.getPayType() + " | $" +
                    emp.getBasePay() + "\n"
                );
            }

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                this, e.getMessage()
            );
        }
    }

    private void searchEmployee() {

        try {

            int id = Integer.parseInt(searchID.getText());

            Employee emp = Database.getEmployee(id);

            if (emp == null) {

                JOptionPane.showMessageDialog(
                    this, "Employee not found."
                );

                return;
            }

            employeeList.setText(
                "Employee ID: " + emp.getEmployeeID() +
                "\nName: " + emp.getFirstName() +
                " " + emp.getLastName() +
                "\nDepartment: " + emp.getDepartment() +
                "\nJob Title: " + emp.getJobTitle() +
                "\nStatus: " + emp.getStatus() +
                "\nPay Type: " + emp.getPayType() +
                "\nEmail: " + emp.getEmail() +
                "\nBase Pay: $" + emp.getBasePay()
            );

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                this, "Enter a valid employee ID."
            );
        }
    }

    private void employeeForm(boolean editing) {

        try {

            String idText = JOptionPane.showInputDialog(
                this, "Employee ID:"
            );

            if (idText == null) return;

            int id = Integer.parseInt(idText);

            Employee old = editing ?
                Database.getEmployee(id) : null;

            if (editing && old == null) {
                JOptionPane.showMessageDialog(
                    this, "Employee not found."
                );
                return;
            }

            if (!editing && Database.getEmployee(id) != null) {
                JOptionPane.showMessageDialog(
                    this, "Employee ID already exists."
                );
                return;
            }

            String first = ask("First Name:",
                old == null ? "" : old.getFirstName());

            String last = ask("Last Name:",
                old == null ? "" : old.getLastName());

            String department = ask("Department:",
                old == null ? "" : old.getDepartment());

            String job = ask("Job Title:",
                old == null ? "" : old.getJobTitle());

            String status = ask("Status (Active/Terminated):",
                old == null ? "Active" : old.getStatus());

            String payType = ask("Pay Type (Hourly/Salary):",
                old == null ? "Hourly" : old.getPayType());

            String email = ask("Company Email:",
                old == null ? "" : old.getEmail());

            double pay = Double.parseDouble(
                ask("Hourly Rate or Annual Salary:",
                old == null ? "20" :
                String.valueOf(old.getBasePay()))
            );

            String medical = ask(
                "Medical (Single/Family):",
                old == null ? "Single" : old.getMedical()
            );

            int dependents = Integer.parseInt(
                ask("Number of Dependents:",
                old == null ? "0" :
                String.valueOf(old.getDependents()))
            );

            if (first.isBlank() || last.isBlank()
                    || department.isBlank() || job.isBlank()
                    || !email.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")
                    || pay <= 0 || dependents < 0
                    || (!payType.equalsIgnoreCase("Hourly")
                    && !payType.equalsIgnoreCase("Salary"))
                    || (!medical.equalsIgnoreCase("Single")
                    && !medical.equalsIgnoreCase("Family"))
                    || (!status.equalsIgnoreCase("Active")
                    && !status.equalsIgnoreCase("Terminated"))) {

                throw new IllegalArgumentException(
                    "Please check the employee information."
                );
            }

            Employee emp = new Employee(
                id, first, last, department, job,
                status, payType, email, pay,
                medical, dependents
            );

            Database.saveEmployee(emp);

            JOptionPane.showMessageDialog(
                this, "Employee information saved!"
            );

            loadEmployees();

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                this, "Error: " + e.getMessage()
            );
        }
    }

    private String ask(String message, String value) {

        String answer = JOptionPane.showInputDialog(
            this, message, value
        );

        if (answer == null) {
            throw new IllegalArgumentException("Cancelled.");
        }

        return answer.trim();
    }

    private void deleteEmployee() {

        try {

            int id = Integer.parseInt(
                JOptionPane.showInputDialog(
                    this, "Enter Employee ID:"
                )
            );

            int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete employee " + id + "?",
                "Confirm Deletion",
                JOptionPane.YES_NO_OPTION
            );

            if (choice == JOptionPane.YES_OPTION) {

                Database.deleteEmployee(id);

                JOptionPane.showMessageDialog(
                    this, "Employee deleted."
                );

                loadEmployees();
            }

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                this, "Unable to delete employee."
            );
        }
    }
}
