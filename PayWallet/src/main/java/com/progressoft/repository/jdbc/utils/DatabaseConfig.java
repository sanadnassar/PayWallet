package com.progressoft.repository.jdbc.utils;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.ResourceBundle;

public class DatabaseConfig {

    public static Connection getConnection() throws SQLException {

        ResourceBundle rd = ResourceBundle.getBundle("application");

        String dbUrl = rd.getString("url") + rd.getString("dbname");
        String dbUsername = rd.getString("username");
        String dbPassword = rd.getString("password");


        return DriverManager.getConnection(dbUrl, dbUsername, dbPassword);
    }
}