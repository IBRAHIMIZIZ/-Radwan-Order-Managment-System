package com.market.acm.Model.Entities;

public class Sales {

    private int sale_id;
    private int product_id;
    private String category;
    private String name;
    private String brand;
    private int quantity;
    private float total;

    public Sales(int sale_id, int product_id, String category, String brand, String name, int quantity, float total) {
        this.sale_id = sale_id;
        this.product_id = product_id;
        this.category = category;
        this.name = name;
        this.quantity = quantity;
        this.total = total;
        this.brand = brand;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public int getSale_id() {
        return sale_id;
    }

    public void setSale_id(int sale_id) {
        this.sale_id = sale_id;
    }

    public int getProduct_id() {
        return product_id;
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

    public float getTotal() {
        return total;
    }

    public void setTotal(float total) {
        this.total = total;
    }

    @Override
    public String toString() {
        return "Sales{" +
                "sale_id=" + sale_id +
                ", product_id=" + product_id +
                ", category='" + category + '\'' +
                ", name='" + name + '\'' +
                ", brand='" + brand + '\'' +
                ", quantity=" + quantity +
                ", total=" + total +
                '}';
    }
}