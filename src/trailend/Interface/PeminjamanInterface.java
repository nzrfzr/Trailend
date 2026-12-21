package trailend.Interface;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import trailend.Entity.DetailPeminjaman;
import trailend.Entity.Peminjaman;
import trailend.Entity.Pengembalian;

/**
 * Kontrak operasi transaksi peminjaman, pengembalian, dan laporan transaksi.
 */
public interface PeminjamanInterface {
    String generateKodePeminjaman() throws SQLException;
    String buatPeminjaman(Peminjaman peminjaman) throws SQLException;
    boolean batalkanPeminjaman(long idPeminjaman) throws SQLException;
    Pengembalian prosesPengembalian(
            long idPeminjaman,
            int idAdmin,
            LocalDate tanggalKembali,
            BigDecimal dendaPerHari,
            String catatan,
            List<DetailPeminjaman> kondisiDetails
    ) throws SQLException;
    Peminjaman getById(long idPeminjaman) throws SQLException;
    List<DetailPeminjaman> getDetails(long idPeminjaman) throws SQLException;
    List<Peminjaman> getAll(String keyword, String status, LocalDate dari, LocalDate sampai) throws SQLException;
    List<Peminjaman> getAktif() throws SQLException;
    List<Peminjaman> getTerlambat() throws SQLException;
    List<Pengembalian> getAllPengembalian(String keyword, LocalDate dari, LocalDate sampai) throws SQLException;
}
