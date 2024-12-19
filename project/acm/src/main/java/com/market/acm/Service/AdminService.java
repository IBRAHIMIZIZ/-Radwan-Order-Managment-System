package com.market.acm.Service;

import com.market.acm.Controller.Order;
import com.market.acm.Model.DTO.MarketDto.MarketReqDto;
import com.market.acm.Model.DTO.MarketDto.MarketsTotalSales;
import com.market.acm.Model.DTO.OrderDto.RequestOrder;
import com.market.acm.Model.DTO.OrderDto.ReviewedOrderDto;
import com.market.acm.Model.DTO.UserDto.*;
import com.market.acm.Model.Entities.Admin;
import com.market.acm.Model.Entities.Employee;
import com.market.acm.Model.Entities.Market;
import com.market.acm.Model.Entities.Orders;
import com.market.acm.Model.Mapper.AdminReqToAdmin;
import com.market.acm.Model.Repository.AdminRepository;
import com.market.acm.Model.Repository.EmployeeRepository;
import com.market.acm.Model.Repository.MarketRepository;
import com.market.acm.Utilities.ConnectionClass;
import com.market.acm.Valdtion.Errors.SqlErrors;
import com.market.acm.Valdtion.Result;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

@Service
public class AdminService {

    @Autowired
    private EmployeeService employeeService = new EmployeeService();

    @Autowired
    private ManagerService managerService = new ManagerService();

    @Autowired
    private SqlErrors sqlError = new SqlErrors();

    @Autowired
    private Result result = new Result();

    private static Logger logger = LoggerFactory.getLogger(SQLException.class);

    public Object saveAdmin(AdminReqDTO adminReqDTO) {
        Admin admin = new AdminReqToAdmin().reqToAdmin(adminReqDTO);
        Connection connection = ConnectionClass.getConnection();
        PreparedStatement preparedStatement = null;
        try {
            connection.setAutoCommit(false);
            preparedStatement = connection.prepareStatement(AdminRepository.insertAdmin);
            preparedStatement.setInt(1, admin.getEmployee_id());
            preparedStatement.setString(2, admin.getUsername());
            preparedStatement.setInt(3, admin.getPincode());
            preparedStatement.executeUpdate();
            connection.commit();
        } catch (SQLException e) {
            ConnectionClass.rollbackConnection(connection);
            System.out.println(e.getMessage());
            employeeService.deleteEmployee(admin.getEmployee_id());
            return sqlError.createDataErrors(e.getErrorCode(), "");
        } finally {
            ConnectionClass.closeConnection(connection, preparedStatement);
        }
        return ResponseEntity.ok().body(admin);
    }

    public Object adminLogin(EmpLoginResponse response, Connection connection) {
        AdminReqToAdmin adminReqToAdmin = new AdminReqToAdmin();
        Admin admin = adminReqToAdmin.loginToAdmin(response);
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;
        try {
            preparedStatement = connection.prepareStatement(AdminRepository.adminLogin);
            preparedStatement.setInt(1, response.getEmployee_id());
            resultSet = preparedStatement.executeQuery();
            if (resultSet.next()) {
                admin.setUsername(resultSet.getString("username"));
                admin.setPincode(resultSet.getInt("pincode"));
                return this.result.result(admin);
            } else {
                return ResponseEntity.status(202).body(admin);
            }
        } catch (SQLException e) {
            logger.error("Admin Service");
            logger.error("Error in login  {} : ", e.getMessage());
            return this.sqlError.createDataErrors(e.getErrorCode(), "");
        } finally {
            ConnectionClass.closeConnection(connection, preparedStatement, resultSet);
        }

    }

    public Object addManger(ManagerReqDTO manger) {
        return this.managerService.addMarketManger(manger);
    }

    public Object saveUser(EmployeeReqDTO emp) {
        return this.employeeService.saveEmployee(emp);
    }

