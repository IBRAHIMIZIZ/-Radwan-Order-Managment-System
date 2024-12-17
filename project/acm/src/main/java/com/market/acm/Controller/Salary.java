package com.market.acm.Controller;

import com.market.acm.Service.SalaryService;
import com.market.acm.Service.SalesService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RequestMapping(path = "/salary")
@RestController
@CrossOrigin
public class Salary {

    @Autowired
    private SalaryService salaryService = new SalaryService();





}
