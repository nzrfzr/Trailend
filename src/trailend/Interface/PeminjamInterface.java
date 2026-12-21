package trailend.Interface;

import java.sql.SQLException;
import java.util.List;
import trailend.Entity.Peminjam;

/**
 * Kontrak operasi CRUD data peminjam.
 */
public interface PeminjamInterface {
    boolean insert(Peminjam peminjam) throws SQLException;
    boolean update(Peminjam peminjam) throws SQLException;
    boolean setStatus(int idPeminjam, String status) throws SQLException;
    Peminjam getById(int idPeminjam) throws SQLException;
    List<Peminjam> getAll(String keyword, String status) throws SQLException;
    List<Peminjam> getAllAktif() throws SQLException;
    boolean isNikExists(String nik, int excludeId) throws SQLException;
    boolean isKodeExists(String kodePeminjam, int excludeId) throws SQLException;
}
