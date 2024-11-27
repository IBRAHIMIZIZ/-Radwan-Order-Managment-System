package com.market.acm.Service;

import com.market.acm.Model.DTO.StorageDTO.MainStorageReqDto;
import com.market.acm.Model.Entities.Main_Storage;
import com.market.acm.Model.Repository.StorageRepository;
import com.market.acm.Utilities.ConnectionClass;
import org.springframework.stereotype.Service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

@Service
public class MainStorageService {

    public Object addProduct(MainStorageReqDto data) {
        Connection connection = ConnectionClass.getConnection();
        PreparedStatement preparedStatement = null;
        try {
            preparedStatement = connection.prepareStatement(StorageRepository.addProduct);
            preparedStatement.setString(1, data.getCategory());
            preparedStatement.setString(2, data.getName());
            preparedStatement.setInt(3, data.getQuantity());
            preparedStatement.setString(4, data.getBrand());
            preparedStatement.setFloat(5, data.getPrice());
            preparedStatement.executeUpdate();
            connection.commit();
        } catch (SQLException e) {
            ConnectionClass.rollbackConnection(connection);
            return e;
        } finally {
            ConnectionClass.closeConnection(connection, preparedStatement);
        }
        return true;
    }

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
            ConnectionClass.rollbackConnection(connection);
            return e;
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
            System.out.println(products.size());
            connection.commit();
        } catch (SQLException e) {
            System.out.println(e.getMessage());
            ConnectionClass.rollbackConnection(connection);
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
            return e;
        } finally {
            ConnectionClass.closeConnection(connection, preparedStatement, resultSet);
        }

        return null;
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
            System.out.println(exception.getMessage());
            ConnectionClass.rollbackConnection(connection);
        }
        return false;
    }
}
