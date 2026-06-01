package com.progressoft.repository.jdbc.utils;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.ResourceBundle;

public class DatabaseConfig {

    public static Connection getConnection() throws SQLException {

        ResourceBundle rd = ResourceBundle.getBundle("application");

        String dbUrl = rd.getString("db.url") + rd.getString("db.name");
        String dbUsername = rd.getString("db.username");
        String dbPassword = rd.getString("db.password");


        return DriverManager.getConnection(dbUrl, dbUsername, dbPassword);
    }
}