package com.market.acm.Model.Entities;

public class Main_Storage {

    private int product_id;

    private String category;

    private String brand;

    private String name;

    private int quantity;

    private float price;

    public Main_Storage(int product_id, float price, int quantity, String name, String category , String brand) {
        this.product_id = product_id;
        this.price = price;
        this.quantity = quantity;
        this.name = name;
        this.category = category;
        this.brand = brand;
    }

    public Main_Storage() {
    }

    public int getProduct_id() {
        return product_id;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public void setProduct_id(int product_id) {
        this.product_id = product_id;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public float getPrice() {
        return price;
    }

    public void setPrice(float price) {
        this.price = price;
    }

    @Override
    public String toString() {
        return "Main_Storage{" +
                "product_id=" + product_id +
                ", category='" + category + '\'' +
                ", brand='" + brand + '\'' +
                ", name='" + name + '\'' +
                ", quantity=" + quantity +
                ", price=" + price +
                '}';
    }
}