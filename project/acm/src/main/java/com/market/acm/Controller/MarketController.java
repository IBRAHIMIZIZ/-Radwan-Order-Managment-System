package com.market.acm.Controller;

import com.market.acm.Model.DTO.MarketDto.SellProductReq;
import com.market.acm.Model.Entities.Market;
import com.market.acm.Service.MarketService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/market")
public class MarketController {
    @Autowired
    private  MarketService service ;


}
