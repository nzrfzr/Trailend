package trailend.Entity;

/**
 * Model data peminjam perlengkapan outdoor.
 */
public class Peminjam {
    private int idPeminjam;
    private String kodePeminjam;
    private String namaLengkap;
    private String nik;
    private String noTelepon;
    private String alamat;
    private String status;

    public Peminjam() {
        this.status = "AKTIF";
    }

    public int getIdPeminjam() {
        return idPeminjam;
    }

    public void setIdPeminjam(int idPeminjam) {
        this.idPeminjam = idPeminjam;
    }

    public String getKodePeminjam() {
        return kodePeminjam;
    }

    public void setKodePeminjam(String kodePeminjam) {
        this.kodePeminjam = kodePeminjam;
    }

    public String getNamaLengkap() {
        return namaLengkap;
    }

    public void setNamaLengkap(String namaLengkap) {
        this.namaLengkap = namaLengkap;
    }

    public String getNik() {
        return nik;
    }

    public void setNik(String nik) {
        this.nik = nik;
    }

    public String getNoTelepon() {
        return noTelepon;
    }

    public void setNoTelepon(String noTelepon) {
        this.noTelepon = noTelepon;
    }

    public String getAlamat() {
        return alamat;
    }

    public void setAlamat(String alamat) {
        this.alamat = alamat;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public boolean isAktif() {
        return "AKTIF".equalsIgnoreCase(status);
    }

    @Override
    public String toString() {
        if (kodePeminjam != null && !kodePeminjam.isEmpty()) {
            return kodePeminjam + " - " + namaLengkap;
        }
        return namaLengkap != null ? namaLengkap : "";
    }
}
