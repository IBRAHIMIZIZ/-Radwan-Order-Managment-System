package com.market.acm.Controller;

import com.market.acm.Model.DTO.OrderDto.RequestOrder;
import com.market.acm.Service.AdminService;
import com.market.acm.Service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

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

    @PostMapping(path = "/requestOrder")
    public Object requestOrder(@RequestBody RequestOrder order ){
        return this.orderService.requestOrder(order);
    }






}
