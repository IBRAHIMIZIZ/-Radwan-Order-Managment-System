package com.market.acm.Authentication;

import com.market.acm.Model.DTO.UserDto.EmpLoginResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.ModelAndView;

@Service
public class Authentication {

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
            return ResponseEntity.notFound().build();// //ACM@Y3TUNwounDcopEgr
    }
    public ResponseEntity<EmpLoginResponse> managerPage(EmpLoginResponse response) {
        String role = "manager";
        if (role.equals(response.getRole()))
            return ResponseEntity.ok().body(response);
        else
            return ResponseEntity.notFound().build();// //ACM@Y3TUNwounDcopEgr
    }


}
