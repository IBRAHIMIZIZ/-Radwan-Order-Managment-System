package com.market.acm.Model.Entities;

public class Market_Storage {

    private int product_id;

    private int market_number;

    private String quantity;

    private int price;

    public int getProduct_id() {
        return product_id;
    }

    public void setProduct_id(int product_id) {
        this.product_id = product_id;
    }

    public int getMarket_number() {
        return market_number;
    }

    public void setMarket_number(int market_number) {
        this.market_number = market_number;
    }

    public String getQuantity() {
        return quantity;
    }

    public void setQuantity(String quantity) {
        this.quantity = quantity;
    }

    public int getPrice() {
        return price;
    }

    public void setPrice(int price) {
        this.price = price;
    }
}