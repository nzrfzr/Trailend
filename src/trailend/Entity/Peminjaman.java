package trailend.Entity;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Model header transaksi peminjaman barang outdoor.
 */
public class Peminjaman {
    private long idPeminjaman;
    private String kodePeminjaman;
    private int idPeminjam;
    private String namaPeminjam;
    private int idAdmin;
    private String namaAdmin;
    private LocalDate tanggalPinjam;
    private LocalDate tanggalJatuhTempo;
    private String status;
    private String catatan;
    private List<DetailPeminjaman> details = new ArrayList<>();

    public Peminjaman() {
        this.status = "DIPINJAM";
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

    public int getIdPeminjam() {
        return idPeminjam;
    }

    public void setIdPeminjam(int idPeminjam) {
        this.idPeminjam = idPeminjam;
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

    public LocalDate getTanggalPinjam() {
        return tanggalPinjam;
    }

    public void setTanggalPinjam(LocalDate tanggalPinjam) {
        this.tanggalPinjam = tanggalPinjam;
    }

    public LocalDate getTanggalJatuhTempo() {
        return tanggalJatuhTempo;
    }

    public void setTanggalJatuhTempo(LocalDate tanggalJatuhTempo) {
        this.tanggalJatuhTempo = tanggalJatuhTempo;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getCatatan() {
        return catatan;
    }

    public void setCatatan(String catatan) {
        this.catatan = catatan;
    }

    public List<DetailPeminjaman> getDetails() {
        return details;
    }

    public void setDetails(List<DetailPeminjaman> details) {
        this.details = details != null ? details : new ArrayList<>();
    }

    /**
     * Menghitung apakah transaksi sedang terlambat berdasarkan tanggal hari ini.
     */
    public boolean isTerlambat() {
        return "DIPINJAM".equalsIgnoreCase(status)
                && tanggalJatuhTempo != null
                && LocalDate.now().isAfter(tanggalJatuhTempo);
    }

    public String getStatusTampilan() {
        return isTerlambat() ? "TERLAMBAT" : status;
    }
}
