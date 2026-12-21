package trailend.Interface;

import java.sql.SQLException;
import java.util.List;
import trailend.Entity.Kategori;

/**
 * Kontrak operasi CRUD data kategori barang.
 */
public interface KategoriInterface {
    boolean insert(Kategori kategori) throws SQLException;
    boolean update(Kategori kategori) throws SQLException;
    boolean delete(int idKategori) throws SQLException;
    Kategori getById(int idKategori) throws SQLException;
    List<Kategori> getAll() throws SQLException;
    List<Kategori> search(String keyword) throws SQLException;
    boolean isNamaExists(String namaKategori, int excludeId) throws SQLException;
    boolean isUsedByBarang(int idKategori) throws SQLException;
}
