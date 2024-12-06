package com.market.acm.Controller.Employee;

import com.market.acm.Model.DTO.UserDto.AdminReqDTO;
import com.market.acm.Model.DTO.UserDto.EmployeeReqDTO;
import com.market.acm.Service.AdminService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RequestMapping(path = "/admin")
@RestController
@CrossOrigin
public class Admin {
    @Autowired
    private AdminService adminService = new AdminService();

    @PostMapping(path = "/save-user")
    public Object saveUser (@RequestBody EmployeeReqDTO emp ){
        return adminService.saveUser(emp);
    }

    @PostMapping(path = "/adding-admin-info")
    public Object addingAdminInfo (@RequestBody AdminReqDTO admin ){
        return this.adminService.saveAdmin(admin);
    }
}
