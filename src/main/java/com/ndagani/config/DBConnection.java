
package com.ndagani.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;
import java.io.InputStream;
import java.io.IOException;

public class DBConnection {

    private static final Properties properties =
            new Properties();

    // Load database configuration
    static {
        try (InputStream input =
                     DBConnection.class.getResourceAsStream(
                             "/db.properties")) {

            if (input == null) {
                throw new IOException(
                        "db.properties not found!"
                );
            }

            properties.load(input);

        } catch (IOException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    // Establish MySQL connection
    public static Connection getConnection()
            throws SQLException {

        String url = properties.getProperty("db.url");
        String username = properties.getProperty("db.username");
        String password = properties.getProperty("db.password");

        return DriverManager.getConnection(
                url,
                username,
                password
        );
    }
}
