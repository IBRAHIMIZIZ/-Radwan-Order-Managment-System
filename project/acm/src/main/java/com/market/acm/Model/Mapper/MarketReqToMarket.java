package com.market.acm.Model.Mapper;

import com.market.acm.Model.DTO.MarketDto.MarketReqDto;
import com.market.acm.Model.Entities.Market;
import com.market.acm.Service.SaveMarketDto;

public class MarketReqToMarket {

    public Market reqToMarket(SaveMarketDto data) {
        Market market = new Market();
        market.setCity(data.getCity());
        market.setMarket_name(data.getMarket_name());
        return market;
    }


}
