package com.market.acm.Model.Mapper;

import com.market.acm.Model.DTO.UserDto.AdminReqDTO;
import com.market.acm.Model.DTO.UserDto.EmpLoginResponse;
import com.market.acm.Model.Entities.Admin;
import com.market.acm.Model.Entities.Employee;

public class AdminReqToAdmin {

    public Admin reqToAdmin(AdminReqDTO reqDTO, Employee employee) { // this mapper need an employee and admin dto to create an admin
        Admin admin = new Admin();
        admin.setEmployee_id(employee.getEmployee_id());
        admin.setEmail(employee.getEmail());
        admin.setPassword(employee.getPassword());
        admin.setName(employee.getName());
        admin.setRole(employee.getRole());
        admin.setPincode(reqDTO.getPincode());
        admin.setUsername(reqDTO.getUsername());
        return admin;
    }
    public Admin loginToAdmin(EmpLoginResponse loginResponse) {
        Admin admin = new Admin();
        admin.setEmployee_id(loginResponse.getEmployee_id());
        admin.setEmail(loginResponse.getEmail());
        admin.setName(loginResponse.getEmployee_name());
        admin.setRole(loginResponse.getRole());
        return admin;
    }


}
