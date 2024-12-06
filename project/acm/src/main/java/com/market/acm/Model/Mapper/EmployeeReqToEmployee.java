package com.market.acm.Model.Mapper;

import com.market.acm.Model.DTO.UserDto.EmployeeReqDTO;
import com.market.acm.Model.Entities.Employee;

public class EmployeeReqToEmployee {
    public Employee DtoReqToUser(EmployeeReqDTO request) {
        Employee employee = new Employee();
        employee.setEmployee_name(request.getEmployee_name());
        employee.setRole(request.getRole());
        employee.setBirthday(request.getBirthday());
        return employee;
    }
}
