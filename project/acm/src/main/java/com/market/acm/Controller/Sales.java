package com.market.acm.Controller;

import com.market.acm.Model.DTO.SalesDto.SalesReq;
import com.market.acm.Model.DTO.SalesDto.SalesResDto;
import com.market.acm.Service.SalesService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(path = "/sales")
@CrossOrigin
public class Sales {

    @Autowired
    private SalesService salesService = new SalesService();

    @GetMapping(path = "/all-sales")
    public Object getAllSales() {
        return this.salesService.getSumTotalForAllMarkets();
    }

    @GetMapping(path = "/market-sales")
    public Object getMarketSales(@RequestParam int market_id) {
        return this.salesService.getMarketSales(market_id);
    }

    @GetMapping(path = "/total-sales")
    public Object getSalesTotal(@RequestParam int market_id) {
        return this.salesService.getSumTotal(market_id);
    }

    @PostMapping(path = "/get-sale")
    public Object getSale(@RequestBody SalesReq salesReq) {
        return this.salesService.getSaleRecordByMarketNameAndProductName(salesReq);

    }


}
