package com.market.acm.Model.Repository;

public class MarketRepository {
    public static final String createMarket = "insert into market values(null,?,?,?)";
    public static final String addMarketEmployee = "insert into market_employee values(null,?,?)";
    public static final String addMarketManger = "insert into market_manager values(?,?,?)";
    public static final String sellProduct = "update market_storage set quantity = quantity - ? where product_id=? and market_id = ?";
    public static final String checkQuantity = "select quantity from market_storage where product_id=? and market_id = ?";
    public static final String updateSales = "update sales set total=total + ? where market_id=?";
    public static final String increaseMarketStorage = "update market_storage set quantity = quantity + ? where product_id=? and market_id=?";
    public static final String decreaseMarketStorage = "update market_storage set quantity = quantity - ? where product_id=? and market_id=?";
    public static final String getSaleIdByMarketIdAndProductName = "SELECT s.sale_id FROM sales s JOIN market_sales m ON s.sale_id = m.sale_id WHERE m.market_id = ? AND s.name = ?";
    public static final String getProductIdByName = "select product_id from sales where name=?";
    public static final String getMarketIdByManagerId = "select * from market_manager where emp_id=?";
    public static final String marketLogin = "select * from market where market_name=? and password=?";
    public static final String verifyManager = "SELECT EXISTS(SELECT 1 FROM market_manager WHERE market_id=? AND pincode=?) AS data_exist;";
    public static final String getAllProductsInMarketById = "SELECT ms.product_id, ms.category, ms.brand, ms.name, msr.quantity, msr.price FROM main_storage ms JOIN market_storage msr ON ms.product_id = msr.product_id WHERE msr.market_id = ?";
    public static final String getAllSalesByMarketId = "SELECT s.sale_id, s.product_id, s.category, s.brand, s.name, s.quantity, s.total FROM sales s JOIN market_sales ms ON s.sale_id = ms.sale_id WHERE ms.market_id = ?";
    public static final String getSumTotal = "SELECT SUM(s.total) AS total_sum FROM sales s JOIN market_sales ms ON s.sale_id = ms.sale_id WHERE ms.market_id = ?";
    public static final String getSumTotalForAllMarkets = "SELECT m.market_name, m.market_id, SUM(s.total) AS total FROM market_sales ms JOIN sales s ON ms.sale_id = s.sale_id JOIN market m ON ms.market_id = m.market_id GROUP BY m.market_name, m.market_id";
    public static final String getAllMarkets = "select market_id, market_name, city from market";
    public static final String getGetAllMarketsWithManger = "SELECT m.market_id, m.market_name, m.city, mm.emp_id, e.* FROM market m JOIN market_manager mm ON m.market_id = mm.market_id JOIN employee e ON mm.emp_id = e.employee_id;";
    public static final String getSaleRecordByMarketNameAndProductName = "SELECT s.* FROM sales AS s JOIN market_sales AS ms ON s.sale_id = ms.sale_id JOIN market AS m ON ms.market_id = m.market_id WHERE m.market_name = ? AND s.name = ?";
    public static final String getAllMarketsWithoutManager = "SELECT market_id, market_name, city FROM market AS m WHERE NOT EXISTS (SELECT 1 FROM market_manager AS mm WHERE mm.market_id = m.market_id)";
    public static final String getSaleRecordByMarketNameAndProductName = "SELECT s.* FROM sales AS s JOIN market_sales AS ms ON s.sale_id = ms.sale_id JOIN market AS m ON ms.market_id = m.market_id WHERE m.market_id = ? AND s.name = ?;";

}
