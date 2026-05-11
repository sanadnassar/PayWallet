package com.progressoft.repository.jdbc.utils;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConfig {
    private static final String url = "jdbc:postgresql://localhost:5432/postgres";
    private static final String username = "myuser";
    private static final String password = "mypassword";

    private DatabaseConfig() {
        throw new UnsupportedOperationException("This is a utility class and it does not have a constructor");
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, username, password);
    }

}
