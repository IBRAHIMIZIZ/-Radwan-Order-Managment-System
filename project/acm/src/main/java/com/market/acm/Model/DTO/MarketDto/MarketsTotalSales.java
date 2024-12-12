package com.market.acm.Model.DTO.MarketDto;

public class MarketsTotalSales {
    private int market_id;
    private String market_name;
    private float market_sum_total;

    public MarketsTotalSales(int market_id, float market_sum_total, String market_name) {
        this.market_id = market_id;
        this.market_sum_total = market_sum_total;
        this.market_name = market_name;
    }

    public int getMarket_id() {
        return market_id;
    }

    public void setMarket_id(int market_id) {
        this.market_id = market_id;
    }

    public float getMarket_sum_total() {
        return market_sum_total;
    }

    public void setMarket_sum_total(float market_sum_total) {
        this.market_sum_total = market_sum_total;
    }

    public String getMarket_name() {
        return market_name;
    }

    public void setMarket_name(String market_name) {
        this.market_name = market_name;
    }

    @Override
    public String toString() {
        return "MarketsTotalSales{" +
                "market_id=" + market_id +
                ", market_name='" + market_name + '\'' +
                ", market_sum_total=" + market_sum_total +
                '}';
    }
}

