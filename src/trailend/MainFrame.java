package trailend;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import trailend.Entity.Admin;

/**
 * Jendela utama Trailend dengan navigasi sidebar solid dan area konten CardLayout.
 */
public class MainFrame extends JFrame {

    private static final String CARD_DASHBOARD = "DASHBOARD";
    private static final String CARD_BARANG = "BARANG";
    private static final String CARD_KATEGORI = "KATEGORI";
    private static final String CARD_PEMINJAM = "PEMINJAM";
    private static final String CARD_PEMINJAMAN = "PEMINJAMAN";
    private static final String CARD_PENGEMBALIAN = "PENGEMBALIAN";
    private static final String CARD_LAPORAN = "LAPORAN";

    private final Admin currentAdmin;
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(cardLayout);
    private final Map<String, JButton> navButtons = new LinkedHashMap<>();
    private JLabel lblTopTitle;

    private DashboardPanel dashboardPanel;
    private BarangPanel barangPanel;
    private KategoriPanel kategoriPanel;
    private PeminjamPanel peminjamPanel;
    private PeminjamanPanel peminjamanPanel;
    private PengembalianPanel pengembalianPanel;
    private LaporanPanel laporanPanel;

    public MainFrame(Admin admin) {
        this.currentAdmin = admin;
        setTitle("Trailend — Sistem Manajemen Peminjaman Barang Outdoor");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 740);
        setMinimumSize(new Dimension(1000, 640));
        setLocationRelativeTo(null);
        initUI();
        navigateTo(CARD_DASHBOARD, "Dashboard");
    }

    private void initUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.BG_APP);

        // Sidebar
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setPreferredSize(new Dimension(230, 0));
        sidebar.setBackground(UITheme.SURFACE);
        sidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, UITheme.BORDER));

        JPanel brandBox = new JPanel(new GridLayout(2, 1, 0, 2));
        brandBox.setBackground(UITheme.SURFACE);
        brandBox.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, UITheme.BORDER),
                BorderFactory.createEmptyBorder(18, 20, 16, 20)
        ));
        JLabel lblBrand = new JLabel("Trailend");
        lblBrand.setFont(UITheme.FONT_TITLE);
        lblBrand.setForeground(UITheme.ACCENT);
        JLabel lblTag = new JLabel("Outdoor Gear Rental");
        lblTag.setFont(UITheme.FONT_SMALL);
        lblTag.setForeground(UITheme.TEXT_SECONDARY);
        brandBox.add(lblBrand);
        brandBox.add(lblTag);
        sidebar.add(brandBox, BorderLayout.NORTH);

        JPanel navList = new JPanel(new GridLayout(0, 1, 0, 4));
        navList.setBackground(UITheme.SURFACE);
        navList.setBorder(BorderFactory.createEmptyBorder(14, 12, 14, 12));

        addNavButton(navList, CARD_DASHBOARD, "Dashboard");
        addNavButton(navList, CARD_BARANG, "Data Barang");
        addNavButton(navList, CARD_KATEGORI, "Kategori Barang");
        addNavButton(navList, CARD_PEMINJAM, "Data Peminjam");
        addNavButton(navList, CARD_PEMINJAMAN, "Peminjaman");
        addNavButton(navList, CARD_PENGEMBALIAN, "Pengembalian");
        addNavButton(navList, CARD_LAPORAN, "Laporan");

        JPanel navWrapper = new JPanel(new BorderLayout());
        navWrapper.setBackground(UITheme.SURFACE);
        navWrapper.add(navList, BorderLayout.NORTH);
        sidebar.add(navWrapper, BorderLayout.CENTER);

        JPanel sidebarFooter = new JPanel(new BorderLayout());
        sidebarFooter.setBackground(UITheme.SURFACE);
        sidebarFooter.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, UITheme.BORDER),
                BorderFactory.createEmptyBorder(12, 14, 14, 14)
        ));
        JButton btnLogout = UITheme.secondaryButton("Logout");
        btnLogout.addActionListener(e -> handleLogout());
        sidebarFooter.add(btnLogout, BorderLayout.CENTER);
        sidebar.add(sidebarFooter, BorderLayout.SOUTH);

        root.add(sidebar, BorderLayout.WEST);

        // Right Area (Topbar + Content)
        JPanel rightArea = new JPanel(new BorderLayout());
        rightArea.setBackground(UITheme.BG_APP);

        JPanel topbar = new JPanel(new BorderLayout());
        topbar.setBackground(UITheme.SURFACE);
        topbar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, UITheme.BORDER),
                BorderFactory.createEmptyBorder(14, 24, 14, 24)
        ));
        lblTopTitle = new JLabel("Dashboard");
        lblTopTitle.setFont(UITheme.FONT_SECTION);
        lblTopTitle.setForeground(UITheme.TEXT_PRIMARY);

        JPanel userBox = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        userBox.setBackground(UITheme.SURFACE);
        JLabel lblUser = new JLabel("Petugas: " + currentAdmin.getNamaLengkap());
        lblUser.setFont(UITheme.FONT_BODY);
        lblUser.setForeground(UITheme.TEXT_SECONDARY);
        userBox.add(lblUser);

        topbar.add(lblTopTitle, BorderLayout.WEST);
        topbar.add(userBox, BorderLayout.EAST);
        rightArea.add(topbar, BorderLayout.NORTH);

        contentPanel.setBackground(UITheme.BG_APP);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        dashboardPanel = new DashboardPanel(() -> {
            navigateTo(CARD_PEMINJAMAN, "Peminjaman");
            peminjamanPanel.openNewLoanTab();
        });
        barangPanel = new BarangPanel();
        kategoriPanel = new KategoriPanel();
        peminjamPanel = new PeminjamPanel();
        peminjamanPanel = new PeminjamanPanel(currentAdmin);
        pengembalianPanel = new PengembalianPanel(currentAdmin);
        laporanPanel = new LaporanPanel();

        contentPanel.add(dashboardPanel, CARD_DASHBOARD);
        contentPanel.add(barangPanel, CARD_BARANG);
        contentPanel.add(kategoriPanel, CARD_KATEGORI);
        contentPanel.add(peminjamPanel, CARD_PEMINJAM);
        contentPanel.add(peminjamanPanel, CARD_PEMINJAMAN);
        contentPanel.add(pengembalianPanel, CARD_PENGEMBALIAN);
        contentPanel.add(laporanPanel, CARD_LAPORAN);

        rightArea.add(contentPanel, BorderLayout.CENTER);
        root.add(rightArea, BorderLayout.CENTER);

        setContentPane(root);
    }

    private void addNavButton(JPanel container, String key, String label) {
        JButton btn = new JButton(label);
        btn.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        btn.setFont(UITheme.FONT_BODY_BOLD);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setFocusPainted(false);
        btn.setOpaque(true);
        btn.setContentAreaFilled(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
        btn.setBackground(UITheme.SURFACE);
        btn.setForeground(UITheme.TEXT_PRIMARY);
        btn.addActionListener(e -> navigateTo(key, label));
        navButtons.put(key, btn);
        container.add(btn);
    }

    private void navigateTo(String key, String title) {
        lblTopTitle.setText(title);
        for (Map.Entry<String, JButton> entry : navButtons.entrySet()) {
            boolean active = entry.getKey().equals(key);
            JButton btn = entry.getValue();
            btn.setBackground(active ? UITheme.ACCENT : UITheme.SURFACE);
            btn.setForeground(active ? Color.WHITE : UITheme.TEXT_PRIMARY);
            btn.setBorder(active
                    ? BorderFactory.createCompoundBorder(
                            BorderFactory.createMatteBorder(0, 4, 0, 0, UITheme.ACCENT_HOVER),
                            BorderFactory.createEmptyBorder(10, 10, 10, 14))
                    : BorderFactory.createEmptyBorder(10, 14, 10, 14));
        }
        cardLayout.show(contentPanel, key);
        refreshCard(key);
    }

    private void refreshCard(String key) {
        switch (key) {
            case CARD_DASHBOARD:
                dashboardPanel.refreshData();
                break;
            case CARD_BARANG:
                barangPanel.refreshData();
                break;
            case CARD_KATEGORI:
                kategoriPanel.refreshData();
                break;
            case CARD_PEMINJAM:
                peminjamPanel.refreshData();
                break;
            case CARD_PEMINJAMAN:
                peminjamanPanel.refreshData();
                break;
            case CARD_PENGEMBALIAN:
                pengembalianPanel.refreshData();
                break;
            case CARD_LAPORAN:
                laporanPanel.refreshData();
                break;
            default:
                break;
        }
    }

    private void handleLogout() {
        if (UITheme.confirm(this, "Keluar dari sesi petugas saat ini?", "Konfirmasi Logout")) {
            LoginFrame login = new LoginFrame();
            login.setVisible(true);
            dispose();
        }
    }
}
