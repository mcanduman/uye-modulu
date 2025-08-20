package com.ticaretodasi.firma.config;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class DatabaseConfig {

    private static final String PROPERTIES_FILE = "database.properties";
    private static final Properties properties = new Properties();
    private static String url;
    private static String user;
    private static String password;

    // Static initializer to load properties and driver only once.
    static {
        try (InputStream input = DatabaseConfig.class.getClassLoader().getResourceAsStream(PROPERTIES_FILE)) {
            if (input == null) {
                throw new RuntimeException("Sorry, unable to find " + PROPERTIES_FILE);
            }
            properties.load(input);
            url = properties.getProperty("db.url");
            user = properties.getProperty("db.user");
            password = properties.getProperty("db.password");

            // Load the database driver
            Class.forName("org.postgresql.Driver");
            
        } catch (IOException e) {
            throw new RuntimeException("Error loading database properties file: " + PROPERTIES_FILE, e);
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("PostgreSQL JDBC Driver not found.", e);
        }
    }

    /**
     * Gets a new connection to the database.
     * 
     * @return A new Connection object.
     * @throws SQLException if a database access error occurs.
     */
    public static Connection getConnection() throws SQLException {
        if (url == null) {
            throw new SQLException("Database URL is not configured. Check your " + PROPERTIES_FILE);
        }
        return DriverManager.getConnection(url, user, password);
    }
}
