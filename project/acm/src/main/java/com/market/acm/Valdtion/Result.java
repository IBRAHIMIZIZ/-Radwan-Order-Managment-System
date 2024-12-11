package com.market.acm.Valdtion;

import com.market.acm.Model.DTO.MarketDto.MarketLoginDto;
import com.market.acm.Model.DTO.UserDto.EmpLoginResponse;
import com.market.acm.Model.Entities.Admin;
import com.market.acm.Model.Entities.Market_Manager;
import com.market.acm.Valdtion.Errors.SqlErrors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.sql.SQLException;

@Service
public class Result {

    @Autowired
    SqlErrors sqlErrors = new SqlErrors();

    public ResponseEntity<String> saveUserResponse(String email) {
        return ResponseEntity.badRequest().body(email + " Email already used");
    }

    public ResponseEntity<Object> getLoginResponse(Object status) {
        if (status instanceof EmpLoginResponse || status instanceof Market_Manager || status instanceof Admin||status instanceof MarketLoginDto)
            return ResponseEntity.ok().body(status);
        else
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
    }
    public Object result(Object status) {
        if (status instanceof SQLException)
            return this.sqlErrors.createDataErrors(((SQLException) status).getErrorCode(), "");
        else
            return ResponseEntity.ok().body(status);
    }


}
