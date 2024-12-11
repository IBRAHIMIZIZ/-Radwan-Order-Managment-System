package com.market.acm.Model.DTO.MarketDto;

public class MarketLoginDto {
    private String market_name;

    private String password;

    public String getMarket_name() {
        return market_name;
    }

    public void setMarket_name(String market_name) {
        this.market_name = market_name;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    @Override
    public String toString() {
        return "MarketLoginDto{" +
                "market_name='" + market_name + '\'' +
                ", password='" + password + '\'' +
                '}';
    }
}
