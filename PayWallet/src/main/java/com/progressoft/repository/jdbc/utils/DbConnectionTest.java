package com.progressoft.repository.jdbc.utils;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.SQLException;

public class DbConnectionTest {
    public static void main(String[] args) {
        try (Connection connection = DatabaseConfig.getConnection()) {
            if (connection == null) {
                System.out.println("Database connection is null");
                return;
            }
            DatabaseMetaData metaData = connection.getMetaData();
            System.out.println("Successfully connected to the database.");
            System.out.println("Database Product: " + metaData.getDatabaseProductName());
            System.out.println("Database Version: " + metaData.getDatabaseProductVersion());
        } catch (SQLException e) {
            System.err.println("Failed to connect to the database.");
            System.err.println("Error: " + e.getMessage());
            System.err.println("Check if 'my-local-db' is RUNNING in terminal.");
        } catch (Exception e) {
            System.out.println("Error occurred while trying to connect to database");
            System.out.println("Error: " + e.getMessage());
        }
    }
}