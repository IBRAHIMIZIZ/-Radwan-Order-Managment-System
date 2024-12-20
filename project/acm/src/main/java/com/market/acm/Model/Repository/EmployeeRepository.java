package com.market.acm.Model.Repository;

public class EmployeeRepository {
    public static final String insertEmployee = "insert into employee values(null,?,?,?,?,?,0)";
    public static final String selectAllEmployees = "select * from employee";
    public static final String getEmployeeById = "select * from employee where id=?";
    public static final String deleteEmployeeById = "delete from employee where employee_id=?";
    public static final String getEmployeeItByEmail = "select employee_id from employee where email=?";
    public static final String logIn = "SELECT * FROM employee WHERE email = ? AND password = ?";
    public static final String getAllEmployees = "SELECT employee_id, name, birthday, email, role ,assigned_to_market FROM employee";
    public static final String getAllEmployeesByMarket = "SELECT e.employee_id, e.name, e.birthday, e.email, e.role FROM employee e JOIN market_employee me ON e.employee_id = me.emp_id JOIN market m ON me.market_id = m.market_id WHERE m.market_name = ?";
    public static final String getAllEmployeesByMarketId = "SELECT e.employee_id, e.name, e.birthday, e.email, e.role FROM employee e JOIN market_employee me ON e.employee_id = me.emp_id JOIN market m ON me.market_id = m.market_id WHERE m.market_id = ?";
    public static final String getUnassignedEmployees = "SELECT employee_id,name,birthday,email,role FROM `employee` WHERE NOT assigned_to_market and role = 'employee' ";
    public static final String assignEmployeeToMarket = "update employee set assigned_to_market=1 where employee_id=?";

}
