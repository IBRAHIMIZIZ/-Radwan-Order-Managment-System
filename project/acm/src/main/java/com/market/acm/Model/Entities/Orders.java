package com.market.acm.Model.Entities;

public class Orders {

    private int order_id;
    private int product_id;
    private int quantity;
    private Market market;
    private String status;

    public Orders(int order_id, int product_id, int quantity, String status) {
        this.order_id = order_id;
        this.product_id = product_id;
        this.quantity = quantity;
        this.status = status;
    }

    public Orders(int order_id, int product_id, int quantity, String status, Market market) {
        this.order_id = order_id;
        this.product_id = product_id;
        this.quantity = quantity;
        this.status = status;
        this.market = market;
    }

    public Orders() {

    }

    public Market getMarket() {
        return market;
    }

    public void setMarket(Market market) {
        this.market = market;
    }

    public int getOrder_id() {
        return order_id;
    }

    public void setOrder_id(int order_id) {
        this.order_id = order_id;
    }

    public int getProduct_id() {
        return product_id;
    }

    public void setProduct_id(int product_id) {
        this.product_id = product_id;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}