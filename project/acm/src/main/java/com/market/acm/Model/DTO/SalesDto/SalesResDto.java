package com.market.acm.Model.DTO.SalesDto;

public class SalesResDto {

    private int saleId;
    private int productId;
    private String category;
    private String brand;
    private String name;
    private int quantity;
    private float total;


    public SalesResDto(int saleId, int productId, String category, String brand, String name, int quantity, float total) {
        this.saleId = saleId;
        this.productId = productId;
        this.category = category;
        this.brand = brand;
        this.name = name;
        this.quantity = quantity;
        this.total = total;
    }

    @Override
    public String toString() {
        return "SalesResDto{" +
                "saleId=" + saleId +
                ", productId=" + productId +
                ", category='" + category + '\'' +
                ", brand='" + brand + '\'' +
                ", name='" + name + '\'' +
                ", quantity=" + quantity +
                ", total=" + total +
                '}';
    }
}
