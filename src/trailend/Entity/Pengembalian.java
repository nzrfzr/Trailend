package trailend.Entity;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Model data pengembalian dan perhitungan denda keterlambatan.
 */
public class Pengembalian {
    private long idPengembalian;
    private long idPeminjaman;
    private String kodePeminjaman;
    private String namaPeminjam;
    private int idAdmin;
    private String namaAdmin;
    private LocalDate tanggalKembali;
    private int hariTerlambat;
    private BigDecimal dendaPerHari;
    private BigDecimal totalDenda;
    private String catatan;

    public Pengembalian() {
        this.dendaPerHari = BigDecimal.ZERO;
        this.totalDenda = BigDecimal.ZERO;
    }

    public long getIdPengembalian() {
        return idPengembalian;
    }

    public void setIdPengembalian(long idPengembalian) {
        this.idPengembalian = idPengembalian;
    }

    public long getIdPeminjaman() {
        return idPeminjaman;
    }

    public void setIdPeminjaman(long idPeminjaman) {
        this.idPeminjaman = idPeminjaman;
    }

    public String getKodePeminjaman() {
        return kodePeminjaman;
    }

    public void setKodePeminjaman(String kodePeminjaman) {
        this.kodePeminjaman = kodePeminjaman;
    }

    public String getNamaPeminjam() {
        return namaPeminjam;
    }

    public void setNamaPeminjam(String namaPeminjam) {
        this.namaPeminjam = namaPeminjam;
    }

    public int getIdAdmin() {
        return idAdmin;
    }

    public void setIdAdmin(int idAdmin) {
        this.idAdmin = idAdmin;
    }

    public String getNamaAdmin() {
        return namaAdmin;
    }

    public void setNamaAdmin(String namaAdmin) {
        this.namaAdmin = namaAdmin;
    }

    public LocalDate getTanggalKembali() {
        return tanggalKembali;
    }

    public void setTanggalKembali(LocalDate tanggalKembali) {
        this.tanggalKembali = tanggalKembali;
    }

    public int getHariTerlambat() {
        return hariTerlambat;
    }

    public void setHariTerlambat(int hariTerlambat) {
        this.hariTerlambat = hariTerlambat;
    }

    public BigDecimal getDendaPerHari() {
        return dendaPerHari;
    }

    public void setDendaPerHari(BigDecimal dendaPerHari) {
        this.dendaPerHari = dendaPerHari;
    }

    public BigDecimal getTotalDenda() {
        return totalDenda;
    }

    public void setTotalDenda(BigDecimal totalDenda) {
        this.totalDenda = totalDenda;
    }

    public String getCatatan() {
        return catatan;
    }

    public void setCatatan(String catatan) {
        this.catatan = catatan;
    }
}
