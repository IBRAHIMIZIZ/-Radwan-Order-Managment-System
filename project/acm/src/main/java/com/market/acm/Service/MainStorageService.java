package com.market.acm.Service;

import com.market.acm.Model.DTO.SalesDto.SalesReq;
import com.market.acm.Model.DTO.StorageDTO.MainStorageReqDto;
import com.market.acm.Model.Entities.Main_Storage;
import com.market.acm.Model.Entities.Orders;
import com.market.acm.Model.Repository.StorageRepository;
import com.market.acm.Utilities.ConnectionClass;
import com.market.acm.Valdtion.Errors.SqlErrors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.sql.*;
import java.util.AbstractQueue;
import java.util.ArrayList;

@Service
public class MainStorageService {

    private static Logger logger = LoggerFactory.getLogger(SQLException.class);

    @Autowired
    private SqlErrors sqlErrors = new SqlErrors();

    public Object restock(MainStorageReqDto data) {
        Connection connection = ConnectionClass.getConnection();
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;
        int id = -1;
        try {
            connection.setAutoCommit(false);
            preparedStatement = connection.prepareStatement(StorageRepository.findProduct);
            preparedStatement.setString(1, data.getName());
            preparedStatement.setString(2, data.getCategory());
            preparedStatement.setString(3, data.getBrand());
            resultSet = preparedStatement.executeQuery();
            if (resultSet.next()) {
                id = resultSet.getInt("product_id");
            }
            if (id != -1) ;
            {
                preparedStatement.close();
                preparedStatement = connection.prepareStatement(StorageRepository.addQuantity);
                preparedStatement.setInt(1, data.getQuantity());
                preparedStatement.setInt(2, id);
                preparedStatement.executeUpdate();
            }
            connection.commit();
        } catch (SQLException e) {
            ConnectionClass.rollbackConnection(connection);
            logger.error("Main Storage Service");
            logger.error("Error in restock  {} : ", e.getMessage());
            return e;
        } finally {
            ConnectionClass.closeConnection(connection, preparedStatement);
        }
        return true;
    }

    public Object deleteProduct(MainStorageReqDto data) {
        Connection connection = ConnectionClass.getConnection();
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;
        int id = -1;
        try {
            connection.setAutoCommit(false);
            preparedStatement = connection.prepareStatement(StorageRepository.findProduct);
            preparedStatement.setString(1, data.getName());
            preparedStatement.setString(2, data.getCategory());
            preparedStatement.setString(3, data.getBrand());
            resultSet = preparedStatement.executeQuery();
            if (resultSet.next()) {
                id = resultSet.getInt("product_id");
            }
            System.out.println(id);
            if (id != -1) ;
            {
                preparedStatement.close();
                preparedStatement = connection.prepareStatement(StorageRepository.deleteProduct);
                preparedStatement.setInt(1, id);
                preparedStatement.executeUpdate();
            }
            connection.commit();
        } catch (SQLException e) {
            logger.error("Main Storage Service");
            logger.error("Error in deleteProduct  {} : ", e.getMessage());
            return this.sqlErrors.createDataErrors(e.getErrorCode(), "");
        } finally {
            ConnectionClass.closeConnection(connection, preparedStatement);
        }
        return true;
    }

    public Object getAllMainStorageProducts() {
        Connection connection = ConnectionClass.getConnection();
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;
        ArrayList<Main_Storage> products = new ArrayList<>();
        try {
            connection.setAutoCommit(false);
            preparedStatement = connection.prepareStatement(StorageRepository.getAllMainStorageProducts);
            resultSet = preparedStatement.executeQuery();
            while (resultSet.next()) {
                products.add(new Main_Storage(resultSet.getInt("product_id"),
                        resultSet.getFloat("price"),
                        resultSet.getInt("quantity"),
                        resultSet.getString("name"),
                        resultSet.getString("category"),
                        resultSet.getString("brand")
                ));
            }
            connection.commit();
        } catch (SQLException e) {
            ConnectionClass.rollbackConnection(connection);
            logger.error("Main Storage Service");
            logger.error("Error in get All Main Storage Products  {} : ", e.getMessage());
            return e;
        } finally {
            ConnectionClass.closeConnection(connection, preparedStatement, resultSet);
        }
        return products;
    }

    public Object getPrice(int product_id) {
        Connection connection = ConnectionClass.getConnection();
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;
        try {
            connection.setAutoCommit(false);
            preparedStatement = connection.prepareStatement(StorageRepository.getPrice);
            preparedStatement.setInt(1, product_id);
            resultSet = preparedStatement.executeQuery();
            if (resultSet.next()) {
                return resultSet.getInt("price");
            }
            connection.commit();
        } catch (SQLException e) {
            logger.error("Main Storage Service");
            logger.error("Error in get Price  {} : ", e.getMessage());
            return e;
        } finally {
            ConnectionClass.closeConnection(connection, preparedStatement, resultSet);
        }

        return new SQLException();
    }

    public static boolean checkQuantity(int productId, int quantity) {
        Connection connection = ConnectionClass.getConnection();
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;
        try {
            connection.setAutoCommit(false);
            preparedStatement = connection.prepareStatement(StorageRepository.getQuantity);
            preparedStatement.setInt(1, productId);
            resultSet = preparedStatement.executeQuery();
            if (resultSet.next()) {
                return resultSet.getInt(1) >= quantity;
            }
            connection.commit();
        } catch (SQLException exception) {
            logger.error("Main Storage Service");
            logger.error("Error in checkQuantity {} : ", exception.getMessage());
            ConnectionClass.rollbackConnection(connection);
        }
        return false;
    }

