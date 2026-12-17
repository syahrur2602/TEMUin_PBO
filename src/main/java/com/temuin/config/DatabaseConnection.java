
package com.temuin.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.io.InputStream;
import java.io.IOException;
import java.util.Properties;

public class DatabaseConnection {

    private static final String CONFIG_FILE =
            "/application.properties";

    public static Connection getConnection()
            throws SQLException {

        Properties properties = new Properties();

        try (InputStream input =
                DatabaseConnection.class
                        .getResourceAsStream(CONFIG_FILE)) {

            if (input == null) {
                throw new IllegalStateException(
                        "File konfigurasi database tidak ditemukan."
                );
            }

            properties.load(input);

        } catch (IOException e) {
            throw new IllegalStateException(
                    "Gagal membaca konfigurasi database.", e
            );
        }

        String host = properties.getProperty("db.host");
        String port = properties.getProperty("db.port");
        String database = properties.getProperty("db.name");
        String username = properties.getProperty("db.username");
        String password = properties.getProperty("db.password");

        String url = "jdbc:postgresql://" + host + ":"
                + port + "/" + database;

        return DriverManager.getConnection(
                url, username, password
        );
    }
}
