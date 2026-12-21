package trailend.Imple;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import trailend.Entity.Kategori;
import trailend.Interface.KategoriInterface;
import trailend.Koneksi.DatabaseConnection;

/**
 * Implementasi JDBC untuk CRUD kategori barang.
 */
public class KategoriImple implements KategoriInterface {

    @Override
    public boolean insert(Kategori kategori) throws SQLException {
        if (kategori == null || kategori.getNamaKategori() == null || kategori.getNamaKategori().trim().isEmpty()) {
            throw new SQLException("Nama kategori wajib diisi.");
        }
        String nama = kategori.getNamaKategori().trim();
        if (isNamaExists(nama, 0)) {
            throw new SQLException("Nama kategori '" + nama + "' sudah terdaftar.");
        }
        String sql = "INSERT INTO kategori (nama_kategori, deskripsi) VALUES (?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nama);
            ps.setString(2, kategori.getDeskripsi() != null ? kategori.getDeskripsi().trim() : null);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean update(Kategori kategori) throws SQLException {
        if (kategori == null || kategori.getIdKategori() <= 0) {
            throw new SQLException("Data kategori tidak valid.");
        }
        if (kategori.getNamaKategori() == null || kategori.getNamaKategori().trim().isEmpty()) {
            throw new SQLException("Nama kategori wajib diisi.");
        }
        String nama = kategori.getNamaKategori().trim();
        if (isNamaExists(nama, kategori.getIdKategori())) {
            throw new SQLException("Nama kategori '" + nama + "' sudah terdaftar.");
        }
        String sql = "UPDATE kategori SET nama_kategori = ?, deskripsi = ? WHERE id_kategori = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nama);
            ps.setString(2, kategori.getDeskripsi() != null ? kategori.getDeskripsi().trim() : null);
            ps.setInt(3, kategori.getIdKategori());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean delete(int idKategori) throws SQLException {
        if (isUsedByBarang(idKategori)) {
            throw new SQLException("Kategori tidak dapat dihapus karena masih digunakan oleh data barang.");
        }
        String sql = "DELETE FROM kategori WHERE id_kategori = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idKategori);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public Kategori getById(int idKategori) throws SQLException {
        String sql = "SELECT id_kategori, nama_kategori, deskripsi FROM kategori WHERE id_kategori = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idKategori);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
                return null;
            }
        }
    }

    @Override
    public List<Kategori> getAll() throws SQLException {
        return search("");
    }

    @Override
    public List<Kategori> search(String keyword) throws SQLException {
        List<Kategori> list = new ArrayList<>();
        String kw = keyword == null ? "" : keyword.trim();
        String sql = "SELECT id_kategori, nama_kategori, deskripsi FROM kategori "
                + "WHERE nama_kategori LIKE ? OR COALESCE(deskripsi, '') LIKE ? "
                + "ORDER BY nama_kategori ASC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            String pattern = "%" + kw + "%";
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    @Override
    public boolean isNamaExists(String namaKategori, int excludeId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM kategori WHERE LOWER(nama_kategori) = LOWER(?) AND id_kategori <> ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, namaKategori.trim());
            ps.setInt(2, excludeId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    @Override
    public boolean isUsedByBarang(int idKategori) throws SQLException {
        String sql = "SELECT COUNT(*) FROM barang WHERE id_kategori = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idKategori);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    private Kategori mapRow(ResultSet rs) throws SQLException {
        return new Kategori(
                rs.getInt("id_kategori"),
                rs.getString("nama_kategori"),
                rs.getString("deskripsi")
        );
    }
}
