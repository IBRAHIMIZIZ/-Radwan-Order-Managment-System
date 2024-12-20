package com.market.acm.Controller;

import com.market.acm.Service.SalaryService;
import com.market.acm.Service.SalesService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RequestMapping(path = "/salary")
@RestController
@CrossOrigin
public class Salary {

    @Autowired
    private SalaryService salaryService = new SalaryService();

    @GetMapping(path = "/Salaries")
    public Object getSalariesRecords(@RequestParam int marketId) {
        return this.salaryService.getSalaries(marketId);

    }
    @GetMapping(path = "/deduction")
    public Object setDeduction(@RequestParam int empId, @RequestParam float deduction) {
        return this.salaryService.setDeduction(empId, deduction);
    }
    @GetMapping(path = "/Bonus")
    public Object addBonus(@RequestParam int empId, @RequestParam float bonus) {
        return this.salaryService.addBonus(empId, bonus);
    }
    @GetMapping(path = "/Salary")
    public Object updateSalary(@RequestParam int empId, @RequestParam float salary) {
        return this.salaryService.updateSalary(empId, salary);
    }





}
