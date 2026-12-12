package com.klu.servis.config;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class DBConnection {
    private static DBConnection instance;
    private Connection connection;

    private static final String VARSAYILAN_URL = "jdbc:mysql://localhost:8889/arac_servis_db?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
    private static final String VARSAYILAN_USER = "root";
    private static final String VARSAYILAN_PASSWORD = "root";

    private DBConnection() {
        Properties props = ayarDosyasiniYukle();
        String url = props.getProperty("db.url", VARSAYILAN_URL).trim();
        String user = props.getProperty("db.user", VARSAYILAN_USER).trim();
        String password = props.getProperty("db.password", VARSAYILAN_PASSWORD).trim();

        try {
            this.connection = DriverManager.getConnection(url, user, password);
        } catch (SQLException e) {
            throw new RuntimeException("Veritabanı bağlantısı kurulamadı (" + url + "): " + e.getMessage(), e);
        }
    }

    private Properties ayarDosyasiniYukle() {
        Properties props = new Properties();
        File hariciDosya = new File("config.properties");
        if (hariciDosya.exists()) {
            try (InputStream is = new FileInputStream(hariciDosya)) {
                props.load(is);
                return props;
            } catch (Exception ignored) {}
        }
        try (InputStream is = getClass().getClassLoader().getResourceAsStream("config.properties")) {
            if (is != null) {
                props.load(is);
            }
        } catch (Exception ignored) {}
        return props;
    }

    public static synchronized DBConnection getInstance() {
        try {
            if (instance == null || instance.getConnection() == null || instance.getConnection().isClosed()) {
                instance = new DBConnection();
            }
        } catch (SQLException e) {
            instance = new DBConnection();
        }
        return instance;
    }

    public Connection getConnection() {
        return connection;
    }
}
