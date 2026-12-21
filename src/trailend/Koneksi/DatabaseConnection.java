package trailend.Koneksi;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Utilitas pembukaan koneksi JDBC ke database MySQL Trailend.
 * Membaca konfigurasi dari config/db.properties jika tersedia,
 * atau menggunakan nilai default lokal.
 */
public final class DatabaseConnection {

    private static final String CONFIG_PATH = "config/db.properties";
    private static final String DEFAULT_HOST = "localhost";
    private static final String DEFAULT_PORT = "3306";
    private static final String DEFAULT_DB = "trailend_db";
    private static final String DEFAULT_USER = "root";
    private static final String DEFAULT_PASSWORD = "";

    private DatabaseConnection() {
    }

    /**
     * Membuka koneksi baru ke database MySQL.
     * Pemanggil wajib menutup koneksi menggunakan try-with-resources.
     *
     * @return Connection baru ke database trailend_db
     * @throws SQLException jika koneksi gagal dibuka
     */
    public static Connection getConnection() throws SQLException {
        Properties props = loadProperties();
        String host = props.getProperty("db.host", DEFAULT_HOST).trim();
        String port = props.getProperty("db.port", DEFAULT_PORT).trim();
        String dbName = props.getProperty("db.name", DEFAULT_DB).trim();
        String user = props.getProperty("db.user", DEFAULT_USER).trim();
        String password = props.getProperty("db.password", DEFAULT_PASSWORD);

        String url = String.format(
                "jdbc:mysql://%s:%s/%s?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Makassar",
                host, port, dbName
        );

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("Driver MySQL Connector/J tidak ditemukan.", e);
        }

        return DriverManager.getConnection(url, user, password);
    }

    /**
     * Menguji apakah koneksi database dapat dibuka.
     *
     * @return true jika koneksi valid
     */
    public static boolean testConnection() {
        try (Connection conn = getConnection()) {
            return conn != null && !conn.isClosed();
        } catch (SQLException e) {
            return false;
        }
    }

    private static Properties loadProperties() {
        Properties props = new Properties();
        try (InputStream in = new FileInputStream(CONFIG_PATH)) {
            props.load(in);
        } catch (IOException ignored) {
            // Gunakan default jika config/db.properties belum dibuat
        }
        return props;
    }
}
