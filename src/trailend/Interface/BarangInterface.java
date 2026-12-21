package trailend.Interface;

import java.sql.SQLException;
import java.util.List;
import trailend.Entity.Barang;

/**
 * Kontrak operasi CRUD barang dan pengelolaan stok inventaris.
 */
public interface BarangInterface {
    boolean insert(Barang barang) throws SQLException;
    boolean update(Barang barang) throws SQLException;
    boolean setStatus(int idBarang, String status) throws SQLException;
    boolean selesaiPerbaikan(int idBarang, int jumlah) throws SQLException;
    boolean sesuaikanStok(int idBarang, int stokTotalBaru, int stokTersediaBaru, int stokPerbaikanBaru) throws SQLException;
    Barang getById(int idBarang) throws SQLException;
    List<Barang> getAll(String keyword, Integer idKategori, String status) throws SQLException;
    List<Barang> getAllAktif() throws SQLException;
    boolean isKodeExists(String kodeBarang, int excludeId) throws SQLException;
}
