package com.market.acm.Model.Repository;

public class StorageRepository {

    public static final String addProduct = "insert into main_storage values(null,?,?,?,?,?)";
    public static final String addQuantity = "UPDATE main_storage SET quantity = quantity + ? WHERE product_id = ?";
    public static final String findProduct = "SELECT product_id FROM main_storage WHERE name = ? AND category = ? AND brand = ?";
    public static final String deleteProduct = "DELETE FROM main_storage WHERE product_id = ?";
    public static final String getAllMainStorageProducts = "select * from main_storage";
    public static final String getPrice = "select price from main_storage where product_id = ?";
    public static final String initializingMarketStorage = "insert into market_storage values (null,?,?,0,?)";
    public static final String initializingSales = "insert into sales values (null,?,?,?,?,0,0)";
    public static final String getInitializingMarketSales = "insert into market_sales values (?,?)";
    public static final String getQuantity = "select quantity from main_storage where product_id = ?";
    public static final String subtractQuantity = "UPDATE main_storage SET quantity = quantity - ? WHERE product_id = ?";
    public static final String initializingNewProduct = "insert into market_storage values(null,?,?,0,?)";
    public static final String initializingNewProductSales = "insert into sales values(null,?,?,?,?,0,0)";
    public static final String initializingNewProductMarketSales = "insert into market_sales values(?,?)";
    public static final String updateProductSale = "UPDATE sales SET quantity = quantity + ?, total = total + (? * ?) WHERE sale_id = ?";
    public static final String updateProductInformation = "UPDATE sales AS s JOIN main_storage AS ms ON s.product_id = ms.product_id SET ms.category = ?, ms.brand = ?, ms.name = ?, s.category = ?, s.brand = ?, s.name = ? WHERE ms.product_id = ?";
    public static final String updatePrice = "UPDATE market_storage AS mks JOIN main_storage AS ms ON mks.product_id = ms.product_id SET ms.price = ?, mks.price = ? WHERE ms.product_id = ?";
}
