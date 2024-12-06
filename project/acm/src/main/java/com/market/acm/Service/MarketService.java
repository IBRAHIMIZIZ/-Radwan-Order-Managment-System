package com.market.acm.Service;

import com.market.acm.Model.DTO.MarketDto.MarketLoginDto;
import com.market.acm.Model.DTO.MarketDto.MarketLoginResponse;
import com.market.acm.Model.DTO.MarketDto.MarketReqDto;
import com.market.acm.Model.DTO.SalesDto.SalesReq;
import com.market.acm.Model.Entities.Main_Storage;
import com.market.acm.Model.Entities.Market;
import com.market.acm.Model.Mapper.MarketReqToMarket;
import com.market.acm.Model.Repository.ManagerRepository;
import com.market.acm.Model.Repository.MarketRepository;
import com.market.acm.Model.Repository.OrderRepository;
import com.market.acm.Utilities.ConnectionClass;
import com.market.acm.Utilities.Hashing;
import com.market.acm.Valdtion.Errors.SqlErrors;
import com.market.acm.Valdtion.Result;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.sql.*;
import java.util.ArrayList;

@Service
public class MarketService {
    @Autowired
    private Result result = new Result();

    @Autowired
    private MainStorageService mainStorageService = new MainStorageService();

    @Autowired
    private SalesService salesService = new SalesService();

    @Autowired
    private MarketStorageService marketStorageService = new MarketStorageService();

    @Autowired
    private SqlErrors sqlError = new SqlErrors();

    private Logger logger = LoggerFactory.getLogger(SQLException.class);


    public Object saveMarket(MarketReqDto marketReqDto) {
        Connection connection = ConnectionClass.getConnection();
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;
        Market market = new MarketReqToMarket().reqToMarket(marketReqDto);
        try {
            connection.setAutoCommit(false);
            preparedStatement = connection.prepareStatement(MarketRepository.createMarket, Statement.RETURN_GENERATED_KEYS);
            preparedStatement.setString(1, market.getCity());
            preparedStatement.executeUpdate();
            resultSet = preparedStatement.getGeneratedKeys();
            if (resultSet.next()) {
                market.setMarket_id(resultSet.getInt(1));
                Object status = initializingMarket(market.getMarket_id(), connection);
                connection.commit();
                if (status instanceof SQLException)
                    return status;
            }
        } catch (SQLException e) {
            logger.error("Error in saving market {} : ", e.getMessage());
            ConnectionClass.rollbackConnection(connection);
            return sqlError.createDataErrors(e.getErrorCode(), "");
        } finally {
            ConnectionClass.closeConnection(connection, preparedStatement, resultSet);
        }
        return market;
    }

    public Object initializingMarket(int market_id, Connection connection) {
        Object status = (ArrayList<Main_Storage>) this.mainStorageService.getAllMainStorageProducts();
        ArrayList<Integer> sales_id;
        if (status instanceof ArrayList) {
            ArrayList<Main_Storage> products = (ArrayList<Main_Storage>) status;
            status = this.marketStorageService.initializingMarketStorage(connection, products, market_id);
            if (status instanceof SQLException)
                return status;
            else {
                status = this.salesService.initializingSales(connection, products);
                if (status instanceof SQLException)
                    return status;
                else {
                    sales_id = (ArrayList<Integer>) status;
                    return this.salesService.initializingMarketSales(connection, market_id, sales_id);
                }
            }
        } else
            return status;
    }

    public Object getAllMarketsIds() {
        ArrayList<Integer> ids = new ArrayList<>();
        PreparedStatement preparedStatement = null;
        Connection connection = ConnectionClass.getConnection();
        ResultSet resultSet = null;
        try {
            preparedStatement = connection.prepareStatement("select market_id from market");
            resultSet = preparedStatement.executeQuery();
            while (resultSet.next()) {
                ids.add(resultSet.getInt(1));
            }
        } catch (SQLException e) {
            logger.error("Error in get all markets ids {} : ", e.getMessage());
            return this.sqlError.createServerErrors(e.getErrorCode());
        }
        return ids;
    }

    public Object getMarketId(int orderId) {
        Connection connection = ConnectionClass.getConnection();
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;
        try {
            connection.setAutoCommit(false);
            preparedStatement = connection.prepareStatement(OrderRepository.getMarketIdByOrderId);
            preparedStatement.setInt(1, orderId);
            resultSet = preparedStatement.executeQuery();
            if (resultSet.next()) {
                return resultSet.getInt("market_id");
            }
            connection.commit();
        } catch (SQLException e) {
            System.out.println(e.getMessage());
            ConnectionClass.rollbackConnection(connection);
            return this.sqlError.createDataErrors(e.getErrorCode(), "");
        } finally {
            ConnectionClass.closeConnection(connection, preparedStatement, resultSet);
        }
        return 0;
    }

