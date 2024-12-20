package com.market.acm.Authentication;

import com.market.acm.Model.DTO.MarketDto.MarketLoginDto;
import com.market.acm.Model.DTO.MarketDto.MarketLoginResponse;
import com.market.acm.Model.DTO.UserDto.EmpLoginResponse;
import com.market.acm.Utilities.ConnectionClass;
import com.market.acm.Valdtion.Errors.SqlErrors;
import com.market.acm.Valdtion.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.ModelAndView;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

@Service
public class Authentication {
    @Autowired
    private SqlErrors sqlErrors = new SqlErrors();

    @Autowired
    private Result result = new Result();

    public ResponseEntity<EmpLoginResponse> AdminDashboard(EmpLoginResponse response) {
        String role = "admin";
        if (role.equals(response.getRole()))
            return ResponseEntity.ok().body(response);
        else
            return ResponseEntity.notFound().build();
    }

    public ResponseEntity<EmpLoginResponse> employeePage(EmpLoginResponse response) {
        String role = "employee";
        if (role.equals(response.getRole()))
            return ResponseEntity.ok().body(response);
        else
            return ResponseEntity.notFound().build(); //ACM@Y3TUNwounDcopEgr
    }

    public ResponseEntity<EmpLoginResponse> managerPage(EmpLoginResponse response) {
        String role = "manager";
        System.out.println("managerPage");
        if (role.equals(response.getRole()))
            return ResponseEntity.ok().body(response);
        else
            return ResponseEntity.notFound().build(); //ACM@Y3TUNwounDcopEgr
    }

    public ResponseEntity<?> marketPage(MarketLoginResponse response) {
        Connection connection = ConnectionClass.getConnection();
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;

        System.out.println("Market ID: " + response.getMarket_id());

        try {
            preparedStatement = connection.prepareStatement("SELECT EXISTS(SELECT 1 FROM market WHERE market_id = ?)");
            preparedStatement.setInt(1, response.getMarket_id());

            resultSet = preparedStatement.executeQuery();

            if (resultSet.next()) {
                boolean exists = resultSet.getBoolean(1);
                if (exists) {
                    return ResponseEntity.ok().body(response);
                } else {
                    return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Market does not exist");
                }
            }
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Unexpected response");
        } catch (SQLException e) {
            System.out.println("SQL Error: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(this.sqlErrors.createDataErrors(e.getErrorCode(), ""));
        } finally {
            ConnectionClass.closeConnection(connection, preparedStatement, resultSet);
        }
    }


}
