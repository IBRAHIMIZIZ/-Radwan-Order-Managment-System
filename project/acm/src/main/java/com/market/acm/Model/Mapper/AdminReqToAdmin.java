package com.market.acm.Model.Mapper;

import com.market.acm.Model.DTO.UserDto.AdminReqDTO;
import com.market.acm.Model.DTO.UserDto.EmpLoginResponse;
import com.market.acm.Model.Entities.Admin;
import com.market.acm.Model.Entities.Employee;

public class AdminReqToAdmin {

    public Admin reqToAdmin(AdminReqDTO reqDTO) { // this mapper need an employee and admin dto to create an admin
        Admin admin = new Admin();
        admin.setEmployee_id(reqDTO.getId());
        admin.setPincode(reqDTO.getPincode());
        admin.setUsername(reqDTO.getUsername());
        return admin;
    }
    public Admin loginToAdmin(EmpLoginResponse loginResponse) {
        Admin admin = new Admin();
        admin.setEmployee_id(loginResponse.getEmployee_id());
        admin.setEmail(loginResponse.getEmail());
        admin.setEmployee_name(loginResponse.getEmployee_name());
        admin.setRole(loginResponse.getRole());

        return admin;
    }


}
