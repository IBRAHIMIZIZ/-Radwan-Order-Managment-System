package com.market.acm.Service;

import com.market.acm.Model.DTO.OrderDto.MarketOrderDto;
import com.market.acm.Model.DTO.OrderDto.RequestOrder;
import com.market.acm.Model.Repository.OrderRepository;
import com.market.acm.Utilities.ConnectionClass;
import com.market.acm.Valdtion.Errors.SqlErrors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.sql.*;

@Service
public class OrderService {
    @Autowired
    private MarketOrders marketOrders = new MarketOrders();

    @Autowired
    private SqlErrors sqlError = new SqlErrors();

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
        return null;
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


}
