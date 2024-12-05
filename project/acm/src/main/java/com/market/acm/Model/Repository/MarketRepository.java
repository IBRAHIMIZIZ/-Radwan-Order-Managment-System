package com.market.acm.Model.Repository;

public class MarketRepository {
    public static final String createMarket = "insert into market values(null,?)";
    public static final String addMarketManger = "insert into market_manager values(?,?,?)";
    public static final String sellProduct = "update market_storage set quantity = quantity - ? where product_id=? and market_id = ?";
    public static final String checkQuantity = "select quantity from market_storage where product_id=? and market_id = ?";
    public static final String updateSales = "update sales set total=total + ? where market_id=?";
    public static final String increaseMarketStorage = "update market_storage set quantity = quantity + ? where product_id=? and market_id=?";
    public static final String decreaseMarketStorage = "update market_storage set quantity = quantity - ? where product_id=? and market_id=?";
    public static final String getSaleIdByMarketIdAndProductName= "SELECT s.sale_id FROM sales s JOIN market_sales m ON s.sale_id = m.sale_id WHERE m.market_id = ? AND s.name = ?";
    public static final String getProductIdByName = "select product_id from sales where name=?";

}
