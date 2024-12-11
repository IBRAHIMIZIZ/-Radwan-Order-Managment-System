package com.market.acm.Controller;

import com.market.acm.Model.DTO.OrderDto.RequestOrder;
import com.market.acm.Model.DTO.UserDto.MangerCheckIdentity;
import com.market.acm.Service.MainStorageService;
import com.market.acm.Service.ManagerService;
import com.market.acm.Service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(path = "/manager")
@CrossOrigin
public class Manager {
    @Autowired
    private OrderService orderService = new OrderService();
    @Autowired
    private ManagerService managerService = new ManagerService();

    @PostMapping(path = "/requestOrder")
    public Object requestOrder(@RequestBody RequestOrder order ){
        return this.orderService.requestOrder(order);
    }

    @PostMapping(path = "/check-identity")
    public Object checkIdentity(@RequestBody MangerCheckIdentity identity){
        return this.managerService.checkIdentity(identity) ;
    }
}
