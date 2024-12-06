package com.market.acm.Utilities;

import java.io.FileInputStream;
import java.io.IOException;
import java.sql.*;
import java.util.Properties;

public class ConnectionClass {
    private static final String dbFilePath = "C:\\Users\\ibrah\\Desktop\\backend\\project\\project\\acm\\src\\main\\resources\\DB_Info.txt";
    private static String url = "", username = "", password = "";

    public static Connection getConnection() {
        Connection connection = null;
        try {
            setDbIInfo();
            connection = DriverManager.getConnection(url, username, password);
            System.out.println("connected");
        } catch (SQLException ex) {
            System.out.println(ex.getMessage());
        }
        return connection;
    }

    private static void setDbIInfo() {
        FileInputStream fis = null;
        Properties properties = null;
        try {
            fis = new FileInputStream(dbFilePath);
            properties = new Properties();
            properties.load(fis);
            url = properties.getProperty("url");
            password = properties.getProperty("password");
            username = properties.getProperty("username");
        } catch (IOException ex) {
            System.out.println(ex.getMessage());
        } finally {
            try {
                fis.close();
            } catch (IOException ex) {
                System.out.println(ex.getMessage());
            }
        }

    }

    public static void closeConnection(Connection connection) {
        try {
            if (connection != null)
                connection.close();
//            System.out.println("closed");
        } catch (SQLException ex) {
            System.out.println(ex.getMessage());
        }
    }

    public static void closeConnection(Connection connection, PreparedStatement preparedStatement) {
        try {
            if (connection != null)
                connection.close();
            if (preparedStatement != null)
                preparedStatement.close();
//            System.out.println("closed");
        } catch (SQLException ex) {
            System.out.println(ex.getMessage());
        }

    }

    public static void closeConnection(Connection connection, PreparedStatement preparedStatement, ResultSet resultSet) {
        try {
            if (connection != null)
                connection.close();
            if (preparedStatement != null)
                preparedStatement.close();
            if (resultSet != null)
                resultSet.close();
//            System.out.println("closed");
        } catch (SQLException ex) {
            System.out.println(ex.getMessage());
        }

    }
    public static void rollbackConnection(Connection connection) {
        try {
            connection.rollback();
        } catch (SQLException e) {
            System.out.println(e.getMessage());
            System.out.println(e.getMessage());
        }
    }
    public static void setAutoCommit(Connection connection) {
        try {
            connection.setAutoCommit(true);
        }catch (SQLException ex) {
            System.out.println(ex.getMessage());
        }
    }





}
