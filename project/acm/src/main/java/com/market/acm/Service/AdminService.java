package com.market.acm.Service;

import com.market.acm.Model.DTO.OrderDto.ReviewedOrderDto;
import com.market.acm.Model.DTO.UserDto.AdminReqDTO;
import com.market.acm.Model.DTO.UserDto.EmployeeReqDTO;
import com.market.acm.Model.DTO.UserDto.ManagerReqDTO;
import com.market.acm.Model.Entities.Admin;
import com.market.acm.Model.Entities.Employee;
import com.market.acm.Model.Entities.Market;
import com.market.acm.Model.Entities.Orders;
import com.market.acm.Model.Mapper.AdminReqToAdmin;
import com.market.acm.Model.Repository.AdminRepository;
import com.market.acm.Model.Repository.MarketRepository;
import com.market.acm.Model.Repository.OrderRepository;
import com.market.acm.Utilities.ConnectionClass;
import com.market.acm.Valdtion.Errors.SqlErrors;
import com.market.acm.Valdtion.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

import com.market.acm.Model.Repository.StorageRepository;

@Service
public class AdminService {

    @Autowired
    private EmployeeService employeeService = new EmployeeService();

    @Autowired
    private ManagerService managerService = new ManagerService();

    @Autowired
    private SqlErrors sqlError = new SqlErrors();

    public Object saveAdmin(AdminReqDTO adminReqDTO, EmployeeReqDTO employeeReqDTO) {
        Employee employee = (Employee) employeeService.saveEmployee(employeeReqDTO);
        Admin admin = new AdminReqToAdmin().reqToAdmin(adminReqDTO, employee);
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

        return null;
    }

    public Object addManger(ManagerReqDTO manger) {
        return this.managerService.addMarketManger(manger);
    }

    public Object validateOrder(ArrayList<Orders> orders, int orderId) {
        for (Orders order : orders) {
            if (order.getOrder_id() == orderId) {
                Market market = new Market();
                market.setMarket_id((int) getMarketId(orderId));
                order.setMarket(market);
                return order;
            }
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

        return orders;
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

    public Object reviewedOrder(int agree, Orders order, int quantity) {
        Connection connection = ConnectionClass.getConnection();
        PreparedStatement preparedStatement = null;
        String response = agree == 1 ? "Accepted" : "Rejected";
        if (agree == 1) {
            if (MainStorageService.checkQuantity(order.getProduct_id(), quantity)) {
                try {
                    connection.setAutoCommit(false);
                    updateMarketStorage(connection, order);
                    updateMainStorage(connection, order);
                    updateOrderStatus(connection, order);
                    ReviewedOrderDto reviewedOrderDto = new ReviewedOrderDto();
                    reviewedOrderDto.setOrder_id(order.getOrder_id());
                    reviewedOrderDto.setMarket_id(order.getMarket().getMarket_id());
                    reviewedOrderDto.setProduct_id(order.getProduct_id());
                    reviewedOrderDto.setStatus(response);
                    reviewedOrderDto.setQuantity(quantity);
                    insertReviewedOrder(connection, reviewedOrderDto);
                    connection.commit();
                } catch (SQLException e) {
                    System.out.println(e.getMessage());
                    ConnectionClass.rollbackConnection(connection);
                    return this.sqlError.createDataErrors(e.getErrorCode(), "");
                } finally {
                    ConnectionClass.closeConnection(connection, preparedStatement);
                }
            } else {
                return null; // Exceeded Quantity, Requested quantity is larger
            }
        } else {
            updateOrderStatus(connection, order);
            ReviewedOrderDto reviewedOrderDto = new ReviewedOrderDto();
            reviewedOrderDto.setOrder_id(order.getOrder_id());
            reviewedOrderDto.setMarket_id(order.getMarket().getMarket_id());
            reviewedOrderDto.setProduct_id(order.getProduct_id());
            reviewedOrderDto.setStatus(response);
            reviewedOrderDto.setQuantity(0);
            insertReviewedOrder(connection, reviewedOrderDto);
        }
        return null;
    }

    public Object updateMarketStorage(Connection connection, Orders order) {
        PreparedStatement preparedStatement = null;
        try {
            preparedStatement = connection.prepareStatement(MarketRepository.updateMarketStorage);
            preparedStatement.setInt(1, order.getQuantity());
            preparedStatement.setInt(2, order.getProduct_id());
            preparedStatement.setInt(3, order.getMarket().getMarket_id());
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

    public Object updateMainStorage(Connection connection, Orders order) {
        PreparedStatement preparedStatement = null;
        try {
            preparedStatement = connection.prepareStatement(StorageRepository.subtractQuantity);
            preparedStatement.setInt(1, order.getQuantity());
            preparedStatement.setInt(2, order.getProduct_id());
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
}
