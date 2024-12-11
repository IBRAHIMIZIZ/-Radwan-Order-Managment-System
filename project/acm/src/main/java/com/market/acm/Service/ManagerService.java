package com.market.acm.Service;

import com.market.acm.Model.DTO.MarketDto.MarketLoginResponse;
import com.market.acm.Model.DTO.UserDto.EmpLoginResponse;
import com.market.acm.Model.DTO.UserDto.ManagerReqDTO;
import com.market.acm.Model.DTO.OrderDto.RequestOrder;
import com.market.acm.Model.DTO.UserDto.MangerCheckIdentity;
import com.market.acm.Model.Entities.Market_Manager;
import com.market.acm.Model.Mapper.MangerMapper;
import com.market.acm.Model.Repository.ManagerRepository;
import com.market.acm.Utilities.ConnectionClass;
import com.market.acm.Valdtion.Errors.SqlErrors;
import com.market.acm.Valdtion.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

@Service
public class ManagerService {

    @Autowired
    private SqlErrors sqlError = new SqlErrors();

    @Autowired
    private OrderService orderService = new OrderService();

    @Autowired
    private Result result = new Result();

    public Object addMarketManger(ManagerReqDTO manger) {
        Connection connection = ConnectionClass.getConnection();
        PreparedStatement preparedStatement = null;
        Market_Manager manager = new MangerMapper().reqToAdmin(manger);
        try {
            connection.setAutoCommit(false);
            preparedStatement = connection.prepareStatement(ManagerRepository.addManager);
            preparedStatement.setInt(1, manager.getEmp_id());
            preparedStatement.setInt(2, manger.getPincode());
            preparedStatement.setInt(3, manger.getMarket_id());
            preparedStatement.executeUpdate();
            connection.commit();
        } catch (SQLException exception) {
            System.out.println(exception.getMessage());
            ConnectionClass.rollbackConnection(connection);
        } finally {
            ConnectionClass.closeConnection(connection, preparedStatement);
        }
        return this.result.result(manager);
    }

    public Object requestProduct(RequestOrder order) {
        return this.orderService.requestOrder(order);
    }

    public Object mangerLogin(EmpLoginResponse response, Connection connection) {
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;
        Market_Manager manager = new MangerMapper().loginResponseToManager(response);
        try {
            preparedStatement = connection.prepareStatement("select * from market_manager where emp_id=?");
            preparedStatement.setInt(1, response.getEmployee_id());
            resultSet = preparedStatement.executeQuery();
            if (resultSet.next()) {
                manager.setPincode(resultSet.getInt("pincode"));
                manager.setMarket_id(resultSet.getInt("market_id"));
            }
            return this.result.getLoginResponse(manager);
        } catch (SQLException e) {
            System.out.println(e.getMessage());
            return this.sqlError.createDataErrors(e.getErrorCode(), "");
        }

    }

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
            return e;
        } finally {
            ConnectionClass.closeConnection(null, preparedStatement, resultSet);
        }

        return marketLoginResponse;
    }

    public Object checkIdentity(MangerCheckIdentity identity) {
        Connection connection = ConnectionClass.getConnection();
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;
        try {
            preparedStatement = connection.prepareStatement("select pincode from market_manager where emp_id=? and market_id = ?");
            preparedStatement.setInt(1, identity.getManager_id());
            preparedStatement.setInt(2, identity.getMarket_id());
            resultSet = preparedStatement.executeQuery();
            if (resultSet.next()) {
                int pincode = resultSet.getInt("pincode");
                if (pincode == identity.getPinCode())
                    return ResponseEntity.ok().build();
                else
                    return ResponseEntity.status(401).build();
            } else
                return ResponseEntity.status(401).build();

        } catch (SQLException e) {
            System.out.println(e.getMessage());
            return this.sqlError.createDataErrors(e.getErrorCode(), "");
        }
    }

}
