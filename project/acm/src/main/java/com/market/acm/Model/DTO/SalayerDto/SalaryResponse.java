package com.market.acm.Model.DTO.SalayerDto;

public class SalaryResponse {

    private int employeeId;

    private String name;

    private float salary;

    private float bonus;

    public float deduction;

    private float totalSalary;

    public SalaryResponse(int employeeId, float totalSalary, float deduction, float bonus, float salary, String name) {
        this.employeeId = employeeId;
        this.totalSalary = totalSalary;
        this.deduction = deduction;
        this.bonus = bonus;
        this.salary = salary;
        this.name = name;
    }

    public SalaryResponse() {

    }

    public int getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(int employeeId) {
        this.employeeId = employeeId;
    }

    public float getTotalSalary() {
        return totalSalary;
    }

    public void setTotalSalary(float totalSalary) {
        this.totalSalary = totalSalary;
    }

    public float getDeduction() {
        return deduction;
    }

    public void setDeduction(float deduction) {
        this.deduction = deduction;
    }

    public float getBonus() {
        return bonus;
    }

    public void setBonus(float bonus) {
        this.bonus = bonus;
    }

    public float getSalary() {
        return salary;
    }

    public void setSalary(float salary) {
        this.salary = salary;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    @Override
    public String toString() {
        return "SalaryResponse{" +
                "employeeId=" + employeeId +
                ", name='" + name + '\'' +
                ", salary=" + salary +
                ", bonus=" + bonus +
                ", deduction=" + deduction +
                ", totalSalary=" + totalSalary +
                '}';
    }
}
