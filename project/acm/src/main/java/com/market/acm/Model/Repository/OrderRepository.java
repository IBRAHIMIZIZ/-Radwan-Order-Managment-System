package com.market.acm.Model.Repository;

public class OrderRepository {
    public static final String requestOrder = "insert into orders values(null,?,?,?)";
    public static final String insertOrder = "insert into markets_orders values(?,?)";
    public static final String deleteOrder = "delete from orders where order_id=?";
    public static final String selectAllOrders = "SELECT * FROM orders WHERE status = 'pending'";
    public static final String getMarketIdByOrderId = "select market_id from markets_orders where order_id=?";
    public static final String updateOrderStatus = "update orders set status = 'Reviewed' where order_id=?";
    public static final String insertReviewedOrder = "insert into reviewed_orders values(?,?,?,?,?)";
}
