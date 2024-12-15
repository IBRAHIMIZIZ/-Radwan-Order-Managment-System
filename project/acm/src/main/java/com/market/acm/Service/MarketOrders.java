package com.market.acm.Service;

import com.market.acm.Model.DTO.OrderDto.MarketOrderDto;
import com.market.acm.Model.Repository.OrderRepository;
import com.market.acm.Utilities.ConnectionClass;
import com.market.acm.Valdtion.Errors.SqlErrors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

@Service
public class MarketOrders {
    @Autowired
    private SqlErrors sqlError = new SqlErrors();

    public Object createOrder(MarketOrderDto order , Connection connection) {

        System.out.println(order.getMarketId());

        PreparedStatement preparedStatement = null;
        try {
            connection.setAutoCommit(false);
            preparedStatement = connection.prepareStatement(OrderRepository.insertOrder);
            preparedStatement.setInt(1, order.getOrderId());
            preparedStatement.setInt(2, order.getMarketId());
            preparedStatement.executeUpdate();
        } catch (SQLException e) {
            System.out.println("createOrder");
            System.out.print(e.getMessage()+"  2");
            ConnectionClass.rollbackConnection(connection);
            return sqlError.createDataErrors(e.getErrorCode(),e.getMessage());
        } finally {
            ConnectionClass.closeConnection(null, preparedStatement);
        }
        return order;
    }


}
