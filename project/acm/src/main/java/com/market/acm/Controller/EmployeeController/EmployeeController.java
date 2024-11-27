package com.market.acm.Controller.EmployeeController;

import com.market.acm.Model.DTO.UserDto.EmployeeReqDTO;
import com.market.acm.Model.DTO.UserDto.LoginDto;
import com.market.acm.Service.EmployeeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(path = "/employee")
public class EmployeeController {
    @Autowired
    private EmployeeService employeeService;

    @PostMapping(path = "/save-emp")
    @CrossOrigin
    public Object saveEmployee(@RequestBody EmployeeReqDTO employeeReqDTO) {
       return this.employeeService.saveEmployee(employeeReqDTO);
    }
    @PostMapping(path = "/login")
    @CrossOrigin
    public Object login(@RequestBody LoginDto loginDto) {
        return this.employeeService.empLogin(loginDto);
    }
}
