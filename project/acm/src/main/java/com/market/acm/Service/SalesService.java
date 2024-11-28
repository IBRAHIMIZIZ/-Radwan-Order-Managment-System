package com.market.acm.Service;

import com.market.acm.Model.DTO.SalesDto.SalesReq;
import com.market.acm.Model.Entities.Main_Storage;
import com.market.acm.Model.Repository.MarketRepository;
import com.market.acm.Model.Repository.StorageRepository;
import com.market.acm.Utilities.ConnectionClass;
import com.market.acm.Valdtion.Errors.SqlErrors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.sql.*;
import java.util.ArrayList;


@Service
public class SalesService {
    private Logger logger = LoggerFactory.getLogger(SQLException.class);

    @Autowired
    private SqlErrors sqlErrors = new SqlErrors();

    public Object initializingMarketSales(Connection connection, int market_id, ArrayList<Integer> sale_ids) {
        PreparedStatement preparedStatement = null;
        try {
            for (int i = 0; i < sale_ids.size(); i++) {
                preparedStatement = connection.prepareStatement(StorageRepository.getInitializingMarketSales);
                preparedStatement.setInt(1, market_id);
                preparedStatement.setInt(2, sale_ids.get(i));
                preparedStatement.executeUpdate();
            }
        } catch (SQLException e) {
            logger.error("Sales Service");
            logger.error("error in initializing Market Sales  {} : ", e.getMessage());
            ConnectionClass.rollbackConnection(connection);
            return this.sqlErrors.createDataErrors(e.getErrorCode(), "");
        }
        return sale_ids;
    }

    public Object initializingSales(Connection connection, ArrayList<Main_Storage> products) {
        ResultSet resultSet = null;
        ArrayList<Integer> sale_ids = new ArrayList<>();
        PreparedStatement preparedStatement = null;
        try {
            for (int i = 0; i < products.size(); i++) {
                preparedStatement = connection.prepareStatement(StorageRepository.initializingSales, Statement.RETURN_GENERATED_KEYS);
                preparedStatement.setInt(1, products.get(i).getProduct_id());
                preparedStatement.setString(2, products.get(i).getCategory());
                preparedStatement.setString(3, products.get(i).getBrand());
                preparedStatement.setString(4, products.get(i).getName());
                preparedStatement.executeUpdate();
                resultSet = preparedStatement.getGeneratedKeys();
                if (resultSet.next()) {
                    sale_ids.add(resultSet.getInt(1));
                }
            }
            return sale_ids;
        } catch (SQLException e) {
            logger.error("Sales Service");
            logger.error("error in initializing Sales  {} : ", e.getMessage());
            return this.sqlErrors.createDataErrors(e.getErrorCode(), "");
        }

    }

    public Object initializingNewProductSales(Connection connection, Main_Storage product, int numberOfMarkets) {
        ArrayList<Integer> sale_ids = new ArrayList<>();
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;
        try {
            for (int i = 0; i < numberOfMarkets; i++) {
                preparedStatement = connection.prepareStatement("insert into sales values(null,?,?,?,?,0,0)", Statement.RETURN_GENERATED_KEYS);//pid c b n
                preparedStatement.setInt(1, product.getProduct_id());
                preparedStatement.setString(2, product.getCategory());
                preparedStatement.setString(3, product.getBrand());
                preparedStatement.setString(4, product.getName());
                preparedStatement.executeUpdate();
                resultSet = preparedStatement.getGeneratedKeys();
                if (resultSet.next()) {
                    sale_ids.add(resultSet.getInt(1));
                }
            }
        } catch (SQLException e) {
            logger.error("Sales Service");
            logger.error("error in initializing New Product Sales  {} : ", e.getMessage());
            return this.sqlErrors.createDataErrors(e.getErrorCode(), "");
        }
        return sale_ids;
    }

    public Object initializingNewProductMarketSales(Connection connection, ArrayList<Integer> market_ids, ArrayList<Integer> sale_ids) {
        PreparedStatement preparedStatement = null;
        try {
            for (int i = 0; i < market_ids.size(); i++) {
                preparedStatement = connection.prepareStatement("insert into market_sales values(?,?)");
                preparedStatement.setInt(1, market_ids.get(i));
                preparedStatement.setInt(2, sale_ids.get(i));
                preparedStatement.addBatch();
            }
            preparedStatement.executeBatch();
        } catch (SQLException e) {
            logger.error("Sales Service");
            logger.error("error in initializing New Product Sales  {} : ", e.getMessage());
            return this.sqlErrors.createDataErrors(e.getErrorCode(), "");
        }
        return true;
    }


}
