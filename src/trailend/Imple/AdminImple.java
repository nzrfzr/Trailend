package trailend.Imple;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import trailend.Entity.Admin;
import trailend.Interface.AdminInterface;
import trailend.Koneksi.DatabaseConnection;

/**
 * Implementasi JDBC untuk autentikasi admin menggunakan PBKDF2 password hashing.
 */
public class AdminImple implements AdminInterface {

    private static final String HASH_PREFIX = "pbkdf2$";
    private static final int ITERATIONS = 65536;
    private static final int KEY_LENGTH = 256;

    @Override
    public Admin authenticate(String username, String password) throws SQLException {
        if (username == null || username.trim().isEmpty() || password == null || password.isEmpty()) {
            return null;
        }
        String sql = "SELECT id_admin, username, password_hash, nama_lengkap, status "
                + "FROM admin WHERE username = ? LIMIT 1";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                String status = rs.getString("status");
                if (!"AKTIF".equalsIgnoreCase(status)) {
                    return null;
                }
                String storedHash = rs.getString("password_hash");
                if (!verifyPassword(password, storedHash)) {
                    return null;
                }
                return new Admin(
                        rs.getInt("id_admin"),
                        rs.getString("username"),
                        storedHash,
                        rs.getString("nama_lengkap"),
                        status
                );
            }
        }
    }

    @Override
    public boolean hasAnyAdmin() throws SQLException {
        String sql = "SELECT COUNT(*) FROM admin";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() && rs.getInt(1) > 0;
        }
    }

    @Override
    public boolean createInitialAdmin(String username, String password, String namaLengkap) throws SQLException {
        if (username == null || username.trim().isEmpty()) {
            throw new SQLException("Username wajib diisi.");
        }
        if (password == null || password.length() < 6) {
            throw new SQLException("Password minimal 6 karakter.");
        }
        if (namaLengkap == null || namaLengkap.trim().isEmpty()) {
            throw new SQLException("Nama lengkap wajib diisi.");
        }
        String hash = hashPassword(password);
        String sql = "INSERT INTO admin (username, password_hash, nama_lengkap, status) VALUES (?, ?, ?, 'AKTIF')";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username.trim());
            ps.setString(2, hash);
            ps.setString(3, namaLengkap.trim());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public Admin getOrCreateDefaultAdmin() throws SQLException {
        String selectSql = "SELECT id_admin, username, password_hash, nama_lengkap, status "
                + "FROM admin WHERE status = 'AKTIF' ORDER BY id_admin ASC LIMIT 1";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(selectSql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return new Admin(
                        rs.getInt("id_admin"),
                        rs.getString("username"),
                        rs.getString("password_hash"),
                        rs.getString("nama_lengkap"),
                        rs.getString("status")
                );
            }
        }
        createInitialAdmin("petugas", "trailend123", "Petugas Trailend");
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(selectSql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return new Admin(
                        rs.getInt("id_admin"),
                        rs.getString("username"),
                        rs.getString("password_hash"),
                        rs.getString("nama_lengkap"),
                        rs.getString("status")
                );
            }
        }
        throw new SQLException("Gagal menyiapkan akun petugas default.");
    }

    public static String hashPassword(String password) {
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        byte[] derived = pbkdf2(password.toCharArray(), salt);
        return HASH_PREFIX
                + Base64.getEncoder().encodeToString(salt)
                + "$"
                + Base64.getEncoder().encodeToString(derived);
    }

    public static boolean verifyPassword(String password, String storedHash) {
        if (storedHash == null || storedHash.isEmpty()) {
            return false;
        }
        if (storedHash.startsWith(HASH_PREFIX)) {
            String[] parts = storedHash.split("\\$");
            if (parts.length != 3) {
                return false;
            }
            byte[] salt = Base64.getDecoder().decode(parts[1]);
            byte[] expected = Base64.getDecoder().decode(parts[2]);
            byte[] actual = pbkdf2(password.toCharArray(), salt);
            return MessageDigest.isEqual(expected, actual);
        }
        return MessageDigest.isEqual(
                password.getBytes(StandardCharsets.UTF_8),
                storedHash.getBytes(StandardCharsets.UTF_8)
        );
    }

    private static byte[] pbkdf2(char[] password, byte[] salt) {
        try {
            PBEKeySpec spec = new PBEKeySpec(password, salt, ITERATIONS, KEY_LENGTH);
            SecretKeyFactory skf = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            return skf.generateSecret(spec).getEncoded();
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            throw new IllegalStateException("Gagal melakukan hash password.", e);
        }
    }
}
