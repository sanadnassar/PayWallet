package com.progressoft.repository.jdbc.utils;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.ResourceBundle;

public class DatabaseConfig {

    public static Connection getConnection() throws SQLException {
        String dbUrl = System.getenv("DB_URL");
        String dbUsername = System.getenv("DB_USER");
        String dbPassword = System.getenv("DB_PASSWORD");

        if (dbUrl == null || dbUsername == null || dbPassword == null) {
            ResourceBundle rd = ResourceBundle.getBundle("db");

            dbUrl = rd.getString("url");
            dbUsername = rd.getString("username");
            dbPassword = rd.getString("password");
        }

        return DriverManager.getConnection(dbUrl, dbUsername, dbPassword);
    }
}