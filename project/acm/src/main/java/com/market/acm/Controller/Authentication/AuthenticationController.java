package com.market.acm.Controller.Authentication;

import com.market.acm.Authentication.Authentication;
import com.market.acm.Model.DTO.MarketDto.MarketLoginResponse;
import com.market.acm.Model.DTO.UserDto.EmpLoginResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(path = "/authentication")
@CrossOrigin
public class AuthenticationController {
    private final Authentication authentication;

    public AuthenticationController(Authentication authentication) {
        this.authentication = authentication;
    }

    @PostMapping(path = "/admin-page")
    public ResponseEntity<EmpLoginResponse> checkAdminAuthentication(@RequestBody EmpLoginResponse loginResponse) {
        return this.authentication.AdminDashboard(loginResponse);
    }
    @PostMapping(path = "/employee-page")
    public ResponseEntity<EmpLoginResponse> checkEmployeeAuthentication(@RequestBody EmpLoginResponse loginResponse) {
        return this.authentication.employeePage(loginResponse);
    }
    @PostMapping(path = "/manager-page")
    public ResponseEntity<EmpLoginResponse> checkManagerAuthentication(@RequestBody EmpLoginResponse loginResponse) {
        return this.authentication.managerPage(loginResponse);
    }
    @PostMapping(path = "/market-page")
    public Object checkMarketAuthentication(@RequestBody MarketLoginResponse loginResponse) {
        return this.authentication.marketPage(loginResponse);
    }

}
