package trailend;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import trailend.Entity.Admin;
import trailend.Entity.DetailPeminjaman;
import trailend.Entity.Peminjaman;
import trailend.Entity.Pengembalian;
import trailend.Imple.PeminjamanImple;
import trailend.Interface.PeminjamanInterface;

/**
 * Panel pengembalian penuh satu transaksi beserta pencatatan kondisi barang dan denda.
 */
public class PengembalianPanel extends JPanel {

    private static final BigDecimal DEFAULT_DENDA_PER_HARI = new BigDecimal("5000");

    private final Admin currentAdmin;
    private final PeminjamanInterface peminjamanService = new PeminjamanImple();

    private List<Peminjaman> aktifList = new ArrayList<>();
    private Peminjaman selectedPeminjaman;
    private List<DetailPeminjaman> selectedDetails = new ArrayList<>();

    private JTable tblAktif;
    private DefaultTableModel modelAktif;
    private JTable tblKondisi;
    private DefaultTableModel modelKondisi;

    private JLabel lblSelectedTrx;
    private JTextField txtTglKembali;
    private JTextField txtDendaPerHari;
    private JTextField txtCatatan;
    private JLabel lblEstimasiDenda;

    public PengembalianPanel(Admin currentAdmin) {
        this.currentAdmin = currentAdmin;
        setLayout(new BorderLayout(0, 14));
        setBackground(UITheme.BG_APP);
        initUI();
    }

