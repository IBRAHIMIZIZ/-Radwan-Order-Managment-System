package com.market.acm.Model.Mapper;

import com.market.acm.Model.DTO.MarketDto.MarketReqDto;
import com.market.acm.Model.Entities.Market;

public class MarketReqToMarket {

    public Market reqToMarket(MarketReqDto marketReqDto) {
        Market market = new Market();
        market.setCity(marketReqDto.getCity());
        return market;
    }


}
