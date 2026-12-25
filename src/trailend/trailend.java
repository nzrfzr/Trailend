package trailend;

import javax.swing.SwingUtilities;

/**
 * Entry point aplikasi desktop Trailend — Sistem Manajemen Peminjaman Barang Outdoor.
 */
public class trailend {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            LoginFrame loginFrame = new LoginFrame();
            loginFrame.setVisible(true);
        });
    }
}
