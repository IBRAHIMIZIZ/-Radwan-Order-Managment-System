package com.market.acm.Service;

import com.market.acm.Model.DTO.SalesDto.SalesReq;
import com.market.acm.Model.Entities.Main_Storage;
import com.market.acm.Model.Entities.Orders;
import com.market.acm.Model.Repository.MarketRepository;
import com.market.acm.Model.Repository.StorageRepository;
import com.market.acm.Utilities.ConnectionClass;
import com.market.acm.Valdtion.Errors.SqlErrors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

@Service
public class MarketStorageService {

    private Logger logger = LoggerFactory.getLogger(SQLException.class);

    @Autowired
    private SqlErrors sqlErrors = new SqlErrors();


    public Object checkProductQuantity(Connection connection, SalesReq salesReqDto) {
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;
        try {
            preparedStatement = connection.prepareStatement(MarketRepository.checkQuantity);
            preparedStatement.setInt(1, salesReqDto.getProductId());
            preparedStatement.setInt(2, salesReqDto.getMarketId());
            resultSet = preparedStatement.executeQuery();
            if (resultSet.next()) {
                return resultSet.getInt("quantity") >= salesReqDto.getQuantity();
            }
        } catch (SQLException e) {
            System.out.println("Market Storage Service");
            logger.error("Error in check Product Quantity  {} : ", e.getMessage());
            return this.sqlErrors.createDataErrors(e.getErrorCode(), "");
        } finally {
            ConnectionClass.closeConnection(null, preparedStatement, resultSet);
        }
        return salesReqDto;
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
                preparedStatement.setFloat(3, product.getPrice());
                preparedStatement.executeUpdate();
            }
            return true;
        } catch (SQLException e) {
            System.out.println("Market Storage Service");
            logger.error("Error in initializing Market Storage {} : ", e.getMessage());
            ConnectionClass.rollbackConnection(connection);
            return this.sqlErrors.createDataErrors(e.getErrorCode(), "");
        }

    }

    public Object initializingNewProduct(Connection connection, Main_Storage product, ArrayList<Integer> marketId) {
        PreparedStatement preparedStatement = null;
        try {
            for (Integer id : marketId) {
                preparedStatement = connection.prepareStatement(StorageRepository.initializingNewProduct);
                preparedStatement.setInt(1, product.getProduct_id());
                preparedStatement.setInt(2, id);
                preparedStatement.setFloat(3, product.getPrice());
                preparedStatement.executeUpdate();
            }
            return product;
        } catch (SQLException e) {
            ConnectionClass.rollbackConnection(connection);
            System.out.println("Market Storage Service");
            logger.error("Error in initializing New Product  {} : ", e.getMessage());
            return this.sqlErrors.createDataErrors(e.getErrorCode(), "");
        }

    }

    public Object increaseMarketStorage(Connection connection, Orders order) {
        PreparedStatement preparedStatement = null;
        try {
            preparedStatement = connection.prepareStatement(MarketRepository.increaseMarketStorage);
            preparedStatement.setInt(1, order.getQuantity());
            preparedStatement.setInt(2, order.getProduct_id());
            preparedStatement.setInt(3, order.getMarket().getMarket_id());
            preparedStatement.executeUpdate();
        } catch (SQLException e) {
            System.out.println(e.getMessage());
            ConnectionClass.rollbackConnection(connection);
            return this.sqlErrors.createDataErrors(e.getErrorCode(), "");
        } finally {
            ConnectionClass.closeConnection(null, preparedStatement);
        }
        return null;
    }

    public Object decreaseMarketStorage(Connection connection, SalesReq salesReqDto) {
        PreparedStatement preparedStatement = null;
        try {
            preparedStatement = connection.prepareStatement(MarketRepository.decreaseMarketStorage);
            preparedStatement.setInt(1, salesReqDto.getQuantity());
            preparedStatement.setInt(2, salesReqDto.getProductId());
            preparedStatement.setInt(3, salesReqDto.getMarketId());
            preparedStatement.executeUpdate();
        } catch (SQLException e) {
            System.out.println(e.getMessage());
            ConnectionClass.rollbackConnection(connection);
            return this.sqlErrors.createDataErrors(e.getErrorCode(), " decreaseMarketStorage");
        } finally {
            ConnectionClass.closeConnection(null, preparedStatement);
        }
        return salesReqDto;
    }

    public Object getProductId(Connection connection, SalesReq salesReqDto) {
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;
        try {
            preparedStatement = connection.prepareStatement(MarketRepository.getProductIdByName);
            preparedStatement.setString(1, salesReqDto.getProductName());
            resultSet = preparedStatement.executeQuery();
            if (resultSet.next()) {
                return resultSet.getInt("product_id");
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
            ConnectionClass.rollbackConnection(connection);
            return this.sqlErrors.createDataErrors(e.getErrorCode(), "");
        } finally {
            ConnectionClass.closeConnection(null, preparedStatement, resultSet);
        }
        return salesReqDto;
    }

    public Object getAllProductsInMarketById(int id) {
        PreparedStatement preparedStatement = null;
        Connection connection = ConnectionClass.getConnection();
        ArrayList<Main_Storage> allProductsInMarket = new ArrayList<>();
        ResultSet resultSet = null;
        try {
            preparedStatement = connection.prepareStatement(MarketRepository.getAllProductsInMarketById);
            preparedStatement.setInt(1, id);
            resultSet = preparedStatement.executeQuery();
            while (resultSet.next()) {
                allProductsInMarket.add(new Main_Storage(
                        resultSet.getInt("product_id"),
                        resultSet.getFloat("price"),
                        resultSet.getInt("quantity"),
                        resultSet.getString("name"),
                        resultSet.getString("category"),
                        resultSet.getString("brand")));
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
            ConnectionClass.rollbackConnection(connection);
            return sqlErrors.createDataErrors(e.getErrorCode(), "");
        } finally {
            ConnectionClass.closeConnection(connection, preparedStatement, resultSet);
        }
        return allProductsInMarket;
    }

}