    public Object addNewProduct(Main_Storage product) {
        Connection connection = ConnectionClass.getConnection();
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;
        Object status = new Object();
        try {
            connection.setAutoCommit(false);
            preparedStatement = connection.prepareStatement(StorageRepository.addProduct, Statement.RETURN_GENERATED_KEYS);//
            preparedStatement.setString(1, product.getCategory());
            preparedStatement.setString(2, product.getBrand());// c b n q p
            preparedStatement.setString(3, product.getName());
            preparedStatement.setInt(4, product.getQuantity());
            preparedStatement.setFloat(5, product.getPrice());
            preparedStatement.executeUpdate();
            resultSet = preparedStatement.getGeneratedKeys();
            if (resultSet.next()) {
                product.setProduct_id(resultSet.getInt(1));
                System.out.println(product.getProduct_id());
            }
            status = initializingNewProduct(connection, product);
            connection.commit();
            if (status instanceof SQLException)
                return this.sqlErrors.createDataErrors(((SQLException) status).getErrorCode(), "");

        } catch (SQLException e) {
            ConnectionClass.rollbackConnection(connection);
            logger.error("Main Storage Service");
            logger.error("Error in add New Product  {} : ", e.getMessage());
            return this.sqlErrors.createDataErrors(e.getErrorCode(), "");
        } finally {
            ConnectionClass.closeConnection(connection, preparedStatement, resultSet);
        }
        return product;
    }

    public Object initializingNewProduct(Connection connection, Main_Storage product) {
        ArrayList<Integer> market_ids = new ArrayList<>(), sales_ids = new ArrayList<>();
        Object status = new Object();
        MarketService marketService = new MarketService();
        MarketStorageService service = new MarketStorageService();
        SalesService salesService = new SalesService();
        status = marketService.getAllMarketsIds();
        if (status instanceof SQLException)
            return this.sqlErrors.createDataErrors(((SQLException) status).getErrorCode(), "");
        else {
            market_ids = (ArrayList<Integer>) status;
            status = service.initializingNewProduct(connection, product, market_ids);
            if (status instanceof SQLException)
                return this.sqlErrors.createDataErrors(((SQLException) status).getErrorCode(), "");
            else {
                status = salesService.initializingNewProductSales(connection, product, market_ids.size());
                if (status instanceof SQLException)
                    return this.sqlErrors.createDataErrors(((SQLException) status).getErrorCode(), "");
                else {
                    sales_ids = (ArrayList<Integer>) status;
                    status = salesService.initializingNewProductMarketSales(connection, market_ids, sales_ids);
                    if (status instanceof SQLException)
                        return this.sqlErrors.createDataErrors(((SQLException) status).getErrorCode(), "");
                    else
                        return null;
                }
            }
        }
    }

    public Object updateMainStorage(Connection connection, Orders order) {
        PreparedStatement preparedStatement = null;
        try {
            preparedStatement = connection.prepareStatement(StorageRepository.subtractQuantity);
            preparedStatement.setInt(1, order.getQuantity());
            preparedStatement.setInt(2, order.getProduct_id());
            preparedStatement.executeUpdate();
        } catch (SQLException e) {
            System.out.println(e.getMessage());
            ConnectionClass.rollbackConnection(connection);
            return this.sqlErrors.createDataErrors(e.getErrorCode(), "");
        } finally {
            ConnectionClass.closeConnection(null, preparedStatement);
        }
        return null;
    }

    public Object getPrice(Connection connection, SalesReq salesReqDto) {
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;
        try {
            preparedStatement = connection.prepareStatement(StorageRepository.getPrice);
            preparedStatement.setInt(1, salesReqDto.getProductId());
            resultSet = preparedStatement.executeQuery();
            if (resultSet.next()) {
                return resultSet.getFloat("price");
            }
        } catch (SQLException e) {
            logger.error("Main Storage Service");
            logger.error("Error in get Price  {} : ", e.getMessage());
            return e;
        } finally {
            ConnectionClass.closeConnection(null, preparedStatement, resultSet);
        }

        return salesReqDto;
    }

    public Object getProductNameById(SalesReq salesReq, Connection connection) {
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;
        try {
            preparedStatement = connection.prepareStatement("select name from main_storage where product_id=? ");
            preparedStatement.setInt(1, salesReq.getProductId());
            resultSet = preparedStatement.executeQuery();
            if (resultSet.next()) {
                salesReq.setProductName(resultSet.getString("name"));
                return salesReq;
            } else
                return this.sqlErrors.createDataErrors(12, "Product not found");
        } catch (SQLException e) {
            System.out.println(e.getMessage());
            ConnectionClass.rollbackConnection(connection);
            return this.sqlErrors.createDataErrors(e.getErrorCode(), "");
        } finally {
            ConnectionClass.closeConnection(null, preparedStatement, resultSet);
        }

    }

    public static void main(String[] args) {
        Main_Storage product = new Main_Storage();
        MainStorageService service = new MainStorageService();
        product.setPrice(995.99f);
        product.setQuantity(10);
        product.setName("s24");
        product.setCategory("Electronics");
        product.setBrand("samsung");
        service.addNewProduct(product);
        product.setPrice(992.99f);
        product.setQuantity(10);
        product.setName("iphone 16 pro");
        product.setCategory("Electronics");
        product.setBrand("apple");
        service.addNewProduct(product);

    }
}
