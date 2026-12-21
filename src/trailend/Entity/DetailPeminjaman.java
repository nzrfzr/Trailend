package trailend.Entity;

/**
 * Model detail barang pada satu transaksi peminjaman.
 */
public class DetailPeminjaman {
    private long idDetail;
    private long idPeminjaman;
    private int idBarang;
    private String kodeBarang;
    private String namaBarang;
    private String satuan;
    private int jumlahPinjam;
    private int jumlahBaik;
    private int jumlahRusak;
    private int jumlahHilang;

    public DetailPeminjaman() {
    }

    public long getIdDetail() {
        return idDetail;
    }

    public void setIdDetail(long idDetail) {
        this.idDetail = idDetail;
    }

    public long getIdPeminjaman() {
        return idPeminjaman;
    }

    public void setIdPeminjaman(long idPeminjaman) {
        this.idPeminjaman = idPeminjaman;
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

    public String getNamaBarang() {
        return namaBarang;
    }

    public void setNamaBarang(String namaBarang) {
        this.namaBarang = namaBarang;
    }

    public String getSatuan() {
        return satuan;
    }

    public void setSatuan(String satuan) {
        this.satuan = satuan;
    }

    public int getJumlahPinjam() {
        return jumlahPinjam;
    }

    public void setJumlahPinjam(int jumlahPinjam) {
        this.jumlahPinjam = jumlahPinjam;
    }

    public int getJumlahBaik() {
        return jumlahBaik;
    }

    public void setJumlahBaik(int jumlahBaik) {
        this.jumlahBaik = jumlahBaik;
    }

    public int getJumlahRusak() {
        return jumlahRusak;
    }

    public void setJumlahRusak(int jumlahRusak) {
        this.jumlahRusak = jumlahRusak;
    }

    public int getJumlahHilang() {
        return jumlahHilang;
    }

    public void setJumlahHilang(int jumlahHilang) {
        this.jumlahHilang = jumlahHilang;
    }
}
