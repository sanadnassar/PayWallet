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
            ResourceBundle rd = ResourceBundle.getBundle("application");

            if (dbUrl == null) {
                String baseUrl = rd.getString("db.url");
                String dbName = rd.getString("db.name");

                if (baseUrl.endsWith("/")) {
                    dbUrl = baseUrl + dbName;
                } else {
                    dbUrl = baseUrl + "/" + dbName;
                }
            }

            if (dbUsername == null) {
                dbUsername = rd.getString("db.username");
            }

            if (dbPassword == null) {
                dbPassword = rd.getString("db.password");
            }
        }

        return DriverManager.getConnection(dbUrl, dbUsername, dbPassword);
    }
}