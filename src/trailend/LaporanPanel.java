package trailend;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import trailend.Entity.Barang;
import trailend.Entity.Peminjaman;
import trailend.Entity.Pengembalian;
import trailend.Imple.BarangImple;
import trailend.Imple.PeminjamanImple;
import trailend.Interface.BarangInterface;
import trailend.Interface.PeminjamanInterface;

/**
 * Panel laporan operasional inventaris, peminjaman, pengembalian, dan keterlambatan.
 */
public class LaporanPanel extends JPanel {

    private final BarangInterface barangService = new BarangImple();
    private final PeminjamanInterface peminjamanService = new PeminjamanImple();

    private JComboBox<String> cmbJenis;
    private JTextField txtCari;
    private JTextField txtDari;
    private JTextField txtSampai;
    private JTable table;
    private DefaultTableModel model;
    private JLabel lblRingkasan;

    public LaporanPanel() {
        setLayout(new BorderLayout(0, 14));
        setBackground(UITheme.BG_APP);
        initUI();
    }

    private void initUI() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UITheme.BG_APP);

        JPanel titleBox = new JPanel(new GridLayout(2, 1, 0, 2));
        titleBox.setBackground(UITheme.BG_APP);
        titleBox.add(UITheme.pageTitle("Laporan Operasional"));
        titleBox.add(UITheme.pageSubtitle("Pantau ringkasan inventaris, riwayat peminjaman, pengembalian, dan denda"));
        header.add(titleBox, BorderLayout.WEST);
        add(header, BorderLayout.NORTH);

        JPanel card = UITheme.cardPanel();
        card.setLayout(new BorderLayout(0, 12));

        JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filterBar.setBackground(UITheme.SURFACE);

        cmbJenis = new JComboBox<>(new String[]{
            "Inventaris Barang",
            "Riwayat Peminjaman",
            "Riwayat Pengembalian",
            "Transaksi Terlambat",
            "Barang Dalam Perbaikan"
        });
        UITheme.styleInput(cmbJenis);
        cmbJenis.addActionListener(e -> refreshData());

        txtCari = UITheme.textField(14);
        txtDari = UITheme.textField(9);
        txtSampai = UITheme.textField(9);

        JButton btnTampilkan = UITheme.primaryButton("Tampilkan");
        btnTampilkan.addActionListener(e -> refreshData());
        JButton btnReset = UITheme.secondaryButton("Reset");
        btnReset.addActionListener(e -> {
            txtCari.setText("");
            txtDari.setText("");
            txtSampai.setText("");
            refreshData();
        });

        filterBar.add(new JLabel("Jenis:"));
        filterBar.add(cmbJenis);
        filterBar.add(new JLabel("Cari:"));
        filterBar.add(txtCari);
        filterBar.add(new JLabel("Dari:"));
        filterBar.add(txtDari);
        filterBar.add(new JLabel("Sampai:"));
        filterBar.add(txtSampai);
        filterBar.add(btnTampilkan);
        filterBar.add(btnReset);

        card.add(filterBar, BorderLayout.NORTH);

        model = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(model);
        UITheme.styleTable(table);
        card.add(UITheme.scrollPane(table), BorderLayout.CENTER);

        lblRingkasan = new JLabel("Total baris: 0");
        lblRingkasan.setFont(UITheme.FONT_BODY_BOLD);
        lblRingkasan.setForeground(UITheme.TEXT_PRIMARY);
        card.add(lblRingkasan, BorderLayout.SOUTH);

        add(card, BorderLayout.CENTER);
    }

    public void refreshData() {
        LocalDate dari = null;
        LocalDate sampai = null;
        try {
            if (!txtDari.getText().trim().isEmpty()) {
                dari = LocalDate.parse(txtDari.getText().trim());
            }
            if (!txtSampai.getText().trim().isEmpty()) {
                sampai = LocalDate.parse(txtSampai.getText().trim());
            }
        } catch (DateTimeParseException ex) {
            UITheme.showError(this, "Format tanggal filter harus yyyy-MM-dd.");
            return;
        }

        String jenis = (String) cmbJenis.getSelectedItem();
        String kw = txtCari.getText().trim();

        try {
            if ("Inventaris Barang".equals(jenis)) {
                loadInventaris(kw, false);
            } else if ("Barang Dalam Perbaikan".equals(jenis)) {
                loadInventaris(kw, true);
            } else if ("Riwayat Peminjaman".equals(jenis)) {
                loadPeminjaman(kw, dari, sampai);
            } else if ("Riwayat Pengembalian".equals(jenis)) {
                loadPengembalian(kw, dari, sampai);
            } else if ("Transaksi Terlambat".equals(jenis)) {
                loadTerlambat(kw);
            }
        } catch (SQLException ex) {
            UITheme.showError(this, "Gagal memuat laporan: " + ex.getMessage());
        }
    }

    private void loadInventaris(String kw, boolean hanyaPerbaikan) throws SQLException {
        model.setColumnIdentifiers(new String[]{
            "Kode", "Nama Barang", "Kategori", "Total", "Tersedia", "Dipinjam", "Perbaikan", "Status"
        });
        model.setRowCount(0);
        List<Barang> list = barangService.getAll(kw, null, null);
        int sumTotal = 0;
        int sumTersedia = 0;
        int sumPerbaikan = 0;
        int count = 0;
        for (Barang b : list) {
            if (hanyaPerbaikan && b.getStokPerbaikan() <= 0) {
                continue;
            }
            model.addRow(new Object[]{
                b.getKodeBarang(),
                b.getNamaBarang(),
                b.getNamaKategori(),
                b.getStokTotal(),
                b.getStokTersedia(),
                b.getStokDipinjam(),
                b.getStokPerbaikan(),
                b.getStatus()
            });
            sumTotal += b.getStokTotal();
            sumTersedia += b.getStokTersedia();
            sumPerbaikan += b.getStokPerbaikan();
            count++;
        }
        UITheme.alignRight(table, 3, 4, 5, 6);
        lblRingkasan.setText(String.format("Total item: %d | Total Unit: %d | Tersedia: %d | Perbaikan: %d",
                count, sumTotal, sumTersedia, sumPerbaikan));
    }

    private void loadPeminjaman(String kw, LocalDate dari, LocalDate sampai) throws SQLException {
        model.setColumnIdentifiers(new String[]{
            "Kode Transaksi", "Peminjam", "Petugas", "Tgl Pinjam", "Jatuh Tempo", "Status"
        });
        model.setRowCount(0);
        List<Peminjaman> list = peminjamanService.getAll(kw, null, dari, sampai);
        for (Peminjaman p : list) {
            model.addRow(new Object[]{
                p.getKodePeminjaman(),
                p.getNamaPeminjam(),
                p.getNamaAdmin(),
                p.getTanggalPinjam(),
                p.getTanggalJatuhTempo(),
                p.getStatusTampilan()
            });
        }
        lblRingkasan.setText("Total transaksi peminjaman: " + list.size());
    }

    private void loadPengembalian(String kw, LocalDate dari, LocalDate sampai) throws SQLException {
        model.setColumnIdentifiers(new String[]{
            "Kode Transaksi", "Peminjam", "Petugas", "Tgl Kembali", "Hari Terlambat", "Denda/Hari", "Total Denda"
        });
        model.setRowCount(0);
        List<Pengembalian> list = peminjamanService.getAllPengembalian(kw, dari, sampai);
        BigDecimal sumDenda = BigDecimal.ZERO;
        for (Pengembalian pg : list) {
            model.addRow(new Object[]{
                pg.getKodePeminjaman(),
                pg.getNamaPeminjam(),
                pg.getNamaAdmin(),
                pg.getTanggalKembali(),
                pg.getHariTerlambat(),
                UITheme.formatRupiah(pg.getDendaPerHari()),
                UITheme.formatRupiah(pg.getTotalDenda())
            });
            sumDenda = sumDenda.add(pg.getTotalDenda());
        }
        UITheme.alignRight(table, 4, 5, 6);
        lblRingkasan.setText("Total pengembalian: " + list.size() + " | Total Denda Terkumpul: " + UITheme.formatRupiah(sumDenda));
    }

    private void loadTerlambat(String kw) throws SQLException {
        model.setColumnIdentifiers(new String[]{
            "Kode Transaksi", "Peminjam", "Tgl Pinjam", "Jatuh Tempo", "Hari Terlambat"
        });
        model.setRowCount(0);
        List<Peminjaman> list = peminjamanService.getTerlambat();
        LocalDate today = LocalDate.now();
        int count = 0;
        for (Peminjaman p : list) {
            if (!kw.isEmpty()
                    && !p.getKodePeminjaman().toLowerCase().contains(kw.toLowerCase())
                    && !p.getNamaPeminjam().toLowerCase().contains(kw.toLowerCase())) {
                continue;
            }
            long hari = ChronoUnit.DAYS.between(p.getTanggalJatuhTempo(), today);
            model.addRow(new Object[]{
                p.getKodePeminjaman(),
                p.getNamaPeminjam(),
                p.getTanggalPinjam(),
                p.getTanggalJatuhTempo(),
                hari
            });
            count++;
        }
        UITheme.alignRight(table, 4);
        lblRingkasan.setText("Total transaksi terlambat: " + count);
    }
}
