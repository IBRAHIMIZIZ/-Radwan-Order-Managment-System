package com.market.acm.Model.Entities;

public class Employee {

    private int employee_id;
    private String employee_name;
    private String email;
    private String birthday;
    private String password;
    private String role;
    private boolean assigned_to_market;

    public Employee(int employee_id, String employee_name, String birthday, String email, String role, boolean assigned_to_market) {
        this.role = role;
        this.birthday = birthday;
        this.email = email;
        this.employee_name = employee_name;
        this.employee_id = employee_id;
        this.assigned_to_market = assigned_to_market;
    }

    public Employee(int employee_id, String employee_name, String birthday, String email, String role) {
        this.role = role;
        this.birthday = birthday;
        this.email = email;
        this.employee_name = employee_name;
        this.employee_id = employee_id;
        this.assigned_to_market = assigned_to_market;
    }

    public boolean isAssigned_to_market() {
        return assigned_to_market;
    }

    public void setAssigned_to_market(boolean assigned_to_market) {
        this.assigned_to_market = assigned_to_market;
    }

    public Employee(int employee_id, String employee_name, String email) {
        this.email = email;
        this.employee_name = employee_name;
        this.employee_id = employee_id;
    }

    public Employee() {
    }

    private Salary salary;

    public Salary getSalary() {
        return salary;
    }

    public void setSalary(Salary salary) {
        this.salary = salary;
    }

    public int getEmployee_id() {
        return employee_id;
    }

    public void setEmployee_id(int employee_id) {
        this.employee_id = employee_id;
    }

    public String getEmployee_name() {
        return employee_name;
    }

    public void setEmployee_name(String employee_name) {
        this.employee_name = employee_name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getBirthday() {
        return birthday;
    }

    public void setBirthday(String birthday) {
        this.birthday = birthday;
    }

    @Override
    public String toString() {
        return "Employee{" +
                "employee_id=" + employee_id +
                ", name='" + employee_name + '\'' +
                ", email='" + email + '\'' +
                ", birthdate='" + birthday + '\'' +
                ", role='" + role + '\'' +
                '}';
    }
}