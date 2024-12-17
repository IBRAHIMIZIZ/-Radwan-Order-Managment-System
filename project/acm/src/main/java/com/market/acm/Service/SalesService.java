package com.market.acm.Service;

import com.market.acm.Model.DTO.MarketDto.MarketsTotalSales;
import com.market.acm.Model.DTO.SalesDto.SalesReq;
import com.market.acm.Model.DTO.SalesDto.SalesResDto;
import com.market.acm.Model.DTO.SalesDto.TotalSales;
import com.market.acm.Model.Entities.Main_Storage;
import com.market.acm.Model.Entities.Sales;
import com.market.acm.Model.Repository.MarketRepository;
import com.market.acm.Model.Repository.StorageRepository;
import com.market.acm.Utilities.ConnectionClass;
import com.market.acm.Valdtion.Errors.SqlErrors;
import com.market.acm.Valdtion.Result;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.sql.*;
import java.util.ArrayList;


@Service
public class SalesService {
    private Logger logger = LoggerFactory.getLogger(SQLException.class);

    @Autowired
    private SqlErrors sqlError = new SqlErrors();

    @Autowired
    private Result result = new Result();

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
            return sqlError.createDataErrors(e.getErrorCode(), "");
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
            return sqlError.createDataErrors(e.getErrorCode(), "");
        }

    }

    public Object initializingNewProductSales(Connection connection, Main_Storage product, int numberOfMarkets) {
        ArrayList<Integer> sale_ids = new ArrayList<>();
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;
        try {
            for (int i = 0; i < numberOfMarkets; i++) {
                preparedStatement = connection.prepareStatement(StorageRepository.initializingNewProductSales, Statement.RETURN_GENERATED_KEYS);//pid c b n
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
            ConnectionClass.rollbackConnection(connection);
            logger.error("Sales Service");
            logger.error("error in initializing New Product Sales  {} : ", e.getMessage());
            return sqlError.createDataErrors(e.getErrorCode(), "");
        }
        return sale_ids;
    }

    public Object initializingNewProductMarketSales(Connection connection, ArrayList<Integer> market_ids, ArrayList<Integer> sale_ids) {
        PreparedStatement preparedStatement = null;
        try {
            for (int i = 0; i < market_ids.size(); i++) {
                preparedStatement = connection.prepareStatement(StorageRepository.initializingNewProductMarketSales);
                preparedStatement.setInt(1, market_ids.get(i));
                preparedStatement.setInt(2, sale_ids.get(i));
                preparedStatement.executeUpdate();
            }

        } catch (SQLException e) {
            ConnectionClass.rollbackConnection(connection);
            logger.error("Sales Service");
            logger.error("error in initializing New Product Sales  {} : ", e.getMessage());
            return sqlError.createDataErrors(e.getErrorCode(), "");
        }
        return true;
    }

    public Object getSaleId(Connection connection, SalesReq salesReqDto) {
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;
        try {
            preparedStatement = connection.prepareStatement(MarketRepository.getSaleIdByMarketIdAndProductName);
            preparedStatement.setInt(1, salesReqDto.getMarketId());
            preparedStatement.setString(2, salesReqDto.getProductName());
            resultSet = preparedStatement.executeQuery();
            if (resultSet.next()) {
                return resultSet.getInt("sale_id");
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
            ConnectionClass.rollbackConnection(connection);
            return this.sqlError.createDataErrors(e.getErrorCode(), "");
        } finally {
            ConnectionClass.closeConnection(null, preparedStatement, resultSet);
        }
        return this.sqlError.createDataErrors(0, "sale is not found");
    }

    public Object updateSales(Connection connection, SalesReq salesReqDto) {
        PreparedStatement preparedStatement = null;
        try {
            preparedStatement = connection.prepareStatement(StorageRepository.updateProductSale);
            preparedStatement.setInt(1, salesReqDto.getQuantity());
            preparedStatement.setInt(2, salesReqDto.getQuantity());
            preparedStatement.setFloat(3, salesReqDto.getPrice());
            preparedStatement.setInt(4, salesReqDto.getSaleId());
            preparedStatement.executeUpdate();
        } catch (SQLException e) {
            System.out.println(e.getMessage());
            ConnectionClass.rollbackConnection(connection);
            return this.sqlError.createDataErrors(e.getErrorCode(), "updateSales");
        } finally {
            ConnectionClass.closeConnection(null, preparedStatement);
        }
        return salesReqDto;
    }

    public Object getMarketSales(int market_id) {
        Connection connection = ConnectionClass.getConnection();
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;
        ArrayList<Sales> sales = new ArrayList<>();
        try {
            preparedStatement = connection.prepareStatement(MarketRepository.getAllSalesByMarketId);
            preparedStatement.setInt(1, market_id);
            resultSet = preparedStatement.executeQuery();
            while (resultSet.next()) {
                sales.add(new Sales(
                        resultSet.getInt("sale_id"),
                        resultSet.getInt("product_id"),
                        resultSet.getString("category"),
                        resultSet.getString("brand"),
                        resultSet.getString("name"),
                        resultSet.getInt("quantity"),
                        resultSet.getFloat("total")
                ));
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
            ConnectionClass.rollbackConnection(connection);
            return this.sqlError.createDataErrors(e.getErrorCode(), "");
        } finally {
            ConnectionClass.closeConnection(connection, preparedStatement, resultSet);
        }

        return sales;
    }

    public Object getSumTotal(int market_id) {
        Connection connection = ConnectionClass.getConnection();
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;
        try {
            preparedStatement = connection.prepareStatement(MarketRepository.getSumTotal);
            preparedStatement.setInt(1, market_id);
            resultSet = preparedStatement.executeQuery();
            if (resultSet.next()) {
                return new TotalSales(resultSet.getFloat("total_sum"));
            }

        } catch (SQLException e) {
            System.out.println(e.getMessage());
            ConnectionClass.rollbackConnection(connection);
            return this.sqlError.createDataErrors(e.getErrorCode(), "");
        } finally {
            ConnectionClass.closeConnection(connection, preparedStatement, resultSet);
        }
        return sqlError.createDataErrors(0, "");
    }

    public Object getSumTotalForAllMarkets() {
        Connection connection = ConnectionClass.getConnection();
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;
        ArrayList<MarketsTotalSales> marketsTotalSales = new ArrayList<>();
        try {
            preparedStatement = connection.prepareStatement(MarketRepository.getSumTotalForAllMarkets);
            resultSet = preparedStatement.executeQuery();
            while (resultSet.next())
                marketsTotalSales.add(new MarketsTotalSales(resultSet.getInt("market_id"), resultSet.getFloat("total"), resultSet.getString("market_name")));
            return marketsTotalSales;
        } catch (SQLException e) {
            System.out.println(e.getMessage());
            ConnectionClass.rollbackConnection(connection);
            return this.sqlError.createDataErrors(e.getErrorCode(), "");
        } finally {
            ConnectionClass.closeConnection(connection, preparedStatement, resultSet);
        }
    }

    public Object getSaleRecordByMarketNameAndProductName(SalesReq salesReq) {
        Connection connection = ConnectionClass.getConnection();
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;
        try {
            connection.setAutoCommit(false);
            preparedStatement = connection.prepareStatement(MarketRepository.getSaleRecordByMarketNameAndProductName);
            preparedStatement.setString(1, salesReq.getMarketName());
            preparedStatement.setString(2, salesReq.getProductName());
            resultSet = preparedStatement.executeQuery();

            if (resultSet.next()) {
                Sales sale = new Sales(
                        resultSet.getInt("sale_id"),
                        resultSet.getInt("product_id"),
                        resultSet.getString("category"),
                        resultSet.getString("brand"),
                        resultSet.getString("name"),
                        resultSet.getInt("quantity"),
                        resultSet.getFloat("total")
                );
                connection.commit();
                System.out.println(sale);
                return sale;
            }

        } catch (SQLException e) {
            System.out.println(e.getMessage());
            ConnectionClass.rollbackConnection(connection);
            return this.sqlError.createDataErrors(e.getErrorCode(), "");

        } finally {
            ConnectionClass.closeConnection(connection, preparedStatement, resultSet);
        }
        return sqlError.createDataErrors(0, salesReq.getMarketName()+" or "+salesReq.getProductName());
    }


    public static void main(String args[]) {
        SalesReq salesReq = new SalesReq();
        salesReq.setMarketName("cyka");
        salesReq.setProductName("new");
        SalesService test = new SalesService();
        SalesResDto salesResDto = (SalesResDto) test.getSaleRecordByMarketNameAndProductName(salesReq);
        System.out.println(salesResDto);

    }
}
