package com.market.acm.Controller;

import com.market.acm.Model.DTO.UserDto.EmployeeReqDTO;
import com.market.acm.Model.DTO.UserDto.forgetpassword;
import com.market.acm.Model.DTO.UserDto.LoginDto;
import com.market.acm.Service.EmployeeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(path = "/employee")
@CrossOrigin()
public class EmployeeController {
    @Autowired
    private EmployeeService employeeService;

    @PostMapping(path = "/save-emp")
    public Object saveEmployee(@RequestBody EmployeeReqDTO employeeReqDTO) {
        return this.employeeService.saveEmployee(employeeReqDTO);
    }

    @PostMapping(path = "/login")
    public Object login(@RequestBody LoginDto loginDto) {
        return this.employeeService.empLogin(loginDto);
    }

    @PostMapping(path = "/Forgot-Password")
    public Object forgotPassword(@RequestBody forgetpassword forGetPassword) {
        return this.employeeService.forgetPassword(forGetPassword);
    }

    @GetMapping(path = "/get-all-employees")
    public Object getAllEmployees() {
        return this.employeeService.getAllEmployee();
    }

    @GetMapping(path = "/unassigned-employees")
    public Object getUnassignedEmployees() {
        return this.employeeService.getUnassignedEmployees();
    }

}
