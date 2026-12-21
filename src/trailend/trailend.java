package trailend;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Entry point aplikasi desktop Trailend — Sistem Manajemen Peminjaman Barang Outdoor.
 */
public class trailend {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
                // Gunakan LookAndFeel default bila system LAF tidak tersedia
            }
            LoginFrame loginFrame = new LoginFrame();
            loginFrame.setVisible(true);
        });
    }
}