    public Object reviewedOrder(int agree, Orders order, int quantity) {
        Connection connection = ConnectionClass.getConnection();
        PreparedStatement preparedStatement = null;
        String response = agree == 1 ? "Accepted" : "Rejected";
        if (agree == 1) {
            if (new MainStorageService().checkQuantity(order.getProduct_id(), quantity)) {
                try {
                    connection.setAutoCommit(false);
                    new MarketStorageService().increaseMarketStorage(connection, order);
                    new MainStorageService().updateMainStorage(connection, order);
                    new OrderService().updateOrderStatus(connection, order);
                    ReviewedOrderDto reviewedOrderDto = new ReviewedOrderDto();
                    reviewedOrderDto.setOrder_id(order.getOrder_id());
                    reviewedOrderDto.setMarket_id(order.getMarket().getMarket_id());
                    reviewedOrderDto.setProduct_id(order.getProduct_id());
                    reviewedOrderDto.setStatus(response);
                    reviewedOrderDto.setQuantity(quantity);
                    new OrderService().insertReviewedOrder(connection, reviewedOrderDto);
                    connection.commit();
                } catch (SQLException e) {
                    System.out.println(e.getMessage());
                    ConnectionClass.rollbackConnection(connection);
                    return this.sqlError.createDataErrors(e.getErrorCode(), "");
                } finally {
                    ConnectionClass.closeConnection(connection, preparedStatement);
                }
            } else {
                return this.sqlError.createDataErrors(25, "Exceeded Quantity"); // Exceeded Quantity, Requested quantity is larger
            }
        } else {
            try {
                connection.setAutoCommit(false);
                new OrderService().updateOrderStatus(connection, order);
                ReviewedOrderDto reviewedOrderDto = new ReviewedOrderDto();
                reviewedOrderDto.setOrder_id(order.getOrder_id());
                reviewedOrderDto.setMarket_id(order.getMarket().getMarket_id());
                reviewedOrderDto.setProduct_id(order.getProduct_id());
                reviewedOrderDto.setStatus(response);
                reviewedOrderDto.setQuantity(0);
                new OrderService().insertReviewedOrder(connection, reviewedOrderDto);
                connection.commit();
            } catch (SQLException e) {
                System.out.println(e.getMessage());
                ConnectionClass.rollbackConnection(connection);
                return this.sqlError.createDataErrors(e.getErrorCode(), "");
            }

        }
        return result.result(order);
    }


    public Object getMarketEmployee(String marketName) {
        return new MarketService().getAllEmployeesByMarket(marketName);
    }

    public Object getMarkets() {
        return new MarketService().getAllMarkets();
    }

    public Object assignEmployeeToMarket(AssigneEmployeeDto assigneEmployeeDto) {
        Connection connection = ConnectionClass.getConnection();
        PreparedStatement preparedStatement = null;
        System.out.println(assigneEmployeeDto.getEmployeeId());
        System.out.println(assigneEmployeeDto.getMarketId());
        try {
            connection.setAutoCommit(false);
            preparedStatement = connection.prepareStatement(AdminRepository.assignEmployeeToMarket);
            preparedStatement.setInt(1, assigneEmployeeDto.getMarketId());
            preparedStatement.setInt(2, assigneEmployeeDto.getEmployeeId());
            preparedStatement.executeUpdate();
            preparedStatement = connection.prepareStatement(EmployeeRepository.assignEmployeeToMarket);
            preparedStatement.setInt(1, assigneEmployeeDto.getEmployeeId());
            preparedStatement.executeUpdate();
            connection.commit();
            return assigneEmployeeDto;
        } catch (SQLException exception) {
            logger.error("Admin Service");
            logger.error("Error Assigning Employee to Market {} : ", exception.getMessage());
            return sqlError.createDataErrors(exception.getErrorCode(), "");
        } finally {
            ConnectionClass.closeConnection(connection, preparedStatement);
        }
    }

    public Object getAllMarketsWithoutManager() {
        Connection connection = ConnectionClass.getConnection();
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;
        ArrayList<Market> markets = new ArrayList<>();

        try {
            connection.setAutoCommit(false);
            preparedStatement = connection.prepareStatement(MarketRepository.getAllMarketsWithoutManager);
            resultSet = preparedStatement.executeQuery();
            while (resultSet.next()) {
                markets.add(new Market(
                        resultSet.getInt("market_id"),
                        resultSet.getString("market_name"),
                        resultSet.getString("city")));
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
