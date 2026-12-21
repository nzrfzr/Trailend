package trailend;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import trailend.Entity.Admin;
import trailend.Imple.AdminImple;
import trailend.Interface.AdminInterface;

/**
 * Form login petugas dan setup akun admin awal jika belum ada akun di database.
 */
public class LoginFrame extends JFrame {

    private final AdminInterface adminService = new AdminImple();

    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JTextField txtNamaLengkap;
    private JLabel lblNamaLengkap;
    private JLabel lblStatus;
    private JLabel lblSubtitle;
    private JButton btnSubmit;
    private boolean setupMode = false;

    public LoginFrame() {
        setTitle("Trailend — Login Petugas");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(460, 440);
        setMinimumSize(new Dimension(420, 400));
        setLocationRelativeTo(null);
        initUI();
        checkInitialAdmin();
    }

    private void initUI() {
        JPanel root = new JPanel(new GridBagLayout());
        root.setBackground(UITheme.BG_APP);
        root.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        JPanel card = UITheme.cardPanel();
        card.setLayout(new GridBagLayout());
        card.setPreferredSize(new Dimension(380, 350));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(0, 0, 4, 0);

        JLabel lblBrand = UITheme.pageTitle("Trailend");
        gbc.gridy = 0;
        card.add(lblBrand, gbc);

        lblSubtitle = UITheme.pageSubtitle("Sistem Manajemen Peminjaman Barang Outdoor");
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 18, 0);
        card.add(lblSubtitle, gbc);

        lblNamaLengkap = UITheme.fieldLabel("Nama Lengkap *");
        gbc.gridy = 2;
        gbc.insets = new Insets(0, 0, 4, 0);
        card.add(lblNamaLengkap, gbc);

        txtNamaLengkap = UITheme.textField(20);
        gbc.gridy = 3;
        gbc.insets = new Insets(0, 0, 12, 0);
        card.add(txtNamaLengkap, gbc);

        gbc.gridy = 4;
        gbc.insets = new Insets(0, 0, 4, 0);
        card.add(UITheme.fieldLabel("Username *"), gbc);

        txtUsername = UITheme.textField(20);
        gbc.gridy = 5;
        gbc.insets = new Insets(0, 0, 12, 0);
        card.add(txtUsername, gbc);

        gbc.gridy = 6;
        gbc.insets = new Insets(0, 0, 4, 0);
        card.add(UITheme.fieldLabel("Password *"), gbc);

        txtPassword = UITheme.passwordField(20);
        gbc.gridy = 7;
        gbc.insets = new Insets(0, 0, 12, 0);
        card.add(txtPassword, gbc);

        lblStatus = new JLabel(" ");
        lblStatus.setFont(UITheme.FONT_SMALL);
        lblStatus.setForeground(UITheme.DANGER);
        gbc.gridy = 8;
        gbc.insets = new Insets(0, 0, 12, 0);
        card.add(lblStatus, gbc);

        JPanel actions = new JPanel(new BorderLayout(8, 0));
        actions.setBackground(UITheme.SURFACE);

        JButton btnKeluar = UITheme.secondaryButton("Keluar");
        btnKeluar.addActionListener(e -> System.exit(0));

        btnSubmit = UITheme.primaryButton("Masuk");
        btnSubmit.addActionListener(e -> handleSubmit());

        actions.add(btnKeluar, BorderLayout.WEST);
        actions.add(btnSubmit, BorderLayout.CENTER);

        gbc.gridy = 9;
        gbc.insets = new Insets(4, 0, 0, 0);
        card.add(actions, gbc);

        getRootPane().setDefaultButton(btnSubmit);
        root.add(card);
        setContentPane(root);
        setSetupMode(false);
    }

    private void setSetupMode(boolean enabled) {
        this.setupMode = enabled;
        lblNamaLengkap.setVisible(enabled);
        txtNamaLengkap.setVisible(enabled);
        if (enabled) {
            lblSubtitle.setText("Buat akun petugas pertama untuk mulai menggunakan Trailend");
            btnSubmit.setText("Buat Akun & Masuk");
        } else {
            lblSubtitle.setText("Sistem Manajemen Peminjaman Barang Outdoor");
            btnSubmit.setText("Masuk");
        }
    }

    private void checkInitialAdmin() {
        try {
            if (!adminService.hasAnyAdmin()) {
                setSetupMode(true);
            }
        } catch (SQLException ex) {
            lblStatus.setText("Koneksi database gagal. Periksa server MySQL dan config/db.properties.");
        }
    }

    private void handleSubmit() {
        lblStatus.setText(" ");
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            lblStatus.setText("Username dan password wajib diisi.");
            return;
        }

        try {
            if (setupMode) {
                String nama = txtNamaLengkap.getText().trim();
                if (nama.isEmpty()) {
                    lblStatus.setText("Nama lengkap wajib diisi.");
                    return;
                }
                adminService.createInitialAdmin(username, password, nama);
            }

            Admin admin = adminService.authenticate(username, password);
            if (admin == null) {
                lblStatus.setText("Username/password salah atau akun nonaktif.");
                return;
            }

            MainFrame mainFrame = new MainFrame(admin);
            mainFrame.setVisible(true);
            dispose();
        } catch (SQLException ex) {
            lblStatus.setText(ex.getMessage());
        }
    }
}
