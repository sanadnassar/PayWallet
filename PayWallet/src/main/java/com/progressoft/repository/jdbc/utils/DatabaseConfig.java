package com.progressoft.repository.jdbc.utils;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConfig {

    public static Connection getConnection() throws SQLException {
        String dbUrl = System.getenv("DB_URL");
        String dbUsername = System.getenv("DB_USER");
        String dbPassword = System.getenv("DB_PASSWORD");

        if (dbUrl == null) dbUrl = "jdbc:postgresql://localhost:5432/postgres";
        if (dbUsername == null) dbUsername = "myuser";
        if (dbPassword == null) dbPassword = "mypassword";

        return DriverManager.getConnection(dbUrl, dbUsername, dbPassword);
    }
}