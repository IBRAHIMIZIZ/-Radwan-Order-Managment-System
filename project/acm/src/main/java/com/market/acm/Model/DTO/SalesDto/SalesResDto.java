package com.market.acm.Model.DTO.SalesDto;

public class SalesResDto {

    private final int saleId;
    private final int productId;
    private final String category;
    private final String brand;
    private final String name;
    private final int quantity;
    private final float total;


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
