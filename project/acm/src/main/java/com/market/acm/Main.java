package com.market.acm;

import com.market.acm.Model.Entities.Orders;
import com.market.acm.Service.AdminService;
import com.market.acm.Service.OrderService;

import java.util.ArrayList;

public class Main {
    public static void main(String[] args) {
        AdminService adminService = new AdminService();
        Orders order = (Orders) adminService.validateOrder((ArrayList<Orders>) new OrderService().getAllOrders(), 14);
        System.out.println(order.getMarket().getMarket_id());
        //adminService.reviewedOrder(0, order, 5);
    }
}

