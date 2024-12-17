package com.market.acm.Model.DTO.StorageDTO;

public class UpdatePriceDto {
    private int productId;

    private float price;

    public float getPrice() {
        return price;
    }

    public void setPrice(float price) {
        this.price = price;
    }

    public int getProductId() {
        return productId;
    }

    public void setProductId(int productId) {
        this.productId = productId;
    }
}
