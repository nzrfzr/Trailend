package trailend.Imple;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import trailend.Entity.Peminjam;
import trailend.Interface.PeminjamInterface;
import trailend.Koneksi.DatabaseConnection;

/**
 * Implementasi JDBC untuk CRUD data peminjam.
 */
public class PeminjamImple implements PeminjamInterface {

    @Override
    public boolean insert(Peminjam peminjam) throws SQLException {
        validatePeminjam(peminjam);
        String kode = trimOrNull(peminjam.getKodePeminjam());
        String nik = trimOrNull(peminjam.getNik());
        if (kode != null && isKodeExists(kode, 0)) {
            throw new SQLException("Kode peminjam '" + kode + "' sudah terdaftar.");
        }
        if (nik != null && isNikExists(nik, 0)) {
            throw new SQLException("NIK '" + nik + "' sudah terdaftar.");
        }
        String sql = "INSERT INTO peminjam (kode_peminjam, nama_lengkap, nik, no_telepon, alamat, status) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, kode);
            ps.setString(2, peminjam.getNamaLengkap().trim());
            ps.setString(3, nik);
            ps.setString(4, peminjam.getNoTelepon().trim());
            ps.setString(5, trimOrNull(peminjam.getAlamat()));
            ps.setString(6, peminjam.getStatus() != null ? peminjam.getStatus() : "AKTIF");
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean update(Peminjam peminjam) throws SQLException {
        if (peminjam == null || peminjam.getIdPeminjam() <= 0) {
            throw new SQLException("Data peminjam tidak valid.");
        }
        validatePeminjam(peminjam);
        String kode = trimOrNull(peminjam.getKodePeminjam());
        String nik = trimOrNull(peminjam.getNik());
        if (kode != null && isKodeExists(kode, peminjam.getIdPeminjam())) {
            throw new SQLException("Kode peminjam '" + kode + "' sudah terdaftar.");
        }
        if (nik != null && isNikExists(nik, peminjam.getIdPeminjam())) {
            throw new SQLException("NIK '" + nik + "' sudah terdaftar.");
        }
        String sql = "UPDATE peminjam SET kode_peminjam = ?, nama_lengkap = ?, nik = ?, no_telepon = ?, "
                + "alamat = ?, status = ? WHERE id_peminjam = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, kode);
            ps.setString(2, peminjam.getNamaLengkap().trim());
            ps.setString(3, nik);
            ps.setString(4, peminjam.getNoTelepon().trim());
            ps.setString(5, trimOrNull(peminjam.getAlamat()));
            ps.setString(6, peminjam.getStatus() != null ? peminjam.getStatus() : "AKTIF");
            ps.setInt(7, peminjam.getIdPeminjam());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean setStatus(int idPeminjam, String status) throws SQLException {
        if (!"AKTIF".equalsIgnoreCase(status) && !"NONAKTIF".equalsIgnoreCase(status)) {
            throw new SQLException("Status peminjam tidak valid.");
        }
        String sql = "UPDATE peminjam SET status = ? WHERE id_peminjam = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status.toUpperCase());
            ps.setInt(2, idPeminjam);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public Peminjam getById(int idPeminjam) throws SQLException {
        String sql = "SELECT * FROM peminjam WHERE id_peminjam = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idPeminjam);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
                return null;
            }
        }
    }

    @Override
    public List<Peminjam> getAll(String keyword, String status) throws SQLException {
        List<Peminjam> list = new ArrayList<>();
        StringBuilder sb = new StringBuilder("SELECT * FROM peminjam WHERE 1=1 ");
        List<Object> params = new ArrayList<>();

        if (keyword != null && !keyword.trim().isEmpty()) {
            sb.append("AND (COALESCE(kode_peminjam, '') LIKE ? OR nama_lengkap LIKE ? "
                    + "OR COALESCE(nik, '') LIKE ? OR no_telepon LIKE ?) ");
            String pattern = "%" + keyword.trim() + "%";
            params.add(pattern);
            params.add(pattern);
            params.add(pattern);
            params.add(pattern);
        }
        if (status != null && !status.trim().isEmpty() && !"SEMUA".equalsIgnoreCase(status)) {
            sb.append("AND status = ? ");
            params.add(status.trim().toUpperCase());
        }
        sb.append("ORDER BY nama_lengkap ASC");

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sb.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    @Override
    public List<Peminjam> getAllAktif() throws SQLException {
        return getAll(null, "AKTIF");
    }

    @Override
    public boolean isNikExists(String nik, int excludeId) throws SQLException {
        if (nik == null || nik.trim().isEmpty()) {
            return false;
        }
        String sql = "SELECT COUNT(*) FROM peminjam WHERE nik = ? AND id_peminjam <> ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nik.trim());
            ps.setInt(2, excludeId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    @Override
    public boolean isKodeExists(String kodePeminjam, int excludeId) throws SQLException {
        if (kodePeminjam == null || kodePeminjam.trim().isEmpty()) {
            return false;
        }
        String sql = "SELECT COUNT(*) FROM peminjam WHERE LOWER(kode_peminjam) = LOWER(?) AND id_peminjam <> ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, kodePeminjam.trim());
            ps.setInt(2, excludeId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    private void validatePeminjam(Peminjam peminjam) throws SQLException {
        if (peminjam == null) {
            throw new SQLException("Data peminjam tidak boleh kosong.");
        }
        if (peminjam.getNamaLengkap() == null || peminjam.getNamaLengkap().trim().isEmpty()) {
            throw new SQLException("Nama lengkap peminjam wajib diisi.");
        }
        if (peminjam.getNoTelepon() == null || peminjam.getNoTelepon().trim().isEmpty()) {
            throw new SQLException("Nomor telepon wajib diisi.");
        }
        String telp = peminjam.getNoTelepon().trim();
        if (!telp.matches("[0-9+\\-\\s]{6,25}")) {
            throw new SQLException("Format nomor telepon tidak valid (gunakan 6-25 digit/karakter telepon).");
        }
    }

    private Peminjam mapRow(ResultSet rs) throws SQLException {
        Peminjam p = new Peminjam();
        p.setIdPeminjam(rs.getInt("id_peminjam"));
        p.setKodePeminjam(rs.getString("kode_peminjam"));
        p.setNamaLengkap(rs.getString("nama_lengkap"));
        p.setNik(rs.getString("nik"));
        p.setNoTelepon(rs.getString("no_telepon"));
        p.setAlamat(rs.getString("alamat"));
        p.setStatus(rs.getString("status"));
        return p;
    }

    private String trimOrNull(String val) {
        if (val == null) {
            return null;
        }
        String trimmed = val.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
