package trailend.Entity;

/**
 * Model data barang inventaris outdoor beserta informasi stok.
 */
public class Barang {
    private int idBarang;
    private String kodeBarang;
    private int idKategori;
    private String namaKategori;
    private String namaBarang;
    private String deskripsi;
    private String satuan;
    private int stokTotal;
    private int stokTersedia;
    private int stokPerbaikan;
    private String status;

    public Barang() {
        this.satuan = "unit";
        this.status = "AKTIF";
    }

    public int getIdBarang() {
        return idBarang;
    }

    public void setIdBarang(int idBarang) {
        this.idBarang = idBarang;
    }

    public String getKodeBarang() {
        return kodeBarang;
    }

    public void setKodeBarang(String kodeBarang) {
        this.kodeBarang = kodeBarang;
    }

    public int getIdKategori() {
        return idKategori;
    }

    public void setIdKategori(int idKategori) {
        this.idKategori = idKategori;
    }

    public String getNamaKategori() {
        return namaKategori;
    }

    public void setNamaKategori(String namaKategori) {
        this.namaKategori = namaKategori;
    }

    public String getNamaBarang() {
        return namaBarang;
    }

    public void setNamaBarang(String namaBarang) {
        this.namaBarang = namaBarang;
    }

    public String getDeskripsi() {
        return deskripsi;
    }

    public void setDeskripsi(String deskripsi) {
        this.deskripsi = deskripsi;
    }

    public String getSatuan() {
        return satuan;
    }

    public void setSatuan(String satuan) {
        this.satuan = satuan;
    }

    public int getStokTotal() {
        return stokTotal;
    }

    public void setStokTotal(int stokTotal) {
        this.stokTotal = stokTotal;
    }

    public int getStokTersedia() {
        return stokTersedia;
    }

    public void setStokTersedia(int stokTersedia) {
        this.stokTersedia = stokTersedia;
    }

    public int getStokPerbaikan() {
        return stokPerbaikan;
    }

    public void setStokPerbaikan(int stokPerbaikan) {
        this.stokPerbaikan = stokPerbaikan;
    }

    public int getStokDipinjam() {
        return Math.max(0, stokTotal - stokTersedia - stokPerbaikan);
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
        if (kodeBarang != null && !kodeBarang.isEmpty()) {
            return kodeBarang + " - " + namaBarang + " (Tersedia: " + stokTersedia + " " + satuan + ")";
        }
        return namaBarang != null ? namaBarang : "";
    }
}