    public Object sell(SalesReq salesReqDto) {
        Connection connection = ConnectionClass.getConnection();
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;
        MarketStorageService marketStorageService = new MarketStorageService();
        SalesService salesService = new SalesService();
        MainStorageService mainStorageService = new MainStorageService();
        Object status = new Object();
        try {
            connection.setAutoCommit(false);
            status = marketStorageService.getProductId(connection, salesReqDto);
            if (status instanceof Integer) {
                salesReqDto.setProductId((int) status);
            } else {
                return status;
            }
            status = marketStorageService.checkProductQuantity(connection, salesReqDto);
            if (status instanceof Boolean) {
                boolean temp = (boolean) status;
                if (!temp) {
                    return sqlError.createDataErrors(0, ""); // Unavailable quantity
                }
            } else {
                return status;
            }
            status = salesService.getSaleId(connection, salesReqDto);
            if (status instanceof Integer) {
                salesReqDto.setSaleId((int) status);
            } else {
                return status;
            }
            status = mainStorageService.getPrice(connection, salesReqDto);
            if (status instanceof Float) {
                salesReqDto.setPrice((float) status);
            } else {
                return status;
            }
            marketStorageService.decreaseMarketStorage(connection, salesReqDto);
            salesService.updateSales(connection, salesReqDto);
            connection.commit();
        } catch (SQLException e) {
            System.out.println(e.getMessage());
            ConnectionClass.rollbackConnection(connection);
            return this.sqlError.createDataErrors(e.getErrorCode(), "");
        } finally {
            ConnectionClass.closeConnection(connection, preparedStatement, resultSet);
        }
        return salesReqDto;

    }

    //    public Object getAllProductsInMarket(Connection connection, MarketLoginDto marketLoginDto) {
//        PreparedStatement preparedStatement = null;
//        ResultSet resultSet = null;
//        ArrayList<Market_Storage> productsInMarket = new ArrayList<>();
//        try {
//            preparedStatement = connection.prepareStatement(MarketRepository.getAllProductsInMarketById);
//            preparedStatement.setInt(1, marketLoginDto.getMarket_id());
//            resultSet = preparedStatement.executeQuery();
//            while (resultSet.next()) {
//                productsInMarket.add(Market_Storage());
//            }
//        } catch (SQLException e) {
//            System.out.println(e.getMessage());
//            ConnectionClass.rollbackConnection(connection);
//            return this.sqlError.createDataErrors(e.getErrorCode(), "");
//        } finally {
//            ConnectionClass.closeConnection(null, preparedStatement, resultSet);
//        }
//        return marketLoginDto;
//    }
    public Object getManagerIdByMarketId(Connection connection, MarketLoginResponse marketLoginResponse) {
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;
        try {
            preparedStatement = connection.prepareStatement(ManagerRepository.getManagerIdByMarketId);
            preparedStatement.setInt(1, marketLoginResponse.getMarket_id());
            resultSet = preparedStatement.executeQuery();
            if (resultSet.next()) {
                marketLoginResponse.setManager_id(resultSet.getInt("emp_id"));
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
            ConnectionClass.rollbackConnection(connection);
            return this.sqlError.createDataErrors(e.getErrorCode(), "");
        } finally {
            ConnectionClass.closeConnection(null, preparedStatement, resultSet);
        }

        return marketLoginResponse;
    }

    public Object getAllProductsInMarketById(Connection connection, MarketLoginResponse marketLoginResponse, ArrayList<Main_Storage> allProductsInMarket) {
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;
        try {
            preparedStatement = connection.prepareStatement(MarketRepository.getAllProductsInMarketById);
            preparedStatement.setInt(1, marketLoginResponse.getMarket_id());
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
            return this.sqlError.createDataErrors(e.getErrorCode(), "");
        } finally {
            ConnectionClass.closeConnection(null, preparedStatement, resultSet);
        }
        return allProductsInMarket;
    }

    public Object marketLogin(MarketLoginDto marketLoginDto) {
        Connection connection = ConnectionClass.getConnection();
        MarketLoginResponse marketLoginResponse = new MarketLoginResponse();
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;
        marketLoginDto.setPassword(Hashing.hashPassword(marketLoginDto.getPassword()));
        ArrayList<Main_Storage> allProductsInMarket = new ArrayList<>();
        try {
            connection.setAutoCommit(false);
            preparedStatement = connection.prepareStatement(MarketRepository.marketLogin);
            preparedStatement.setString(1, marketLoginDto.getMarket_name());
            preparedStatement.setString(2, marketLoginDto.getPassword());
            resultSet = preparedStatement.executeQuery();

            if (resultSet.next()) {
                marketLoginResponse.setMarket_id(resultSet.getInt("market_id"));
                marketLoginResponse.setMarket_name(resultSet.getString("market_name"));
                marketLoginResponse.setCity(resultSet.getString("city"));
            } else {
                return result.getLoginResponse(marketLoginResponse);
            }
            new MarketService().getManagerIdByMarketId(connection, marketLoginResponse);
            new MarketService().getAllProductsInMarketById(connection, marketLoginResponse, allProductsInMarket);
            connection.commit();
        } catch (SQLException e) {
            System.out.println(e.getMessage());
            ConnectionClass.rollbackConnection(connection);
            return this.sqlError.createDataErrors(e.getErrorCode(), "");
        } finally {
            ConnectionClass.closeConnection(connection, preparedStatement, resultSet);
        }
        return allProductsInMarket;
    }
}
