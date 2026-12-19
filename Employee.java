
package com.abccompany;

public class Employee {

    private int employeeID;
    private String firstName;
    private String lastName;
    private String department;
    private String jobTitle;
    private String status;
    private String payType;
    private String email;
    private double basePay;
    private String medical;
    private int dependents;

    public Employee(int employeeID, String firstName,
            String lastName, String department,
            String jobTitle, String status,
            String payType, String email,
            double basePay, String medical,
            int dependents) {

        this.employeeID = employeeID;
        this.firstName = firstName;
        this.lastName = lastName;
        this.department = department;
        this.jobTitle = jobTitle;
        this.status = status;
        this.payType = payType;
        this.email = email;
        this.basePay = basePay;
        this.medical = medical;
        this.dependents = dependents;
    }

    public int getEmployeeID() {
        return employeeID;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getDepartment() {
        return department;
    }

    public String getJobTitle() {
        return jobTitle;
    }

    public String getStatus() {
        return status;
    }

    public String getPayType() {
        return payType;
    }

    public String getEmail() {
        return email;
    }

    public double getBasePay() {
        return basePay;
    }

    public String getMedical() {
        return medical;
    }

    public int getDependents() {
        return dependents;
    }
}
