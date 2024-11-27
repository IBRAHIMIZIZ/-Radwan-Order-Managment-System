package com.market.acm.Model.Repository;

public class ManagerRepository {
    public static final String addManager = "insert into market_manager values(?,?,?)";
    public static final String addOrder = "insert into orders(product_id,quantity) values(?,?) ";
}