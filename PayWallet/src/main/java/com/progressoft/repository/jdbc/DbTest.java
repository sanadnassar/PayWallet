package com.progressoft.repository.jdbc;

import com.progressoft.repository.jdbc.DatabaseConfig;
import java.sql.Connection;
import java.sql.DatabaseMetaData;

public class DbTest {
    public static void main(String[] args) {
        try (Connection conn = DatabaseConfig.getConnection()) {
            if (conn != null) {
                DatabaseMetaData metaData = conn.getMetaData();
                System.out.println("Successfully connected to the database.");
                System.out.println("Database Product: " + metaData.getDatabaseProductName());
                System.out.println("Database Version: " + metaData.getDatabaseProductVersion());
            }
        } catch (Exception e) {
            System.err.println("Failed to connect to the database.");
            System.err.println("Error: " + e.getMessage());
            System.err.println("Check if 'my-local-db' is RUNNING in terminal.");
        }
    }
}