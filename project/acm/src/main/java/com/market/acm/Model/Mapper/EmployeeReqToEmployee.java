package com.market.acm.Model.Mapper;

import com.market.acm.Model.DTO.UserDto.EmployeeReqDTO;
import com.market.acm.Model.Entities.Employee;

public class EmployeeReqToEmployee {
    public Employee DtoReqToUser(EmployeeReqDTO request) {
        Employee employee = new Employee();
        employee.setName(request.getName());
        employee.setRole(request.getRole());
        employee.setBirthdate(request.getBirthday());
        return employee;
    }
}
