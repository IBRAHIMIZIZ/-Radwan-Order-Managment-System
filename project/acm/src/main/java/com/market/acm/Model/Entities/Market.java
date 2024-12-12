package com.market.acm.Model.Entities;

import java.util.ArrayList;

public class Market {

    private int market_id;

    private String market_name;

    private String city;

    private ArrayList<Employee> employees;

    private Employee MarketManger;

    public Market(int market_id) {
        this.market_id = market_id;
    }

    public Market(int market_id, String market_name, String city) {
        this.market_id = market_id;
        this.market_name = market_name;
        this.city = city;
    }

    public String toString() {
        return "Market{" +
                "market_id=" + market_id +
                ", market_name='" + market_name + '\'' +
                ", city='" + city + '\'' +
                '}';
    }

    public Market() {
    }

    public ArrayList<Employee> getEmployees() {
        return employees;
    }

    public void setEmployees(ArrayList<Employee> employees) {
        this.employees = employees;
    }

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

    public Employee getMarketManger() {
        return MarketManger;
    }

    public void setMarketManger(Employee marketManger) {
        MarketManger = marketManger;
    }

    public String getMarket_name() {
        return market_name;
    }

    public void setMarket_name(String market_name) {
        this.market_name = market_name;
    }
}

