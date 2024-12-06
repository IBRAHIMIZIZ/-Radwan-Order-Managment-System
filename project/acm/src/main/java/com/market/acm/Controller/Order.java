package com.market.acm.Controller;

import com.market.acm.Service.AdminService;
import com.market.acm.Service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@CrossOrigin
@RestController
@RequestMapping(path = "/orders")
public class Order {

    @Autowired
    private OrderService orderService = new OrderService() ;


    @GetMapping(path = "/get-all")
    public Object getAllOrders() {
        return this.orderService.getAllOrders();
    }






}
