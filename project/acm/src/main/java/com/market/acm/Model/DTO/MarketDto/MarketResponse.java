package com.market.acm.Model.DTO.MarketDto;

public class MarketResponse {

    private int market_id;

    private String market_name;

    private String city;

    public int getMarket_id() {
        return market_id;
    }

    public void setMarket_id(int market_id) {
        this.market_id = market_id;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getMarket_name() {
        return market_name;
    }

    public void setMarket_name(String market_name) {
        this.market_name = market_name;
    }

    public MarketResponse(int market_id, String city, String market_name) {
        this.market_id = market_id;
        this.city = city;
        this.market_name = market_name;
    }

    public MarketResponse() {

    }
}
