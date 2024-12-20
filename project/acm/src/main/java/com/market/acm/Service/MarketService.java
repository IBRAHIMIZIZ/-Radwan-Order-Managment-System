package com.market.acm.Service;

import com.market.acm.Model.DTO.MarketDto.*;
import com.market.acm.Model.DTO.SalesDto.SalesReq;
import com.market.acm.Model.Entities.Employee;
import com.market.acm.Model.Entities.Main_Storage;
import com.market.acm.Model.Entities.Market;
import com.market.acm.Model.Mapper.MarketReqToMarket;
import com.market.acm.Model.Repository.EmployeeRepository;
import com.market.acm.Model.Repository.MarketRepository;
import com.market.acm.Model.Repository.OrderRepository;
import com.market.acm.Utilities.ConnectionClass;
import com.market.acm.Utilities.Hashing;
import com.market.acm.Utilities.PasswordGenerator;
import com.market.acm.Valdtion.Errors.SqlErrors;
import com.market.acm.Valdtion.Result;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.HandlerExceptionResolver;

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
    @Qualifier("handlerExceptionResolver")
    @Autowired
    private HandlerExceptionResolver handlerExceptionResolver;


    public Object saveMarket(SaveMarketDto data) {
        Connection connection = ConnectionClass.getConnection();
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;
        Market market = new MarketReqToMarket().reqToMarket(data);
        market.setPassword(PasswordGenerator.generatePassword());
        try {
            connection.setAutoCommit(false);
            preparedStatement = connection.prepareStatement(MarketRepository.createMarket, Statement.RETURN_GENERATED_KEYS);
            preparedStatement.setString(1, market.getMarket_name());
            preparedStatement.setString(2, Hashing.hashPassword(market.getPassword()));
            preparedStatement.setString(3, market.getCity());
            preparedStatement.executeUpdate();
            resultSet = preparedStatement.getGeneratedKeys();
            if (resultSet.next()) {
                market.setMarket_id(resultSet.getInt(1));
                Object status = initializingMarket(market.getMarket_id(), connection);
                connection.commit();
                if (status instanceof SqlErrors)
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

    public Object sell(SellReq sellReq) {
        SalesReq salesReqDto = new SalesReq(sellReq.getMarketId(), sellReq.getQuantity(), sellReq.getProductId()); //int marketId , int quantity , int productId
        Connection connection = ConnectionClass.getConnection();
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;
        MarketStorageService marketStorageService = new MarketStorageService();
        SalesService salesService = new SalesService();
        MainStorageService mainStorageService = new MainStorageService();
        Object status = new Object();
        try {
            connection.setAutoCommit(false);
            status = mainStorageService.getProductNameById(salesReqDto, connection);
            if (status instanceof SalesReq) {
                salesReqDto = (SalesReq) status;
                status = marketStorageService.checkProductQuantity(connection, salesReqDto);
                if (status instanceof Boolean) {
                    boolean temp = (boolean) status;
                    if (!temp) {
                        return sqlError.createDataErrors(0, "Unavailable quantity"); // Unavailable quantity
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
            } else {
                return status;
            }
            connection.commit();
        } catch (SQLException e) {
            System.out.println(e.getMessage());
            ConnectionClass.rollbackConnection(connection);
            return this.sqlError.createDataErrors(e.getErrorCode(), "");
        } finally {
            ConnectionClass.closeConnection(connection, preparedStatement, resultSet);
        }
        System.out.println(salesReqDto);
        return salesReqDto;

    }


    public Object marketLogin(MarketLoginDto marketLoginDto) {
        Connection connection = ConnectionClass.getConnection();
        MarketLoginResponse marketLoginResponse = new MarketLoginResponse();
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;
        ArrayList<Main_Storage> products = new ArrayList<>();
        Object status = new Object();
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
            status = new ManagerService().getManagerIdByMarketId(connection, marketLoginResponse);
            if (status instanceof SQLException)
                return this.sqlError.createDataErrors(0, "");
            else {
                connection.commit();
                return result.result(marketLoginResponse);
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
            ConnectionClass.rollbackConnection(connection);
            return this.sqlError.createDataErrors(e.getErrorCode(), "");
        } finally {
            ConnectionClass.closeConnection(connection, preparedStatement, resultSet);
        }
    }

    public Object getMarketProducts(int id) {
        return this.marketStorageService.getAllProductsInMarketById(id);
    }


    public Object getAllMarkets() {
        Connection connection = ConnectionClass.getConnection();
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;
        ArrayList<MarketResponse> allMarket = new ArrayList<>();
        try {
            connection.setAutoCommit(false);
            preparedStatement = connection.prepareStatement(MarketRepository.getAllMarkets);
            resultSet = preparedStatement.executeQuery();
            while (resultSet.next()) {
                allMarket.add(new MarketResponse(
                        resultSet.getInt("market_id"),
                        resultSet.getString("city"),
                        resultSet.getString("market_name")

                ));
            }
            connection.commit();
            if (allMarket.size() > 0){
                System.out.println("here");
                return ResponseEntity.ok(allMarket);
            }
            else{
                System.out.println("here----2");
                return ResponseEntity.notFound().build();
            }

        } catch (SQLException e) {
            System.out.println(e.getMessage());
            ConnectionClass.rollbackConnection(connection);
            return this.sqlError.createDataErrors(e.getErrorCode(), "");
        } finally {
            ConnectionClass.closeConnection(connection, preparedStatement, resultSet);
        }
    }

    public Object getAllEmployeesByMarket(String marketName) {
        Connection connection = ConnectionClass.getConnection();
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;
        ArrayList<Employee> allEmployees = new ArrayList<>();
        try {
            connection.setAutoCommit(false);
            preparedStatement = connection.prepareStatement(EmployeeRepository.getAllEmployeesByMarket);
            preparedStatement.setString(1, marketName);
            resultSet = preparedStatement.executeQuery();
            while (resultSet.next()) {
                allEmployees.add(new Employee(
                        resultSet.getInt("employee_id"),
                        resultSet.getString("name"),
                        resultSet.getString("birthday"),
                        resultSet.getString("email"),
                        resultSet.getString("role")));
            }
            connection.commit();
            if (allEmployees.size() > 0) {
                return result.result(allEmployees);
            } else
                return ResponseEntity.badRequest().body("market not found");

        } catch (SQLException e) {
            System.out.println(e.getMessage());
            ConnectionClass.rollbackConnection(connection);
            return this.sqlError.createDataErrors(e.getErrorCode(), "");
        } finally {
            ConnectionClass.closeConnection(connection, preparedStatement, resultSet);
        }
    }
    public Object getAllEmployeesByMarketId(int id) {
        Connection connection = ConnectionClass.getConnection();
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;
        ArrayList<Employee> allEmployees = new ArrayList<>();
        try {
            connection.setAutoCommit(false);
            preparedStatement = connection.prepareStatement(EmployeeRepository.getAllEmployeesByMarketId);
            preparedStatement.setInt(1, id);
            resultSet = preparedStatement.executeQuery();
            while (resultSet.next()) {
                allEmployees.add(new Employee(
                        resultSet.getInt("employee_id"),
                        resultSet.getString("name"),
                        resultSet.getString("birthday"),
                        resultSet.getString("email"),
                        resultSet.getString("role")));
            }
            connection.commit();
            if (allEmployees.size() > 0) {
                return result.result(allEmployees);
            } else
                return ResponseEntity.badRequest().body("market not found");

        } catch (SQLException e) {
            System.out.println(e.getMessage());
            ConnectionClass.rollbackConnection(connection);
            return this.sqlError.createDataErrors(e.getErrorCode(), "");
        } finally {
            ConnectionClass.closeConnection(connection, preparedStatement, resultSet);
        }
    }

    public Object addMarketManger(AddMarketEmployee data) {
        Connection connection = ConnectionClass.getConnection();
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;
        try {
            preparedStatement = connection.prepareStatement(MarketRepository.addMarketEmployee);
        } catch (SQLException e) {
            System.out.println(e.getMessage());
            ConnectionClass.rollbackConnection(connection);
            return this.sqlError.createDataErrors(e.getErrorCode(), "");
        } finally {
            ConnectionClass.closeConnection(connection, preparedStatement, resultSet);
        }
        return null;
    }
    public Object getAllMarketsWithoutManager() {
        Connection connection = ConnectionClass.getConnection();
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;
        ArrayList<MarketResponse> markets = new ArrayList<>();

        try {
            connection.setAutoCommit(false);
            preparedStatement = connection.prepareStatement(MarketRepository.getAllMarketsWithoutManager); //int market_id, String city, String market_name
            resultSet = preparedStatement.executeQuery();
            while (resultSet.next()) {
                markets.add(new MarketResponse(
                        resultSet.getInt("market_id"),
                        resultSet.getString("city"),
                        resultSet.getString("market_name")));
            }
            connection.commit();
            return markets;
        } catch (SQLException exception) {
            logger.error("Admin Service");
            logger.error("Error Getting All Markets Without Manager {} : ", exception.getMessage());
            return sqlError.createDataErrors(exception.getErrorCode(), "");
        } finally {
            ConnectionClass.closeConnection(connection, preparedStatement, resultSet);
        }
    }


}
