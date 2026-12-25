package trailend;

import java.sql.SQLException;
import javax.swing.SwingUtilities;
import trailend.Entity.Admin;
import trailend.Imple.AdminImple;
import trailend.Interface.AdminInterface;

/**
 * Entry point aplikasi desktop Trailend — Sistem Manajemen Peminjaman Barang Outdoor.
 */
public class trailend {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Admin activeAdmin;
            try {
                AdminInterface adminService = new AdminImple();
                activeAdmin = adminService.getOrCreateDefaultAdmin();
            } catch (SQLException ex) {
                UITheme.showError(null,
                        "Koneksi database gagal: " + ex.getMessage()
                        + "\nAplikasi tetap dibuka, periksa server MySQL dan config/db.properties.");
                activeAdmin = new Admin(1, "petugas", "", "Petugas Trailend", "AKTIF");
            }
            MainFrame mainFrame = new MainFrame(activeAdmin);
            mainFrame.setVisible(true);
        });
    }
}
