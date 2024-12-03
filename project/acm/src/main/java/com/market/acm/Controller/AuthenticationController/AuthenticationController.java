package com.market.acm.Controller.AuthenticationController;

import com.market.acm.Authentication.Authentication;
import com.market.acm.Model.DTO.UserDto.EmpLoginResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(path = "/Admin/authentication")
@CrossOrigin
public class AuthenticationController {
    private final Authentication authentication;

    public AuthenticationController(Authentication authentication) {
        this.authentication = authentication;
    }

    @PostMapping(path = "/Dashboard")
    public ResponseEntity<EmpLoginResponse> checkAuthentication(@RequestBody EmpLoginResponse loginResponse) {
        return this.authentication.AdminDashboard(loginResponse);
    }
//    @PostMapping(path = "/Dashboard")
//    public Object checkAuthentication(@RequestBody LoginResponse loginResponse) {
//        return this.authentication.adminDashboard(loginResponse);
//    }
}
