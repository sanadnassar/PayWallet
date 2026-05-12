package com.progressoft.repository.jdbc.utils;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ResourceBundle;

public class DatabaseConfig {

    public static Connection getConnection() throws SQLException {
        ResourceBundle rd = ResourceBundle.getBundle("db");
        Connection connection = null;

        String dbUrl = rd.getString("url");
        String dbUsername = rd.getString("username");
        String dbPassword = rd.getString("password");

        return DriverManager.getConnection(dbUrl, dbUsername, dbPassword);
    }
}
