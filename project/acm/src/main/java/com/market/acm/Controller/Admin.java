package com.market.acm.Controller;

import com.market.acm.Model.DTO.UserDto.AdminReqDTO;
import com.market.acm.Model.DTO.UserDto.AssigneEmployeeDto;
import com.market.acm.Model.DTO.UserDto.EmployeeReqDTO;
import com.market.acm.Model.Entities.Market;
import com.market.acm.Model.Entities.Orders;
import com.market.acm.Service.AdminService;
import com.market.acm.Service.EmployeeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RequestMapping(path = "/admin")
@RestController
@CrossOrigin
public class Admin {
    @Autowired
    private AdminService adminService = new AdminService(); // 9 ->20   20

    @PostMapping(path = "/save-user")
    public Object saveUser(@RequestBody EmployeeReqDTO emp) {
        return adminService.saveUser(emp);
    }

    @PostMapping(path = "/adding-admin-info")
    public Object addingAdminInfo(@RequestBody AdminReqDTO admin) {
        return this.adminService.saveAdmin(admin);
    }

    @GetMapping(path = "/reviewOrder")
    public Object reviewOrder(
            @RequestParam Integer agreement,
            @RequestParam Integer order_id,
            @RequestParam Integer product_id,
            @RequestParam Integer quantity,
            @RequestParam String status,
            @RequestParam Integer acceptedQuantity,
            @RequestParam Integer market_id
    ) {
        return this.adminService.reviewedOrder(agreement, new Orders(order_id, product_id, quantity, status, new Market(market_id)), acceptedQuantity);
    }

    @GetMapping(path = "/market-employees")
    public Object getMarketEmployees(@RequestParam String market_name) {
        return this.adminService.getMarketEmployee(market_name);
    }

    @GetMapping(path = "/markets")
    public Object getMarkets() {
        return this.adminService.getMarkets();
    }

    @PostMapping(path = "/add-emp-market")
    public Object addEmpToMarket(@RequestBody AssigneEmployeeDto emp) {
        return this.adminService.assignEmployeeToMarket(emp);
    }


}
