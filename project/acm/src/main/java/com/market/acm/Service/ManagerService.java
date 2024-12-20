package com.market.acm.Service;

import com.market.acm.Model.DTO.MarketDto.MarketLoginResponse;
import com.market.acm.Model.DTO.UserDto.EmpLoginResponse;
import com.market.acm.Model.DTO.UserDto.ManagerPinCodeReq;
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
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

@Service
public class ManagerService {

    @Autowired
    private SqlErrors sqlError = new SqlErrors();

    @Autowired
    private Result result = new Result();

    public Object addMarketManger(ManagerReqDTO manger) {
        PreparedStatement preparedStatement = null;
        Connection connection = ConnectionClass.getConnection();
        Market_Manager manager = new MangerMapper().reqToAdmin(manger);
        try {
            connection.setAutoCommit(false);
            preparedStatement = connection.prepareStatement(ManagerRepository.addManager);
            preparedStatement.setInt(1, manager.getEmployee_id());
            preparedStatement.setInt(2, manger.getMarket_id());
            preparedStatement.executeUpdate();
            connection.commit();
        } catch (SQLException exception) {
            System.out.println(exception.getMessage());
            ConnectionClass.rollbackConnection(connection);
            return new EmployeeService().deleteEmployee(manager.getEmployee_id());
        } finally {
            ConnectionClass.closeConnection(connection, preparedStatement);
        }
        return this.result.result(manager);
    }

    public Object mangerLogin(EmpLoginResponse response, Connection connection) {
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;
        Market_Manager manager = new MangerMapper().loginResponseToManager(response);
        System.out.println(response.getBirthday());
        try {
            preparedStatement = connection.prepareStatement("select * from market_manager where emp_id=?");
            preparedStatement.setInt(1, response.getEmployee_id());
            resultSet = preparedStatement.executeQuery();
            if (resultSet.next()) {
                manager.setPincode(resultSet.getInt("pincode"));
                manager.setMarket_id(resultSet.getInt("market_id"));
                return manager;
            }
            return ResponseEntity.status(202).body(manager);
        } catch (SQLException e) {
            System.out.println(e.getMessage());
            return this.sqlError.createDataErrors(e.getErrorCode(), "");
        }finally {
            ConnectionClass.closeConnection(connection, preparedStatement, resultSet);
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
            return this.sqlError.createDataErrors(e.getErrorCode(), "");
        } finally {
            ConnectionClass.closeConnection(null, preparedStatement, resultSet);
        }

        return marketLoginResponse;
    }

    public ResponseEntity<Void> checkIdentity(MangerCheckIdentity identity) {
        if (identity == null || identity.getManager_id() == 0 || identity.getMarket_id() == 0 || identity.getPinCode() == 0) {
            return ResponseEntity.badRequest().build();
        }
        try (Connection connection = ConnectionClass.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement("SELECT pincode FROM market_manager WHERE emp_id = ? AND market_id = ?")) {
            preparedStatement.setInt(1, identity.getManager_id());
            preparedStatement.setInt(2, identity.getMarket_id());
            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                if (resultSet.next()) {
                    int pincode = resultSet.getInt("pincode");
                    if (pincode == identity.getPinCode()) {
                        return ResponseEntity.ok().build();
                    } else {
                        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
                    }
                } else {
                    return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
                }
            }
        } catch (SQLException e) {
            Logger.getLogger(this.getClass().getName()).log(Level.SEVERE, "Database error", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    public Object addPinCode(ManagerPinCodeReq pinCodeReq) {
        PreparedStatement preparedStatement = null;
        Connection connection = ConnectionClass.getConnection();
        try {
            preparedStatement = connection.prepareStatement("update market_manager set pincode=? where emp_id=?");
            preparedStatement.setInt(1, pinCodeReq.getPin());
            preparedStatement.setInt(2, pinCodeReq.getEmp_id());
            preparedStatement.executeUpdate();
            return this.result.result(pinCodeReq);
        } catch (SQLException e) {
            Logger.getLogger(this.getClass().getName()).log(Level.SEVERE, "Add pin code", e);
            ConnectionClass.rollbackConnection(connection);
            return this.sqlError.createDataErrors(e.getErrorCode(), "");
        } finally {
            ConnectionClass.closeConnection(connection, preparedStatement);
        }
    }


}
