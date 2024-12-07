package com.market.acm;

import com.market.acm.Model.DTO.MarketDto.MarketLoginDto;
import com.market.acm.Model.Entities.Main_Storage;
import com.market.acm.Service.MarketService;

import java.sql.Connection;
import java.util.ArrayList;

public class Main {
    public static void main(String[] args) {
//        AdminService adminService = new AdminService();
//        Orders order = (Orders) adminService.validateOrder((ArrayList<Orders>) new OrderService().getAllOrders(), 14);
//        System.out.println(order.getMarket().getMarket_id());
//        adminService.reviewedOrder(0, order, 5);
        MarketService marketService = new MarketService();
        MarketLoginDto loginDto = new MarketLoginDto();
        loginDto.setPassword("test");
        loginDto.setMarket_name("cyka");
//        System.out.println(marketService.marketLogin(loginDto));
        for (Main_Storage product : (ArrayList<Main_Storage>) marketService.marketLogin(loginDto)) {
            System.out.println(product.toString());
        }

    }
}

