package trailend.Imple;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import trailend.Entity.DetailPeminjaman;
import trailend.Entity.Peminjaman;
import trailend.Entity.Pengembalian;
import trailend.Interface.PeminjamanInterface;
import trailend.Koneksi.DatabaseConnection;

/**
 * Implementasi JDBC untuk transaksi peminjaman multi-item, pembatalan,
 * pengembalian penuh, dan laporan transaksi dengan atomisitas database.
 */
public class PeminjamanImple implements PeminjamanInterface {

    private static final DateTimeFormatter CODE_DATE_FMT = DateTimeFormatter.ofPattern("yyyyMMdd");

    @Override
    public String generateKodePeminjaman() throws SQLException {
        String prefix = "TRX-" + LocalDate.now().format(CODE_DATE_FMT) + "-";
        String sql = "SELECT kode_peminjaman FROM peminjaman WHERE kode_peminjaman LIKE ? "
                + "ORDER BY id_peminjaman DESC LIMIT 1";
        int nextSeq = 1;
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, prefix + "%");
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String last = rs.getString(1);
                    String[] parts = last.split("-");
                    if (parts.length == 3) {
                        try {
                            nextSeq = Integer.parseInt(parts[2]) + 1;
                        } catch (NumberFormatException ignored) {
                            nextSeq = 1;
                        }
                    }
                }
            }
        }
        return prefix + String.format("%04d", nextSeq);
    }

    @Override
    public String buatPeminjaman(Peminjaman peminjaman) throws SQLException {
        if (peminjaman == null) {
            throw new SQLException("Data peminjaman tidak boleh kosong.");
        }
        if (peminjaman.getIdPeminjam() <= 0) {
            throw new SQLException("Peminjam wajib dipilih.");
        }
        if (peminjaman.getIdAdmin() <= 0) {
            throw new SQLException("Petugas tidak valid.");
        }
        if (peminjaman.getTanggalPinjam() == null || peminjaman.getTanggalJatuhTempo() == null) {
            throw new SQLException("Tanggal pinjam dan jatuh tempo wajib diisi.");
        }
        if (peminjaman.getTanggalJatuhTempo().isBefore(peminjaman.getTanggalPinjam())) {
            throw new SQLException("Tanggal jatuh tempo tidak boleh sebelum tanggal pinjam.");
        }
        List<DetailPeminjaman> details = peminjaman.getDetails();
        if (details == null || details.isEmpty()) {
            throw new SQLException("Transaksi harus memiliki minimal satu barang.");
        }

        Set<Integer> seenBarang = new HashSet<>();
        for (DetailPeminjaman d : details) {
            if (d.getIdBarang() <= 0 || d.getJumlahPinjam() <= 0) {
                throw new SQLException("Jumlah pinjam setiap barang harus lebih dari 0.");
            }
            if (!seenBarang.add(d.getIdBarang())) {
                throw new SQLException("Barang yang sama tidak boleh dimasukkan dua kali; gabungkan jumlahnya.");
            }
        }

        String kode = (peminjaman.getKodePeminjaman() == null || peminjaman.getKodePeminjaman().trim().isEmpty())
                ? generateKodePeminjaman()
                : peminjaman.getKodePeminjaman().trim();

        String checkPeminjamSql = "SELECT status FROM peminjam WHERE id_peminjam = ?";
        String lockBarangSql = "SELECT nama_barang, stok_tersedia, status FROM barang WHERE id_barang = ? FOR UPDATE";
        String insertHeaderSql = "INSERT INTO peminjaman (kode_peminjaman, id_peminjam, id_admin, tanggal_pinjam, "
                + "tanggal_jatuh_tempo, status, catatan) VALUES (?, ?, ?, ?, ?, 'DIPINJAM', ?)";
        String insertDetailSql = "INSERT INTO detail_peminjaman (id_peminjaman, id_barang, jumlah_pinjam) VALUES (?, ?, ?)";
        String updateStokSql = "UPDATE barang SET stok_tersedia = stok_tersedia - ? WHERE id_barang = ?";

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement psPm = conn.prepareStatement(checkPeminjamSql)) {
                    psPm.setInt(1, peminjaman.getIdPeminjam());
                    try (ResultSet rs = psPm.executeQuery()) {
                        if (!rs.next() || !"AKTIF".equalsIgnoreCase(rs.getString("status"))) {
                            throw new SQLException("Peminjam tidak ditemukan atau berstatus NONAKTIF.");
                        }
                    }
                }

                for (DetailPeminjaman d : details) {
                    try (PreparedStatement lockPs = conn.prepareStatement(lockBarangSql)) {
                        lockPs.setInt(1, d.getIdBarang());
                        try (ResultSet rs = lockPs.executeQuery()) {
                            if (!rs.next()) {
                                throw new SQLException("Barang tidak ditemukan.");
                            }
                            String namaBarang = rs.getString("nama_barang");
                            String statusBarang = rs.getString("status");
                            int stokTersedia = rs.getInt("stok_tersedia");
                            if (!"AKTIF".equalsIgnoreCase(statusBarang)) {
                                throw new SQLException("Barang '" + namaBarang + "' berstatus NONAKTIF.");
                            }
                            if (d.getJumlahPinjam() > stokTersedia) {
                                throw new SQLException("Stok tersedia '" + namaBarang
                                        + "' tidak mencukupi. Stok saat ini: " + stokTersedia + ".");
                            }
                        }
                    }
                }

                long idPeminjaman;
                try (PreparedStatement hdrPs = conn.prepareStatement(insertHeaderSql, Statement.RETURN_GENERATED_KEYS)) {
                    hdrPs.setString(1, kode);
                    hdrPs.setInt(2, peminjaman.getIdPeminjam());
                    hdrPs.setInt(3, peminjaman.getIdAdmin());
                    hdrPs.setDate(4, Date.valueOf(peminjaman.getTanggalPinjam()));
                    hdrPs.setDate(5, Date.valueOf(peminjaman.getTanggalJatuhTempo()));
                    hdrPs.setString(6, peminjaman.getCatatan() != null ? peminjaman.getCatatan().trim() : null);
                    hdrPs.executeUpdate();
                    try (ResultSet keys = hdrPs.getGeneratedKeys()) {
                        if (!keys.next()) {
                            throw new SQLException("Gagal mendapatkan ID transaksi peminjaman.");
                        }
                        idPeminjaman = keys.getLong(1);
                    }
                }

                try (PreparedStatement detPs = conn.prepareStatement(insertDetailSql);
                     PreparedStatement updPs = conn.prepareStatement(updateStokSql)) {
                    for (DetailPeminjaman d : details) {
                        detPs.setLong(1, idPeminjaman);
                        detPs.setInt(2, d.getIdBarang());
                        detPs.setInt(3, d.getJumlahPinjam());
                        detPs.addBatch();

                        updPs.setInt(1, d.getJumlahPinjam());
                        updPs.setInt(2, d.getIdBarang());
                        updPs.addBatch();
                    }
                    detPs.executeBatch();
                    updPs.executeBatch();
                }

                conn.commit();
                peminjaman.setIdPeminjaman(idPeminjaman);
                peminjaman.setKodePeminjaman(kode);
                return kode;
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    @Override
    public boolean batalkanPeminjaman(long idPeminjaman) throws SQLException {
        String lockHdr = "SELECT status FROM peminjaman WHERE id_peminjaman = ? FOR UPDATE";
        String getDet = "SELECT id_barang, jumlah_pinjam FROM detail_peminjaman WHERE id_peminjaman = ?";
        String lockBarang = "SELECT id_barang FROM barang WHERE id_barang = ? FOR UPDATE";
        String restoreStok = "UPDATE barang SET stok_tersedia = stok_tersedia + ? WHERE id_barang = ?";
        String updHdr = "UPDATE peminjaman SET status = 'DIBATALKAN' WHERE id_peminjaman = ?";

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = conn.prepareStatement(lockHdr)) {
                    ps.setLong(1, idPeminjaman);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new SQLException("Transaksi peminjaman tidak ditemukan.");
                        }
                        if (!"DIPINJAM".equalsIgnoreCase(rs.getString("status"))) {
                            throw new SQLException("Hanya transaksi berstatus DIPINJAM yang dapat dibatalkan.");
                        }
                    }
                }

                List<int[]> items = new ArrayList<>();
                try (PreparedStatement ps = conn.prepareStatement(getDet)) {
                    ps.setLong(1, idPeminjaman);
                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) {
                            items.add(new int[]{rs.getInt("id_barang"), rs.getInt("jumlah_pinjam")});
                        }
                    }
                }

                for (int[] item : items) {
                    try (PreparedStatement lockB = conn.prepareStatement(lockBarang)) {
                        lockB.setInt(1, item[0]);
                        lockB.executeQuery();
                    }
                    try (PreparedStatement rest = conn.prepareStatement(restoreStok)) {
                        rest.setInt(1, item[1]);
                        rest.setInt(2, item[0]);
                        rest.executeUpdate();
                    }
                }

                try (PreparedStatement ps = conn.prepareStatement(updHdr)) {
                    ps.setLong(1, idPeminjaman);
                    int affected = ps.executeUpdate();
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
    public Pengembalian prosesPengembalian(
            long idPeminjaman,
            int idAdmin,
            LocalDate tanggalKembali,
            BigDecimal dendaPerHari,
            String catatan,
            List<DetailPeminjaman> kondisiDetails
    ) throws SQLException {
        if (tanggalKembali == null) {
            throw new SQLException("Tanggal kembali wajib diisi.");
        }
        if (dendaPerHari == null || dendaPerHari.compareTo(BigDecimal.ZERO) < 0) {
            throw new SQLException("Tarif denda per hari tidak boleh negatif.");
        }
        if (kondisiDetails == null || kondisiDetails.isEmpty()) {
            throw new SQLException("Detail kondisi barang pengembalian wajib diisi.");
        }

        String lockHdr = "SELECT kode_peminjaman, id_peminjam, tanggal_pinjam, tanggal_jatuh_tempo, status "
                + "FROM peminjaman WHERE id_peminjaman = ? FOR UPDATE";
        String checkExistingReturn = "SELECT COUNT(*) FROM pengembalian WHERE id_peminjaman = ?";
        String getDetailsSql = "SELECT id_detail, id_barang, jumlah_pinjam FROM detail_peminjaman WHERE id_peminjaman = ?";
        String lockBarangSql = "SELECT stok_total FROM barang WHERE id_barang = ? FOR UPDATE";
        String updateDetailSql = "UPDATE detail_peminjaman SET jumlah_baik = ?, jumlah_rusak = ?, jumlah_hilang = ? "
                + "WHERE id_detail = ?";
        String updateBarangSql = "UPDATE barang SET stok_tersedia = stok_tersedia + ?, "
                + "stok_perbaikan = stok_perbaikan + ?, stok_total = stok_total - ? WHERE id_barang = ?";
        String insertPengembalianSql = "INSERT INTO pengembalian (id_peminjaman, id_admin, tanggal_kembali, "
                + "hari_terlambat, denda_per_hari, total_denda, catatan) VALUES (?, ?, ?, ?, ?, ?, ?)";
        String updateHdrSql = "UPDATE peminjaman SET status = 'SELESAI' WHERE id_peminjaman = ?";

        Map<Long, DetailPeminjaman> inputByDetailId = new HashMap<>();
        for (DetailPeminjaman d : kondisiDetails) {
            inputByDetailId.put(d.getIdDetail(), d);
        }

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                String kodePeminjaman;
                LocalDate tglPinjam;
                LocalDate tglJatuhTempo;
                try (PreparedStatement ps = conn.prepareStatement(lockHdr)) {
                    ps.setLong(1, idPeminjaman);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new SQLException("Transaksi peminjaman tidak ditemukan.");
                        }
                        if (!"DIPINJAM".equalsIgnoreCase(rs.getString("status"))) {
                            throw new SQLException("Transaksi ini sudah selesai dikembalikan atau dibatalkan.");
                        }
                        kodePeminjaman = rs.getString("kode_peminjaman");
                        tglPinjam = rs.getDate("tanggal_pinjam").toLocalDate();
                        tglJatuhTempo = rs.getDate("tanggal_jatuh_tempo").toLocalDate();
                    }
                }

                if (tanggalKembali.isBefore(tglPinjam)) {
                    throw new SQLException("Tanggal pengembalian tidak boleh lebih awal dari tanggal peminjaman.");
                }

                try (PreparedStatement ps = conn.prepareStatement(checkExistingReturn)) {
                    ps.setLong(1, idPeminjaman);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next() && rs.getInt(1) > 0) {
                            throw new SQLException("Transaksi ini sudah memiliki catatan pengembalian.");
                        }
                    }
                }

                List<DetailPeminjaman> dbDetails = new ArrayList<>();
                try (PreparedStatement ps = conn.prepareStatement(getDetailsSql)) {
                    ps.setLong(1, idPeminjaman);
                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) {
                            DetailPeminjaman d = new DetailPeminjaman();
                            d.setIdDetail(rs.getLong("id_detail"));
                            d.setIdBarang(rs.getInt("id_barang"));
                            d.setJumlahPinjam(rs.getInt("jumlah_pinjam"));
                            dbDetails.add(d);
                        }
                    }
                }

                try (PreparedStatement lockB = conn.prepareStatement(lockBarangSql);
                     PreparedStatement updDet = conn.prepareStatement(updateDetailSql);
                     PreparedStatement updBrg = conn.prepareStatement(updateBarangSql)) {
                    for (DetailPeminjaman dbDet : dbDetails) {
                        DetailPeminjaman in = inputByDetailId.get(dbDet.getIdDetail());
                        if (in == null) {
                            throw new SQLException("Semua item pada transaksi harus diperiksa kondisinya.");
                        }
                        int baik = in.getJumlahBaik();
                        int rusak = in.getJumlahRusak();
                        int hilang = in.getJumlahHilang();
                        if (baik < 0 || rusak < 0 || hilang < 0) {
                            throw new SQLException("Jumlah kondisi barang tidak boleh negatif.");
                        }
                        if (baik + rusak + hilang != dbDet.getJumlahPinjam()) {
                            throw new SQLException("Jumlah baik + rusak + hilang harus sama dengan jumlah dipinjam ("
                                    + dbDet.getJumlahPinjam() + ").");
                        }

                        lockB.setInt(1, dbDet.getIdBarang());
                        try (ResultSet rsB = lockB.executeQuery()) {
                            if (!rsB.next()) {
                                throw new SQLException("Data barang terkait tidak ditemukan.");
                            }
                            int stokTotal = rsB.getInt("stok_total");
                            if (hilang > stokTotal) {
                                throw new SQLException("Jumlah barang hilang melebihi stok total.");
                            }
                        }

                        updDet.setInt(1, baik);
                        updDet.setInt(2, rusak);
                        updDet.setInt(3, hilang);
                        updDet.setLong(4, dbDet.getIdDetail());
                        updDet.executeUpdate();

                        updBrg.setInt(1, baik);
                        updBrg.setInt(2, rusak);
                        updBrg.setInt(3, hilang);
                        updBrg.setInt(4, dbDet.getIdBarang());
                        updBrg.executeUpdate();
                    }
                }

                int hariTerlambat = (int) Math.max(0, ChronoUnit.DAYS.between(tglJatuhTempo, tanggalKembali));
                BigDecimal totalDenda = dendaPerHari.multiply(BigDecimal.valueOf(hariTerlambat));

                long idPengembalian = 0;
                try (PreparedStatement insPeng = conn.prepareStatement(insertPengembalianSql, Statement.RETURN_GENERATED_KEYS)) {
                    insPeng.setLong(1, idPeminjaman);
                    insPeng.setInt(2, idAdmin);
                    insPeng.setDate(3, Date.valueOf(tanggalKembali));
                    insPeng.setInt(4, hariTerlambat);
                    insPeng.setBigDecimal(5, dendaPerHari);
                    insPeng.setBigDecimal(6, totalDenda);
                    insPeng.setString(7, catatan != null ? catatan.trim() : null);
                    insPeng.executeUpdate();
                    try (ResultSet keys = insPeng.getGeneratedKeys()) {
                        if (keys.next()) {
                            idPengembalian = keys.getLong(1);
                        }
                    }
                }

                try (PreparedStatement updHdr = conn.prepareStatement(updateHdrSql)) {
                    updHdr.setLong(1, idPeminjaman);
                    updHdr.executeUpdate();
                }

                conn.commit();

                Pengembalian result = new Pengembalian();
                result.setIdPengembalian(idPengembalian);
                result.setIdPeminjaman(idPeminjaman);
                result.setKodePeminjaman(kodePeminjaman);
                result.setIdAdmin(idAdmin);
                result.setTanggalKembali(tanggalKembali);
                result.setHariTerlambat(hariTerlambat);
                result.setDendaPerHari(dendaPerHari);
                result.setTotalDenda(totalDenda);
                result.setCatatan(catatan);
                return result;
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    @Override
    public Peminjaman getById(long idPeminjaman) throws SQLException {
        String sql = "SELECT p.*, pm.nama_lengkap AS nama_peminjam, a.nama_lengkap AS nama_admin "
                + "FROM peminjaman p "
                + "JOIN peminjam pm ON pm.id_peminjam = p.id_peminjam "
                + "JOIN admin a ON a.id_admin = p.id_admin "
                + "WHERE p.id_peminjaman = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, idPeminjaman);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Peminjaman p = mapPeminjaman(rs);
                    p.setDetails(getDetails(idPeminjaman));
                    return p;
                }
                return null;
            }
        }
    }

    @Override
    public List<DetailPeminjaman> getDetails(long idPeminjaman) throws SQLException {
        List<DetailPeminjaman> list = new ArrayList<>();
        String sql = "SELECT d.*, b.kode_barang, b.nama_barang, b.satuan "
                + "FROM detail_peminjaman d "
                + "JOIN barang b ON b.id_barang = d.id_barang "
                + "WHERE d.id_peminjaman = ? ORDER BY b.nama_barang ASC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, idPeminjaman);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    DetailPeminjaman d = new DetailPeminjaman();
                    d.setIdDetail(rs.getLong("id_detail"));
                    d.setIdPeminjaman(rs.getLong("id_peminjaman"));
                    d.setIdBarang(rs.getInt("id_barang"));
                    d.setKodeBarang(rs.getString("kode_barang"));
                    d.setNamaBarang(rs.getString("nama_barang"));
                    d.setSatuan(rs.getString("satuan"));
                    d.setJumlahPinjam(rs.getInt("jumlah_pinjam"));
                    d.setJumlahBaik(rs.getInt("jumlah_baik"));
                    d.setJumlahRusak(rs.getInt("jumlah_rusak"));
                    d.setJumlahHilang(rs.getInt("jumlah_hilang"));
                    list.add(d);
                }
            }
        }
        return list;
    }

    @Override
    public List<Peminjaman> getAll(String keyword, String status, LocalDate dari, LocalDate sampai) throws SQLException {
        List<Peminjaman> list = new ArrayList<>();
        StringBuilder sb = new StringBuilder(
                "SELECT p.*, pm.nama_lengkap AS nama_peminjam, a.nama_lengkap AS nama_admin "
                + "FROM peminjaman p "
                + "JOIN peminjam pm ON pm.id_peminjam = p.id_peminjam "
                + "JOIN admin a ON a.id_admin = p.id_admin WHERE 1=1 ");
        List<Object> params = new ArrayList<>();

        if (keyword != null && !keyword.trim().isEmpty()) {
            sb.append("AND (p.kode_peminjaman LIKE ? OR pm.nama_lengkap LIKE ?) ");
            String pattern = "%" + keyword.trim() + "%";
            params.add(pattern);
            params.add(pattern);
        }
        if (status != null && !status.trim().isEmpty() && !"SEMUA".equalsIgnoreCase(status)) {
            if ("TERLAMBAT".equalsIgnoreCase(status)) {
                sb.append("AND p.status = 'DIPINJAM' AND p.tanggal_jatuh_tempo < CURRENT_DATE ");
            } else {
                sb.append("AND p.status = ? ");
                params.add(status.trim().toUpperCase());
            }
        }
        if (dari != null) {
            sb.append("AND p.tanggal_pinjam >= ? ");
            params.add(Date.valueOf(dari));
        }
        if (sampai != null) {
            sb.append("AND p.tanggal_pinjam <= ? ");
            params.add(Date.valueOf(sampai));
        }
        sb.append("ORDER BY p.id_peminjaman DESC");

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sb.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapPeminjaman(rs));
                }
            }
        }
        return list;
    }

    @Override
    public List<Peminjaman> getAktif() throws SQLException {
        return getAll(null, "DIPINJAM", null, null);
    }

    @Override
    public List<Peminjaman> getTerlambat() throws SQLException {
        return getAll(null, "TERLAMBAT", null, null);
    }

    @Override
    public List<Pengembalian> getAllPengembalian(String keyword, LocalDate dari, LocalDate sampai) throws SQLException {
        List<Pengembalian> list = new ArrayList<>();
        StringBuilder sb = new StringBuilder(
                "SELECT pg.*, p.kode_peminjaman, pm.nama_lengkap AS nama_peminjam, a.nama_lengkap AS nama_admin "
                + "FROM pengembalian pg "
                + "JOIN peminjaman p ON p.id_peminjaman = pg.id_peminjaman "
                + "JOIN peminjam pm ON pm.id_peminjam = p.id_peminjam "
                + "JOIN admin a ON a.id_admin = pg.id_admin WHERE 1=1 ");
        List<Object> params = new ArrayList<>();

        if (keyword != null && !keyword.trim().isEmpty()) {
            sb.append("AND (p.kode_peminjaman LIKE ? OR pm.nama_lengkap LIKE ?) ");
            String pattern = "%" + keyword.trim() + "%";
            params.add(pattern);
            params.add(pattern);
        }
        if (dari != null) {
            sb.append("AND pg.tanggal_kembali >= ? ");
            params.add(Date.valueOf(dari));
        }
        if (sampai != null) {
            sb.append("AND pg.tanggal_kembali <= ? ");
            params.add(Date.valueOf(sampai));
        }
        sb.append("ORDER BY pg.id_pengembalian DESC");

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sb.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Pengembalian pg = new Pengembalian();
                    pg.setIdPengembalian(rs.getLong("id_pengembalian"));
                    pg.setIdPeminjaman(rs.getLong("id_peminjaman"));
                    pg.setKodePeminjaman(rs.getString("kode_peminjaman"));
                    pg.setNamaPeminjam(rs.getString("nama_peminjam"));
                    pg.setIdAdmin(rs.getInt("id_admin"));
                    pg.setNamaAdmin(rs.getString("nama_admin"));
                    pg.setTanggalKembali(rs.getDate("tanggal_kembali").toLocalDate());
                    pg.setHariTerlambat(rs.getInt("hari_terlambat"));
                    pg.setDendaPerHari(rs.getBigDecimal("denda_per_hari"));
                    pg.setTotalDenda(rs.getBigDecimal("total_denda"));
                    pg.setCatatan(rs.getString("catatan"));
                    list.add(pg);
                }
            }
        }
        return list;
    }

    private Peminjaman mapPeminjaman(ResultSet rs) throws SQLException {
        Peminjaman p = new Peminjaman();
        p.setIdPeminjaman(rs.getLong("id_peminjaman"));
        p.setKodePeminjaman(rs.getString("kode_peminjaman"));
        p.setIdPeminjam(rs.getInt("id_peminjam"));
        p.setNamaPeminjam(rs.getString("nama_peminjam"));
        p.setIdAdmin(rs.getInt("id_admin"));
        p.setNamaAdmin(rs.getString("nama_admin"));
        p.setTanggalPinjam(rs.getDate("tanggal_pinjam").toLocalDate());
        p.setTanggalJatuhTempo(rs.getDate("tanggal_jatuh_tempo").toLocalDate());
        p.setStatus(rs.getString("status"));
        p.setCatatan(rs.getString("catatan"));
        return p;
    }
}
