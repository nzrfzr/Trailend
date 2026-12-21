package trailend.Entity;

/**
 * Model data petugas/admin yang mengoperasikan aplikasi Trailend.
 */
public class Admin {
    private int idAdmin;
    private String username;
    private String passwordHash;
    private String namaLengkap;
    private String status;

    public Admin() {
        this.status = "AKTIF";
    }

    public Admin(int idAdmin, String username, String passwordHash, String namaLengkap, String status) {
        this.idAdmin = idAdmin;
        this.username = username;
        this.passwordHash = passwordHash;
        this.namaLengkap = namaLengkap;
        this.status = status;
    }

    public int getIdAdmin() {
        return idAdmin;
    }

    public void setIdAdmin(int idAdmin) {
        this.idAdmin = idAdmin;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getNamaLengkap() {
        return namaLengkap;
    }

    public void setNamaLengkap(String namaLengkap) {
        this.namaLengkap = namaLengkap;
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
        return namaLengkap != null ? namaLengkap : username;
    }
}
