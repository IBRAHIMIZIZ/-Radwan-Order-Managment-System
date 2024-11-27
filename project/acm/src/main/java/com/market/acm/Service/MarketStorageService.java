package com.market.acm.Service;

import com.market.acm.Model.DTO.MarketDto.SellProductReq;
import com.market.acm.Model.Entities.Main_Storage;
import com.market.acm.Model.Repository.MarketRepository;
import com.market.acm.Model.Repository.StorageRepository;
import com.market.acm.Utilities.ConnectionClass;
import org.springframework.stereotype.Service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

@Service
public class MarketStorageService {

    public Object checkProductQuantity(SellProductReq data) {
        Connection connection = ConnectionClass.getConnection();
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;
        try {
            connection.setAutoCommit(false);
            preparedStatement = connection.prepareStatement(MarketRepository.checkQuantity);
            preparedStatement.setInt(2, data.getProductId());
            preparedStatement.setInt(3, data.getMarketId());
            resultSet = preparedStatement.executeQuery();
            if (resultSet.next()) {
                return resultSet.getInt(1);
            }
            connection.commit();
        } catch (SQLException e) {
            return e;
        } finally {
            ConnectionClass.closeConnection(connection, preparedStatement, resultSet);
        }
        return 0;
    }

    public Object initializingMarketStorage(Connection connection, ArrayList<Main_Storage> products, int marketId) {
        PreparedStatement preparedStatement = null;
        try {
            connection.setAutoCommit(false);
            preparedStatement = connection.prepareStatement(StorageRepository.initializingMarketStorage);
            System.out.println(products.size());
            for (Main_Storage product : products) {
                System.out.println("Adding Product ID: " + product.getProduct_id());
                preparedStatement.setInt(1, product.getProduct_id());
                preparedStatement.setInt(2, marketId);
                preparedStatement.executeUpdate();
            }
            return true;
        } catch (SQLException e) {
            System.out.println(e.getMessage() + " initializingMarketStorage ");
            ConnectionClass.rollbackConnection(connection);
            return e;
        }

    }


}
