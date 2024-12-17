package com.market.acm.Model.Repository;

public class SalaryRepository {
    public static final String getSalaryByMarketId ="SELECT e.employee_id, e.name, s.salary, s.bonus, s.deduction, s.total \n" +
            "FROM employee e \n" +
            "JOIN market_employee me \n" +
            "    ON e.employee_id = me.emp_id \n" +
            "JOIN salary s \n" +
            "    ON e.employee_id = s.employee_id \n" +
            "WHERE me.market_id = ?;";



}
