package com.market.acm.Model.Repository;

public class EmployeeRepository {
    public static final String insertEmployee = "insert into employee values(null,?,?,?,?,?)";
    public static final String selectAllEmployees = "select * from employee";
    public static final String getEmployeeById = "select * from employee where id=?";
    public static final String deleteEmployeeById = "delete from employee where employee_id=?";
    public static final String getEmployeeItByEmail = "select employee_id from employee where email=?";
    public static final String logIn = "SELECT * FROM employee WHERE email = ? AND password = ?";
}
