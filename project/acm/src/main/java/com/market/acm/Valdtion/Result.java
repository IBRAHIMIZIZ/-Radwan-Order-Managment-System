package com.market.acm.Valdtion;

import com.market.acm.Model.DTO.UserDto.LoginResponse;
import com.market.acm.Valdtion.Errors.SqlErrors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.sql.SQLException;
import java.util.Set;

@Service
public class Result {

    @Autowired
    private SqlErrors errors = new SqlErrors();

    public ResponseEntity<String> saveUserResponse(String email) {

        return ResponseEntity.badRequest().body(email + " Email already used");

    }

    public ResponseEntity<Object> getLoginResponse(Object status) {
        if (status instanceof LoginResponse) {
            return ResponseEntity.ok().body((LoginResponse) status);
        } else if (status instanceof SQLException) {
            return ResponseEntity.internalServerError().build();
        } else
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
    }

    public Object saveMarketResponse(Object status) {

        if (status instanceof SQLException)
            return null;
        else
            return status;

    }

//    public Object createDataErrors(SQLException exception, String data) {
//        if (this.errors.getUsedData() == exception.getErrorCode())
//            return ResponseEntity.status(HttpStatus.CONFLICT).body("this data : " + data + " already used");
//        else if (this.errors.getRequiredData() == exception.getErrorCode())
//            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("this data : " + data + " required");
//        else if (this.errors.getWrongInput() == exception.getErrorCode())
//            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("this data : " + data + " wrong input");
//        else
//            return createModificationsErrors(exception);
//    }
//
//    public Object createModificationsErrors(SQLException exception) {
//        Set<Integer> errorCodes = this.errors.getDeleteUpdateError();
//        for (Integer errorCode : errorCodes) {
//            if (this.errors.getUsedData() == errorCode)
//                return ResponseEntity.status(HtpStatus.FORBIDDEN).body("We could not modify your data ");
//        }
//        return createServerErrors(exception);
//    }
//
//    public Object createServerErrors(SQLException exception) {
//        Set<Integer> serverErrors = this.errors.getServerErrors();
//        for (Integer errorCode : serverErrors) {
//            if (this.errors.getUsedData() == exception.getErrorCode())
//                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
//        }
//        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).build();
//    }


}