    private void initUI() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UITheme.BG_APP);

        JPanel titleBox = new JPanel(new GridLayout(2, 1, 0, 2));
        titleBox.setBackground(UITheme.BG_APP);
        titleBox.add(UITheme.pageTitle("Pengembalian Barang"));
        titleBox.add(UITheme.pageSubtitle("Pilih transaksi aktif, periksa kondisi tiap barang, dan hitung denda keterlambatan"));

        JButton btnRefresh = UITheme.secondaryButton("Muat Ulang");
        btnRefresh.addActionListener(e -> refreshData());
        JPanel rightHdr = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        rightHdr.setBackground(UITheme.BG_APP);
        rightHdr.add(btnRefresh);

        header.add(titleBox, BorderLayout.WEST);
        header.add(rightHdr, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        JPanel topCard = UITheme.cardPanel();
        topCard.setLayout(new BorderLayout(0, 8));
        JLabel lblTop = new JLabel("Transaksi Aktif (Status DIPINJAM)");
        lblTop.setFont(UITheme.FONT_SECTION);
        lblTop.setForeground(UITheme.TEXT_PRIMARY);
        topCard.add(lblTop, BorderLayout.NORTH);

        modelAktif = new DefaultTableModel(
                new String[]{"Kode Transaksi", "Peminjam", "Tgl Pinjam", "Jatuh Tempo", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        tblAktif = new JTable(modelAktif);
        tblAktif.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        UITheme.styleTable(tblAktif);
        tblAktif.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                loadSelectedTransaction();
            }
        });
        topCard.add(UITheme.scrollPane(tblAktif), BorderLayout.CENTER);

        JPanel bottomCard = UITheme.cardPanel();
        bottomCard.setLayout(new BorderLayout(0, 10));

        JPanel formTop = new JPanel(new GridBagLayout());
        formTop.setBackground(UITheme.SURFACE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 4, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        lblSelectedTrx = new JLabel("Pilih transaksi di atas untuk memulai pengembalian.");
        lblSelectedTrx.setFont(UITheme.FONT_BODY_BOLD);
        lblSelectedTrx.setForeground(UITheme.ACCENT);

        txtTglKembali = UITheme.textField(11);
        txtTglKembali.setText(LocalDate.now().toString());
        txtDendaPerHari = UITheme.textField(10);
        txtDendaPerHari.setText(DEFAULT_DENDA_PER_HARI.toPlainString());
        txtCatatan = UITheme.textField(20);
        lblEstimasiDenda = new JLabel("Estimasi Denda: Rp0 (0 hari)");
        lblEstimasiDenda.setFont(UITheme.FONT_BODY_BOLD);
        lblEstimasiDenda.setForeground(UITheme.TEXT_PRIMARY);

        JButton btnHitung = UITheme.secondaryButton("Hitung Denda");
        btnHitung.addActionListener(e -> updateEstimasiDenda());

        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 6;
        formTop.add(lblSelectedTrx, gbc);
        gbc.gridwidth = 1;

        gbc.gridx = 0; gbc.gridy = 1;
        formTop.add(UITheme.fieldLabel("Tgl Kembali *"), gbc);
        gbc.gridx = 1;
        formTop.add(txtTglKembali, gbc);

        gbc.gridx = 2;
        formTop.add(UITheme.fieldLabel("Denda / Hari (Rp) *"), gbc);
        gbc.gridx = 3;
        formTop.add(txtDendaPerHari, gbc);

        gbc.gridx = 4;
        formTop.add(btnHitung, gbc);
        gbc.gridx = 5; gbc.weightx = 1.0;
        formTop.add(lblEstimasiDenda, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0;
        formTop.add(UITheme.fieldLabel("Catatan"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 5; gbc.weightx = 1.0;
        formTop.add(txtCatatan, gbc);

        bottomCard.add(formTop, BorderLayout.NORTH);

        modelKondisi = new DefaultTableModel(
                new String[]{"Kode", "Nama Barang", "Jumlah Pinjam", "Baik", "Rusak", "Hilang"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return col >= 3 && col <= 5;
            }
        };
        tblKondisi = new JTable(modelKondisi);
        UITheme.styleTable(tblKondisi);
        UITheme.alignRight(tblKondisi, 2, 3, 4, 5);
        bottomCard.add(UITheme.scrollPane(tblKondisi), BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        footer.setBackground(UITheme.SURFACE);
        JButton btnProses = UITheme.primaryButton("Proses Pengembalian");
        btnProses.addActionListener(e -> handleProsesPengembalian());
        footer.add(btnProses);
        bottomCard.add(footer, BorderLayout.SOUTH);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, topCard, bottomCard);
        split.setResizeWeight(0.42);
        split.setBorder(null);
        split.setBackground(UITheme.BG_APP);
        add(split, BorderLayout.CENTER);
    }

    public void refreshData() {
        selectedPeminjaman = null;
        selectedDetails.clear();
        modelKondisi.setRowCount(0);
        lblSelectedTrx.setText("Pilih transaksi di atas untuk memulai pengembalian.");
        lblEstimasiDenda.setText("Estimasi Denda: Rp0 (0 hari)");
        txtTglKembali.setText(LocalDate.now().toString());
        try {
            aktifList = peminjamanService.getAktif();
            modelAktif.setRowCount(0);
            for (Peminjaman p : aktifList) {
                modelAktif.addRow(new Object[]{
                    p.getKodePeminjaman(),
                    p.getNamaPeminjam(),
                    p.getTanggalPinjam(),
                    p.getTanggalJatuhTempo(),
                    p.getStatusTampilan()
                });
            }
        } catch (SQLException ex) {
            UITheme.showError(this, "Gagal memuat transaksi aktif: " + ex.getMessage());
        }
    }

    private void loadSelectedTransaction() {
        int row = tblAktif.getSelectedRow();
        if (row < 0 || row >= aktifList.size()) {
            return;
        }
        selectedPeminjaman = aktifList.get(row);
        lblSelectedTrx.setText("Transaksi: " + selectedPeminjaman.getKodePeminjaman()
                + " — Peminjam: " + selectedPeminjaman.getNamaPeminjam()
                + " (Jatuh Tempo: " + selectedPeminjaman.getTanggalJatuhTempo() + ")");
        try {
            selectedDetails = peminjamanService.getDetails(selectedPeminjaman.getIdPeminjaman());
            modelKondisi.setRowCount(0);
            for (DetailPeminjaman d : selectedDetails) {
                modelKondisi.addRow(new Object[]{
                    d.getKodeBarang(),
                    d.getNamaBarang(),
                    d.getJumlahPinjam(),
                    d.getJumlahPinjam(),
                    0,
                    0
                });
            }
            updateEstimasiDenda();
        } catch (SQLException ex) {
            UITheme.showError(this, "Gagal memuat detail barang: " + ex.getMessage());
        }
    }

    private void updateEstimasiDenda() {
        if (selectedPeminjaman == null) {
            return;
        }
        try {
            LocalDate tglKembali = LocalDate.parse(txtTglKembali.getText().trim());
            BigDecimal tarif = new BigDecimal(txtDendaPerHari.getText().trim());
            if (tarif.compareTo(BigDecimal.ZERO) < 0) {
                tarif = BigDecimal.ZERO;
            }
            long hari = Math.max(0, ChronoUnit.DAYS.between(selectedPeminjaman.getTanggalJatuhTempo(), tglKembali));
            BigDecimal total = tarif.multiply(BigDecimal.valueOf(hari));
            lblEstimasiDenda.setText("Estimasi Denda: " + UITheme.formatRupiah(total) + " (" + hari + " hari)");
        } catch (DateTimeParseException | NumberFormatException ex) {
            lblEstimasiDenda.setText("Format tanggal / tarif denda tidak valid.");
        }
    }

    private void handleProsesPengembalian() {
        if (selectedPeminjaman == null || selectedDetails.isEmpty()) {
            UITheme.showError(this, "Pilih transaksi aktif yang akan dikembalikan.");
            return;
        }
        if (tblKondisi.isEditing()) {
            tblKondisi.getCellEditor().stopCellEditing();
        }

        LocalDate tglKembali;
        BigDecimal tarif;
        try {
            tglKembali = LocalDate.parse(txtTglKembali.getText().trim());
        } catch (DateTimeParseException ex) {
            UITheme.showError(this, "Format tanggal kembali harus yyyy-MM-dd.");
            return;
        }
        try {
            tarif = new BigDecimal(txtDendaPerHari.getText().trim());
            if (tarif.compareTo(BigDecimal.ZERO) < 0) {
                UITheme.showError(this, "Tarif denda tidak boleh negatif.");
                return;
            }
        } catch (NumberFormatException ex) {
            UITheme.showError(this, "Tarif denda harus berupa angka.");
            return;
        }

        List<DetailPeminjaman> kondisiInput = new ArrayList<>();
        for (int i = 0; i < selectedDetails.size(); i++) {
            DetailPeminjaman orig = selectedDetails.get(i);
            int baik;
            int rusak;
            int hilang;
            try {
                baik = Integer.parseInt(String.valueOf(modelKondisi.getValueAt(i, 3)).trim());
                rusak = Integer.parseInt(String.valueOf(modelKondisi.getValueAt(i, 4)).trim());
                hilang = Integer.parseInt(String.valueOf(modelKondisi.getValueAt(i, 5)).trim());
            } catch (NumberFormatException ex) {
                UITheme.showError(this, "Jumlah baik/rusak/hilang pada baris " + (i + 1) + " harus berupa angka bulat.");
                return;
            }
            if (baik < 0 || rusak < 0 || hilang < 0) {
                UITheme.showError(this, "Jumlah kondisi barang tidak boleh negatif.");
                return;
            }
            if (baik + rusak + hilang != orig.getJumlahPinjam()) {
                UITheme.showError(this, "Jumlah baik + rusak + hilang untuk '" + orig.getNamaBarang()
                        + "' harus sama dengan jumlah pinjam (" + orig.getJumlahPinjam() + ").");
                return;
            }
            DetailPeminjaman item = new DetailPeminjaman();
            item.setIdDetail(orig.getIdDetail());
            item.setIdBarang(orig.getIdBarang());
            item.setJumlahPinjam(orig.getJumlahPinjam());
            item.setJumlahBaik(baik);
            item.setJumlahRusak(rusak);
            item.setJumlahHilang(hilang);
            kondisiInput.add(item);
        }

        updateEstimasiDenda();
        if (!UITheme.confirm(this,
                "Selesaikan pengembalian transaksi " + selectedPeminjaman.getKodePeminjaman()
                + "?\n" + lblEstimasiDenda.getText(),
                "Konfirmasi Pengembalian")) {
            return;
        }

        try {
            Pengembalian pg = peminjamanService.prosesPengembalian(
                    selectedPeminjaman.getIdPeminjaman(),
                    currentAdmin.getIdAdmin(),
                    tglKembali,
                    tarif,
                    txtCatatan.getText().trim(),
                    kondisiInput
            );
            UITheme.showInfo(this,
                    "Pengembalian berhasil diproses.\n"
                    + "Hari Terlambat: " + pg.getHariTerlambat() + " hari\n"
                    + "Total Denda: " + UITheme.formatRupiah(pg.getTotalDenda()));
            refreshData();
        } catch (SQLException ex) {
            UITheme.showError(this, ex.getMessage());
        }
    }
}
