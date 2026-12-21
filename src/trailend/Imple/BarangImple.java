package trailend.Imple;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import trailend.Entity.Barang;
import trailend.Interface.BarangInterface;
import trailend.Koneksi.DatabaseConnection;

/**
 * Implementasi JDBC untuk CRUD barang dan pengelolaan invariant stok.
 */
public class BarangImple implements BarangInterface {

    @Override
    public boolean insert(Barang barang) throws SQLException {
        validateBarang(barang, true);
        if (isKodeExists(barang.getKodeBarang(), 0)) {
            throw new SQLException("Kode barang '" + barang.getKodeBarang().trim() + "' sudah terdaftar.");
        }
        String sql = "INSERT INTO barang (kode_barang, id_kategori, nama_barang, deskripsi, satuan, "
                + "stok_total, stok_tersedia, stok_perbaikan, status) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, barang.getKodeBarang().trim());
            ps.setInt(2, barang.getIdKategori());
            ps.setString(3, barang.getNamaBarang().trim());
            ps.setString(4, trimOrNull(barang.getDeskripsi()));
            ps.setString(5, barang.getSatuan().trim());
            ps.setInt(6, barang.getStokTotal());
            ps.setInt(7, barang.getStokTersedia());
            ps.setInt(8, barang.getStokPerbaikan());
            ps.setString(9, barang.getStatus() != null ? barang.getStatus() : "AKTIF");
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean update(Barang barang) throws SQLException {
        if (barang == null || barang.getIdBarang() <= 0) {
            throw new SQLException("Data barang tidak valid.");
        }
        validateBarang(barang, false);
        if (isKodeExists(barang.getKodeBarang(), barang.getIdBarang())) {
            throw new SQLException("Kode barang '" + barang.getKodeBarang().trim() + "' sudah terdaftar.");
        }
        String sql = "UPDATE barang SET kode_barang = ?, id_kategori = ?, nama_barang = ?, deskripsi = ?, "
                + "satuan = ?, status = ? WHERE id_barang = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, barang.getKodeBarang().trim());
            ps.setInt(2, barang.getIdKategori());
            ps.setString(3, barang.getNamaBarang().trim());
            ps.setString(4, trimOrNull(barang.getDeskripsi()));
            ps.setString(5, barang.getSatuan().trim());
            ps.setString(6, barang.getStatus() != null ? barang.getStatus() : "AKTIF");
            ps.setInt(7, barang.getIdBarang());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean setStatus(int idBarang, String status) throws SQLException {
        if (!"AKTIF".equalsIgnoreCase(status) && !"NONAKTIF".equalsIgnoreCase(status)) {
            throw new SQLException("Status barang tidak valid.");
        }
        String sql = "UPDATE barang SET status = ? WHERE id_barang = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status.toUpperCase());
            ps.setInt(2, idBarang);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean selesaiPerbaikan(int idBarang, int jumlah) throws SQLException {
        if (jumlah <= 0) {
            throw new SQLException("Jumlah barang selesai diperbaiki harus lebih dari 0.");
        }
        String lockSql = "SELECT stok_perbaikan FROM barang WHERE id_barang = ? FOR UPDATE";
        String updateSql = "UPDATE barang SET stok_perbaikan = stok_perbaikan - ?, stok_tersedia = stok_tersedia + ? "
                + "WHERE id_barang = ?";
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement lockPs = conn.prepareStatement(lockSql)) {
                lockPs.setInt(1, idBarang);
                try (ResultSet rs = lockPs.executeQuery()) {
                    if (!rs.next()) {
                        throw new SQLException("Barang tidak ditemukan.");
                    }
                    int stokPerbaikan = rs.getInt("stok_perbaikan");
                    if (jumlah > stokPerbaikan) {
                        throw new SQLException("Jumlah melebihi stok perbaikan saat ini (" + stokPerbaikan + ").");
                    }
                }
                try (PreparedStatement updPs = conn.prepareStatement(updateSql)) {
                    updPs.setInt(1, jumlah);
                    updPs.setInt(2, jumlah);
                    updPs.setInt(3, idBarang);
                    int affected = updPs.executeUpdate();
                    conn.commit();
                    return affected > 0;
                }
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    @Override
    public boolean sesuaikanStok(int idBarang, int stokTotalBaru, int stokTersediaBaru, int stokPerbaikanBaru)
            throws SQLException {
        if (stokTotalBaru < 0 || stokTersediaBaru < 0 || stokPerbaikanBaru < 0) {
            throw new SQLException("Stok tidak boleh bernilai negatif.");
        }
        if (stokTersediaBaru + stokPerbaikanBaru > stokTotalBaru) {
            throw new SQLException("Stok tersedia + stok perbaikan tidak boleh melebihi stok total.");
        }
        String sql = "UPDATE barang SET stok_total = ?, stok_tersedia = ?, stok_perbaikan = ? WHERE id_barang = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, stokTotalBaru);
            ps.setInt(2, stokTersediaBaru);
            ps.setInt(3, stokPerbaikanBaru);
            ps.setInt(4, idBarang);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public Barang getById(int idBarang) throws SQLException {
        String sql = "SELECT b.*, k.nama_kategori FROM barang b "
                + "JOIN kategori k ON k.id_kategori = b.id_kategori "
                + "WHERE b.id_barang = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idBarang);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
                return null;
            }
        }
    }

    @Override
    public List<Barang> getAll(String keyword, Integer idKategori, String status) throws SQLException {
        List<Barang> list = new ArrayList<>();
        StringBuilder sb = new StringBuilder(
                "SELECT b.*, k.nama_kategori FROM barang b "
                + "JOIN kategori k ON k.id_kategori = b.id_kategori WHERE 1=1 ");
        List<Object> params = new ArrayList<>();

        if (keyword != null && !keyword.trim().isEmpty()) {
            sb.append("AND (b.kode_barang LIKE ? OR b.nama_barang LIKE ?) ");
            String pattern = "%" + keyword.trim() + "%";
            params.add(pattern);
            params.add(pattern);
        }
        if (idKategori != null && idKategori > 0) {
            sb.append("AND b.id_kategori = ? ");
            params.add(idKategori);
        }
        if (status != null && !status.trim().isEmpty() && !"SEMUA".equalsIgnoreCase(status)) {
            sb.append("AND b.status = ? ");
            params.add(status.trim().toUpperCase());
        }
        sb.append("ORDER BY b.nama_barang ASC");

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
    public List<Barang> getAllAktif() throws SQLException {
        return getAll(null, null, "AKTIF");
    }

    @Override
    public boolean isKodeExists(String kodeBarang, int excludeId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM barang WHERE LOWER(kode_barang) = LOWER(?) AND id_barang <> ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, kodeBarang.trim());
            ps.setInt(2, excludeId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    private void validateBarang(Barang barang, boolean checkStock) throws SQLException {
        if (barang == null) {
            throw new SQLException("Data barang tidak boleh kosong.");
        }
        if (barang.getKodeBarang() == null || barang.getKodeBarang().trim().isEmpty()) {
            throw new SQLException("Kode barang wajib diisi.");
        }
        if (barang.getIdKategori() <= 0) {
            throw new SQLException("Kategori barang wajib dipilih.");
        }
        if (barang.getNamaBarang() == null || barang.getNamaBarang().trim().isEmpty()) {
            throw new SQLException("Nama barang wajib diisi.");
        }
        if (barang.getSatuan() == null || barang.getSatuan().trim().isEmpty()) {
            throw new SQLException("Satuan barang wajib diisi.");
        }
        if (checkStock) {
            if (barang.getStokTotal() < 0 || barang.getStokTersedia() < 0 || barang.getStokPerbaikan() < 0) {
                throw new SQLException("Stok tidak boleh bernilai negatif.");
            }
            if (barang.getStokTersedia() + barang.getStokPerbaikan() > barang.getStokTotal()) {
                throw new SQLException("Stok tersedia + stok perbaikan tidak boleh melebihi stok total.");
            }
        }
    }

    private Barang mapRow(ResultSet rs) throws SQLException {
        Barang b = new Barang();
        b.setIdBarang(rs.getInt("id_barang"));
        b.setKodeBarang(rs.getString("kode_barang"));
        b.setIdKategori(rs.getInt("id_kategori"));
        b.setNamaKategori(rs.getString("nama_kategori"));
        b.setNamaBarang(rs.getString("nama_barang"));
        b.setDeskripsi(rs.getString("deskripsi"));
        b.setSatuan(rs.getString("satuan"));
        b.setStokTotal(rs.getInt("stok_total"));
        b.setStokTersedia(rs.getInt("stok_tersedia"));
        b.setStokPerbaikan(rs.getInt("stok_perbaikan"));
        b.setStatus(rs.getString("status"));
        return b;
    }

    private String trimOrNull(String val) {
        if (val == null) {
            return null;
        }
        String trimmed = val.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
