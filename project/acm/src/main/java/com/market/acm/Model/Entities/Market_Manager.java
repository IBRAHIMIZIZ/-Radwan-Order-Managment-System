package com.market.acm.Model.Entities;

public class Market_Manager extends Employee {

    private int pincode;

    private int market_id;

    public int getPincode() {
        return pincode;
    }

    public void setPincode(int pincode) {
        this.pincode = pincode;
    }

    public int getMarket_id() {
        return market_id;
    }

    public void setMarket_id(int market_id) {
        this.market_id = market_id;
    }

    @Override
    public String toString() {
        return "Market_Manager{" +
                ", pincode=" + pincode +
                ", market_id=" + market_id +
                '}';
    }
}