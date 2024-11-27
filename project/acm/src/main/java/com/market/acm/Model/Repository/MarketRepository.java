package com.market.acm.Model.Repository;

public class MarketRepository {
    public static final String createMarket = "insert into market values(null,?)";
    public static final String addMarketManger = "insert into market_manager values(?,?,?)";
    public static final String sellProduct = "update market_storage set quantity = quantity - ? where product_id=? and market_id = ?";
    public static final String checkQuantity = "select quantity from market_storage where product_id=? and market_id = ?";
    public static final String updateSales = "update sales set total=total + ? where market_id=?";
    public static final String updateMarketStorage = "update market_storage set quantity = quantity + ? where product_id=? and market_id=?";
}
