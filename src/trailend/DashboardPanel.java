package trailend;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import trailend.Entity.Barang;
import trailend.Entity.Peminjaman;
import trailend.Imple.BarangImple;
import trailend.Imple.PeminjamanImple;
import trailend.Interface.BarangInterface;
import trailend.Interface.PeminjamanInterface;

/**
 * Panel Dashboard: ringkasan stok, transaksi aktif/terlambat, dan daftar terbaru.
 */
public class DashboardPanel extends JPanel {

    private final BarangInterface barangService = new BarangImple();
    private final PeminjamanInterface peminjamanService = new PeminjamanImple();
    private final Runnable onNewLoanAction;

    private JLabel valTotalFisik;
    private JLabel valTersedia;
    private JLabel valDipinjam;
    private JLabel valPerbaikan;
    private JLabel valTransaksiAktif;
    private JLabel valTerlambat;

    private DefaultTableModel modelTerbaru;
    private DefaultTableModel modelTerlambat;

    public DashboardPanel(Runnable onNewLoanAction) {
        this.onNewLoanAction = onNewLoanAction;
        setLayout(new BorderLayout(0, 16));
        setBackground(UITheme.BG_APP);
        initUI();
    }

    private void initUI() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UITheme.BG_APP);

        JPanel titleBox = new JPanel(new GridLayout(2, 1, 0, 2));
        titleBox.setBackground(UITheme.BG_APP);
        titleBox.add(UITheme.pageTitle("Dashboard"));
        titleBox.add(UITheme.pageSubtitle("Ringkasan inventaris perlengkapan outdoor dan transaksi aktif"));

        JPanel actionBox = new JPanel();
        actionBox.setBackground(UITheme.BG_APP);
        JButton btnRefresh = UITheme.secondaryButton("Muat Ulang");
        btnRefresh.addActionListener(e -> refreshData());
        JButton btnPinjamBaru = UITheme.primaryButton("+ Peminjaman Baru");
        btnPinjamBaru.addActionListener(e -> {
            if (onNewLoanAction != null) {
                onNewLoanAction.run();
            }
        });
        actionBox.add(btnRefresh);
        actionBox.add(btnPinjamBaru);

        header.add(titleBox, BorderLayout.WEST);
        header.add(actionBox, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(0, 16));
        center.setBackground(UITheme.BG_APP);

        JPanel cardsGrid = new JPanel(new GridLayout(2, 3, 12, 12));
        cardsGrid.setBackground(UITheme.BG_APP);

        valTotalFisik = new JLabel("0");
        valTersedia = new JLabel("0");
        valDipinjam = new JLabel("0");
        valPerbaikan = new JLabel("0");
        valTransaksiAktif = new JLabel("0");
        valTerlambat = new JLabel("0");

        cardsGrid.add(kpiCard("Total Barang Fisik", "Unit aktif terdaftar", valTotalFisik, UITheme.TEXT_PRIMARY));
        cardsGrid.add(kpiCard("Stok Tersedia", "Siap dipinjam", valTersedia, UITheme.SUCCESS));
        cardsGrid.add(kpiCard("Sedang Dipinjam", "Berada di peminjam", valDipinjam, UITheme.ACCENT));
        cardsGrid.add(kpiCard("Dalam Perbaikan", "Menunggu pengecekan", valPerbaikan, UITheme.WARNING));
        cardsGrid.add(kpiCard("Transaksi Aktif", "Status DIPINJAM", valTransaksiAktif, UITheme.ACCENT));
        cardsGrid.add(kpiCard("Transaksi Terlambat", "Melewati jatuh tempo", valTerlambat, UITheme.DANGER));

        center.add(cardsGrid, BorderLayout.NORTH);

        JPanel tablesPanel = new JPanel(new GridLayout(1, 2, 12, 0));
        tablesPanel.setBackground(UITheme.BG_APP);

        modelTerbaru = new DefaultTableModel(
                new String[]{"Kode", "Peminjam", "Tgl Pinjam", "Jatuh Tempo", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable tblTerbaru = new JTable(modelTerbaru);
        UITheme.styleTable(tblTerbaru);

        JPanel cardTerbaru = UITheme.cardPanel();
        cardTerbaru.setLayout(new BorderLayout(0, 10));
        JLabel lblTerbaru = new JLabel("Peminjaman Terbaru");
        lblTerbaru.setFont(UITheme.FONT_SECTION);
        lblTerbaru.setForeground(UITheme.TEXT_PRIMARY);
        cardTerbaru.add(lblTerbaru, BorderLayout.NORTH);
        cardTerbaru.add(UITheme.scrollPane(tblTerbaru), BorderLayout.CENTER);

        modelTerlambat = new DefaultTableModel(
                new String[]{"Kode", "Peminjam", "Jatuh Tempo", "Terlambat (Hari)"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable tblTerlambat = new JTable(modelTerlambat);
        UITheme.styleTable(tblTerlambat);
        UITheme.alignRight(tblTerlambat, 3);

        JPanel cardTerlambat = UITheme.cardPanel();
        cardTerlambat.setLayout(new BorderLayout(0, 10));
        JLabel lblTerlambat = new JLabel("Transaksi Terlambat");
        lblTerlambat.setFont(UITheme.FONT_SECTION);
        lblTerlambat.setForeground(UITheme.DANGER);
        cardTerlambat.add(lblTerlambat, BorderLayout.NORTH);
        cardTerlambat.add(UITheme.scrollPane(tblTerlambat), BorderLayout.CENTER);

        tablesPanel.add(cardTerbaru);
        tablesPanel.add(cardTerlambat);
        center.add(tablesPanel, BorderLayout.CENTER);

        add(center, BorderLayout.CENTER);
    }

    private JPanel kpiCard(String title, String subtitle, JLabel valueLabel, Color accentColor) {
        JPanel card = UITheme.cardPanel();
        card.setLayout(new BorderLayout(0, 6));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.BORDER, 1),
                BorderFactory.createEmptyBorder(14, 16, 14, 16)
        ));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(UITheme.FONT_BODY_BOLD);
        lblTitle.setForeground(UITheme.TEXT_SECONDARY);

        valueLabel.setFont(UITheme.FONT_KPI);
        valueLabel.setForeground(accentColor);

        JLabel lblSub = new JLabel(subtitle);
        lblSub.setFont(UITheme.FONT_SMALL);
        lblSub.setForeground(UITheme.TEXT_SECONDARY);

        card.add(lblTitle, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        card.add(lblSub, BorderLayout.SOUTH);
        return card;
    }

    public void refreshData() {
        try {
            List<Barang> barangAktif = barangService.getAllAktif();
            int total = 0;
            int tersedia = 0;
            int perbaikan = 0;
            for (Barang b : barangAktif) {
                total += b.getStokTotal();
                tersedia += b.getStokTersedia();
                perbaikan += b.getStokPerbaikan();
            }
            int dipinjam = Math.max(0, total - tersedia - perbaikan);

            List<Peminjaman> aktifList = peminjamanService.getAktif();
            List<Peminjaman> terlambatList = peminjamanService.getTerlambat();
            List<Peminjaman> semuaList = peminjamanService.getAll(null, null, null, null);

            valTotalFisik.setText(String.valueOf(total));
            valTersedia.setText(String.valueOf(tersedia));
            valDipinjam.setText(String.valueOf(dipinjam));
            valPerbaikan.setText(String.valueOf(perbaikan));
            valTransaksiAktif.setText(String.valueOf(aktifList.size()));
            valTerlambat.setText(String.valueOf(terlambatList.size()));

            modelTerbaru.setRowCount(0);
            int limit = Math.min(10, semuaList.size());
            for (int i = 0; i < limit; i++) {
                Peminjaman p = semuaList.get(i);
                modelTerbaru.addRow(new Object[]{
                    p.getKodePeminjaman(),
                    p.getNamaPeminjam(),
                    p.getTanggalPinjam(),
                    p.getTanggalJatuhTempo(),
                    p.getStatusTampilan()
                });
            }

            modelTerlambat.setRowCount(0);
            LocalDate today = LocalDate.now();
            for (Peminjaman p : terlambatList) {
                long hari = ChronoUnit.DAYS.between(p.getTanggalJatuhTempo(), today);
                modelTerlambat.addRow(new Object[]{
                    p.getKodePeminjaman(),
                    p.getNamaPeminjam(),
                    p.getTanggalJatuhTempo(),
                    hari
                });
            }
        } catch (SQLException ex) {
            UITheme.showError(this, "Gagal memuat data dashboard: " + ex.getMessage());
        }
    }
}
