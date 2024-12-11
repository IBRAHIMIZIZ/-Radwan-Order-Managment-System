package com.market.acm.Service;

import com.market.acm.Model.DTO.OrderDto.MarketOrderDto;
import com.market.acm.Model.DTO.OrderDto.RequestOrder;
import com.market.acm.Model.DTO.OrderDto.ReviewedOrderDto;
import com.market.acm.Model.Entities.Market;
import com.market.acm.Model.Entities.Orders;
import com.market.acm.Model.Repository.OrderRepository;
import com.market.acm.Utilities.ConnectionClass;
import com.market.acm.Valdtion.Errors.SqlErrors;
import com.market.acm.Valdtion.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.sql.*;
import java.util.ArrayList;

@Service
public class OrderService {
    @Autowired
    private MarketOrders marketOrders = new MarketOrders();

    @Autowired
    private SqlErrors sqlError = new SqlErrors();

    @Autowired
    private Result result = new Result();

    public Object requestOrder(RequestOrder order) {
        Connection connection = ConnectionClass.getConnection();
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;
        int orderId = 0;
        MarketOrderDto marketOrder = new MarketOrderDto();
        try {
            connection.setAutoCommit(false);
            preparedStatement = connection.prepareStatement(OrderRepository.requestOrder, Statement.RETURN_GENERATED_KEYS);
            preparedStatement.setInt(1, order.getProductId());
            preparedStatement.setInt(2, order.getQuantity());
            preparedStatement.setString(3, "pending");
            preparedStatement.executeUpdate();
            resultSet = preparedStatement.getGeneratedKeys();
            if (resultSet.next()) {
                orderId = resultSet.getInt(1);
                marketOrder.setOrderId(orderId);
                marketOrder.setMarketId(order.getMarketId());
                connection.commit();
                return this.marketOrders.createOrder(marketOrder);
            } else {
                connection.commit();
                deleteRequestedOrder(orderId);
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
            ConnectionClass.rollbackConnection(connection);
            return e;
        } finally {
            ConnectionClass.closeConnection(connection, preparedStatement, resultSet);
        }
        return sqlError.createModificationsErrors(12);
    }

    public void deleteRequestedOrder(int orderId) {
        Connection connection = ConnectionClass.getConnection();
        PreparedStatement preparedStatement = null;
        try {
            connection.setAutoCommit(false);
            preparedStatement = connection.prepareStatement(OrderRepository.deleteOrder);
            preparedStatement.setInt(1, orderId);
            preparedStatement.executeUpdate();
            connection.commit();
        } catch (SQLException e) {
            ConnectionClass.rollbackConnection(connection);
            System.out.println(e.getMessage());
        } finally {
            ConnectionClass.closeConnection(connection, preparedStatement);
        }
    }

    public Object insertReviewedOrder(Connection connection, ReviewedOrderDto reviewedOrderDto) {
        PreparedStatement preparedStatement = null;
        try {
            preparedStatement = connection.prepareStatement(OrderRepository.insertReviewedOrder);
            preparedStatement.setInt(1, reviewedOrderDto.getOrder_id());
            preparedStatement.setInt(2, reviewedOrderDto.getMarket_id());
            preparedStatement.setInt(3, reviewedOrderDto.getProduct_id());
            preparedStatement.setInt(4, reviewedOrderDto.getQuantity());
            preparedStatement.setString(5, reviewedOrderDto.getStatus());
            preparedStatement.executeUpdate();
        } catch (SQLException e) {
            System.out.println(e.getMessage());
            ConnectionClass.rollbackConnection(connection);
            return this.sqlError.createDataErrors(e.getErrorCode(), "");
        } finally {
            ConnectionClass.closeConnection(null, preparedStatement);
        }
        return null;
    }

    public Object updateOrderStatus(Connection connection, Orders order) {
        PreparedStatement preparedStatement = null;
        try {
            preparedStatement = connection.prepareStatement(OrderRepository.updateOrderStatus);
            preparedStatement.setInt(1, order.getOrder_id());
            preparedStatement.executeUpdate();
        } catch (SQLException e) {
            System.out.println(e.getMessage());
            ConnectionClass.rollbackConnection(connection);
            return this.sqlError.createDataErrors(e.getErrorCode(), "");
        } finally {
            ConnectionClass.closeConnection(null, preparedStatement);
        }
        return null;
    }

    public Object getAllOrders() {
        ArrayList<Orders> orders = new ArrayList<>();
        Connection connection = ConnectionClass.getConnection();
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;
        try {
            connection.setAutoCommit(false);
            preparedStatement = connection.prepareStatement(OrderRepository.selectAllOrders);
            resultSet = preparedStatement.executeQuery();
            while (resultSet.next()) {
                orders.add(new Orders(resultSet.getInt("order_id"),
                        resultSet.getInt("product_id"),
                        resultSet.getInt("quantity"),
                        resultSet.getString("status")
                ));
            }
            connection.commit();
        } catch (SQLException e) {
            System.out.println(e.getMessage());
            ConnectionClass.rollbackConnection(connection);
            return this.sqlError.createDataErrors(e.getErrorCode(), "");
        } finally {
            ConnectionClass.closeConnection(connection, preparedStatement, resultSet);
        }

        return getMarketOrder(orders);
    }

    public Object getMarketOrder(ArrayList<Orders> orders) {
        Connection connection = ConnectionClass.getConnection();
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;
        try {
            for (Orders order : orders) {
                preparedStatement = connection.prepareStatement("select market_id from markets_orders where order_id = ?");
                preparedStatement.setInt(1, order.getOrder_id());
                resultSet = preparedStatement.executeQuery();
                if (resultSet.next()) {
                    order.setMarket(new Market(resultSet.getInt("market_id")));
                }
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
            ConnectionClass.rollbackConnection(connection);
            return this.sqlError.createDataErrors(e.getErrorCode(), "");
        }finally {
            ConnectionClass.closeConnection(connection, preparedStatement, resultSet);
        }
        return orders;
    }
    public static void main (String[] args) {
        OrderService orderService = new OrderService();
        ArrayList<Orders> orders = (ArrayList<Orders>) orderService.getAllOrders() ;
        for (Orders order : orders) {
            System.out.println(order.getOrder_id()+"   " + order.getMarket().getMarket_id());
        }
    }


}
