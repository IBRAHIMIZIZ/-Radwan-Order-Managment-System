package com.market.acm.Controller;

import com.market.acm.Model.DTO.MarketDto.MarketLoginDto;
import com.market.acm.Model.DTO.MarketDto.SellReq;
import com.market.acm.Service.MarketService;
import com.market.acm.Model.DTO.MarketDto.SaveMarketDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RequestMapping(path = "/market")
@RestController
@CrossOrigin
public class Market {

    @Autowired
    private MarketService marketService = new MarketService();


    @PostMapping(path = "/login")
    public Object login(@RequestBody MarketLoginDto marketLoginDto) {
        return this.marketService.marketLogin(marketLoginDto);
    }

    @GetMapping(path = "/products")
    public Object getMarketProducts(@RequestParam int id) {
        return this.marketService.getMarketProducts(id);
    }

    @PostMapping("/sell")
    public Object sell(@RequestBody SellReq sellReq) { // q = 8 , price = 7.57 , q = 0 t = 0
        return this.marketService.sell(sellReq);
    }

    @GetMapping(path = "/market-employees")
    public Object getMarketEmployees(@RequestParam String market_name) {
        return this.marketService.getAllEmployeesByMarket(market_name);
    }

    @GetMapping(path = "/market-employees-id")
    public Object getMarketEmployees(@RequestParam int market_id) {
        return this.marketService.getAllEmployeesByMarketId(market_id);
    }

    @GetMapping(path = "/all")
    public Object getMarkets() {
        return this.marketService.getAllMarkets();
    }

    @PostMapping(path = "/save")
    public Object saveMarket(@RequestBody SaveMarketDto data) {
        return this.marketService.saveMarket(data);
    }

    @GetMapping(path = "/market-without-manager")
    public Object getMarketWithoutManager() {
        return this.marketService.getAllMarketsWithoutManager();
    }


}
