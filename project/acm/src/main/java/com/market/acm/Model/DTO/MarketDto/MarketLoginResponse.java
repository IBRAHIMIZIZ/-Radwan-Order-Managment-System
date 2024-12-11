package com.market.acm.Model.DTO.MarketDto;

public class MarketLoginResponse {
    private int market_id;

    private int manager_id;

    private String market_name;

    private String city;


    public int getManager_id() {
        return manager_id;
    }

    public void setManager_id(int manager_id) {
        this.manager_id = manager_id;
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


    public int getMarket_id() {
        return market_id;
    }

    public void setMarket_id(int market_id) {
        this.market_id = market_id;
    }

    @Override
    public String toString() {
        return "MarketLoginResponse{" +
                "market_id=" + market_id +
                ", manager_id=" + manager_id +
                ", market_name='" + market_name + '\'' +
                ", city='" + city + '\'' +
                '}';
    }
}
