package com.market.acm.Model.DTO.SalesDto;

public class SalesReq {
    private int saleId;

    private int marketId;

    private int quantity;

    private float price;

    private String productName;

    private String marketName;

    private int productId;

    public String getMarketName() {
        return marketName;
    }

    public void setMarketName(String marketName) {
        this.marketName = marketName;
    }

    public int getProductId() {
        return productId;
    }

    public void setProductId(int productId) {
        this.productId = productId;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public int getSaleId() {
        return saleId;
    }

    public void setSaleId(int saleId) {
        this.saleId = saleId;
    }

    public float getPrice() {
        return price;
    }

    public void setPrice(float price) {
        this.price = price;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public int getMarketId() {
        return marketId;
    }

    public void setMarketId(int marketId) {
        this.marketId = marketId;
    }

    public SalesReq(int marketId , int quantity , int productId) {
        this.marketId = marketId;
        this.quantity = quantity;
        this.productId = productId;
    }

    public SalesReq(){

    }
    public SalesReq(String marketName , String productName ) {
        this.marketName = marketName;
        this.productName = productName;
    }

    @Override
    public String toString() {
        return "SalesReq{" +
                "saleId=" + saleId +
                ", marketId=" + marketId +
                ", quantity=" + quantity +
                ", price=" + price +
                ", productName='" + productName + '\'' +
                ", productId=" + productId +
                '}';
    }
}
