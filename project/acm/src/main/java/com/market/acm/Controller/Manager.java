package com.market.acm.Controller;
import com.market.acm.Model.DTO.OrderDto.RequestOrder;
import com.market.acm.Model.DTO.UserDto.ManagerPinCodeReq;
import com.market.acm.Model.DTO.UserDto.ManagerReqDTO;
import com.market.acm.Model.DTO.UserDto.MangerCheckIdentity;
import com.market.acm.Service.ManagerService;
import com.market.acm.Service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(path = "/manager")
@CrossOrigin
public class Manager {
    @Autowired
    private ManagerService managerService = new ManagerService();

    @PostMapping(path = "/check-identity")
    public Object checkIdentity(@RequestBody MangerCheckIdentity identity){
        return this.managerService.checkIdentity(identity) ;
    }

    @PostMapping(path = "/add-manager-to-market")
    public Object addManagerToMarket(@RequestBody ManagerReqDTO managerReqDTO){
        return this.managerService.addMarketManger(managerReqDTO);
    }

    @PostMapping(path = "/add-pinCode")
    public Object addPinCode(@RequestBody ManagerPinCodeReq pingCodeReq){
        return this.managerService.addPinCode(pingCodeReq);
    }


}
