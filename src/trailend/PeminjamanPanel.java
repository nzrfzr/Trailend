package trailend;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import trailend.Entity.Admin;
import trailend.Entity.Barang;
import trailend.Entity.DetailPeminjaman;
import trailend.Entity.Peminjam;
import trailend.Entity.Peminjaman;
import trailend.Imple.BarangImple;
import trailend.Imple.PeminjamImple;
import trailend.Imple.PeminjamanImple;
import trailend.Interface.BarangInterface;
import trailend.Interface.PeminjamInterface;
import trailend.Interface.PeminjamanInterface;

/**
 * Panel transaksi peminjaman multi-item dan daftar riwayat peminjaman.
 */
public class PeminjamanPanel extends JPanel {

    private final Admin currentAdmin;
    private final PeminjamanInterface peminjamanService = new PeminjamanImple();
    private final PeminjamInterface peminjamService = new PeminjamImple();
    private final BarangInterface barangService = new BarangImple();

    private JTabbedPane tabs;

    // Tab 1: Daftar Peminjaman
    private JTextField txtCari;
    private JComboBox<String> cmbStatus;
    private JTable tblDaftar;
    private DefaultTableModel modelDaftar;
    private List<Peminjaman> daftarList = new ArrayList<>();

    // Tab 2: Buat Peminjaman Baru
    private JTextField txtKodeTrx;
    private JComboBox<Peminjam> cmbPeminjam;
    private JTextField txtTglPinjam;
    private JTextField txtTglTempo;
    private JTextField txtCatatan;
    private JComboBox<Barang> cmbBarang;
    private JTextField txtJumlah;
    private DefaultTableModel modelKeranjang;
    private JTable tblKeranjang;
    private final List<DetailPeminjaman> keranjang = new ArrayList<>();

    public PeminjamanPanel(Admin currentAdmin) {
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
        titleBox.add(UITheme.pageTitle("Peminjaman Barang"));
        titleBox.add(UITheme.pageSubtitle("Catat transaksi peminjaman multi-item dan pantau status aktif"));
        header.add(titleBox, BorderLayout.WEST);

        add(header, BorderLayout.NORTH);

        tabs = new JTabbedPane();
        tabs.setFont(UITheme.FONT_BODY_BOLD);
        tabs.setBackground(UITheme.SURFACE);
        tabs.addTab("Daftar Peminjaman", buildDaftarTab());
        tabs.addTab("Buat Peminjaman Baru", buildFormTab());

        add(tabs, BorderLayout.CENTER);
    }

    private JPanel buildDaftarTab() {
        JPanel card = UITheme.cardPanel();
        card.setLayout(new BorderLayout(0, 12));

        JPanel toolbar = new JPanel(new BorderLayout(8, 0));
        toolbar.setBackground(UITheme.SURFACE);

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        left.setBackground(UITheme.SURFACE);
        txtCari = UITheme.textField(18);
        txtCari.addActionListener(e -> loadDaftar());
        cmbStatus = new JComboBox<>(new String[]{"SEMUA", "DIPINJAM", "TERLAMBAT", "SELESAI", "DIBATALKAN"});
        UITheme.styleInput(cmbStatus);
        cmbStatus.addActionListener(e -> loadDaftar());
        JButton btnCari = UITheme.secondaryButton("Cari");
        btnCari.addActionListener(e -> loadDaftar());
        left.add(new JLabel("Cari:"));
        left.add(txtCari);
        left.add(new JLabel("Status:"));
        left.add(cmbStatus);
        left.add(btnCari);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.setBackground(UITheme.SURFACE);
        JButton btnDetail = UITheme.secondaryButton("Lihat Detail");
        btnDetail.addActionListener(e -> handleLihatDetail());
        JButton btnBatal = UITheme.dangerButton("Batalkan");
        btnBatal.addActionListener(e -> handleBatalkan());
        JButton btnBaru = UITheme.primaryButton("+ Transaksi Baru");
        btnBaru.addActionListener(e -> openNewLoanTab());
        right.add(btnDetail);
        right.add(btnBatal);
        right.add(btnBaru);

        toolbar.add(left, BorderLayout.WEST);
        toolbar.add(right, BorderLayout.EAST);
        card.add(toolbar, BorderLayout.NORTH);

        modelDaftar = new DefaultTableModel(
                new String[]{"Kode Transaksi", "Peminjam", "Petugas", "Tgl Pinjam", "Jatuh Tempo", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblDaftar = new JTable(modelDaftar);
        tblDaftar.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        UITheme.styleTable(tblDaftar);

        card.add(UITheme.scrollPane(tblDaftar), BorderLayout.CENTER);
        return card;
    }

    private JPanel buildFormTab() {
        JPanel container = new JPanel(new BorderLayout(0, 12));
        container.setBackground(UITheme.BG_APP);
        container.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));

        JPanel formCard = UITheme.cardPanel();
        formCard.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 4, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtKodeTrx = UITheme.textField(16);
        txtKodeTrx.setEditable(false);
        txtKodeTrx.setBackground(UITheme.DISABLED_BG);

        cmbPeminjam = new JComboBox<>();
        UITheme.styleInput(cmbPeminjam);

        txtTglPinjam = UITheme.textField(12);
        txtTglPinjam.setText(LocalDate.now().toString());
        txtTglTempo = UITheme.textField(12);
        txtTglTempo.setText(LocalDate.now().plusDays(3).toString());
        txtCatatan = UITheme.textField(24);

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        formCard.add(UITheme.fieldLabel("Kode Transaksi"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.4;
        formCard.add(txtKodeTrx, gbc);

        gbc.gridx = 2; gbc.weightx = 0;
        formCard.add(UITheme.fieldLabel("Peminjam *"), gbc);
        gbc.gridx = 3; gbc.weightx = 0.6;
        formCard.add(cmbPeminjam, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        formCard.add(UITheme.fieldLabel("Tgl Pinjam (yyyy-MM-dd) *"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.4;
        formCard.add(txtTglPinjam, gbc);

        gbc.gridx = 2; gbc.weightx = 0;
        formCard.add(UITheme.fieldLabel("Jatuh Tempo (yyyy-MM-dd) *"), gbc);
        gbc.gridx = 3; gbc.weightx = 0.6;
        formCard.add(txtTglTempo, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0;
        formCard.add(UITheme.fieldLabel("Catatan"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 3; gbc.weightx = 1.0;
        formCard.add(txtCatatan, gbc);
        gbc.gridwidth = 1;

        container.add(formCard, BorderLayout.NORTH);

        JPanel itemCard = UITheme.cardPanel();
        itemCard.setLayout(new BorderLayout(0, 10));

        JPanel addRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        addRow.setBackground(UITheme.SURFACE);
        cmbBarang = new JComboBox<>();
        UITheme.styleInput(cmbBarang);
        txtJumlah = UITheme.textField(6);
        txtJumlah.setText("1");
        JButton btnTambahItem = UITheme.secondaryButton("+ Tambah Barang");
        btnTambahItem.addActionListener(e -> handleAddItemToCart());
        JButton btnHapusItem = UITheme.dangerButton("Hapus Baris");
        btnHapusItem.addActionListener(e -> handleRemoveItemFromCart());

        addRow.add(UITheme.fieldLabel("Barang:"));
        addRow.add(cmbBarang);
        addRow.add(UITheme.fieldLabel("Jumlah:"));
        addRow.add(txtJumlah);
        addRow.add(btnTambahItem);
        addRow.add(btnHapusItem);
        itemCard.add(addRow, BorderLayout.NORTH);

        modelKeranjang = new DefaultTableModel(
                new String[]{"Kode Barang", "Nama Barang", "Satuan", "Jumlah Pinjam"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblKeranjang = new JTable(modelKeranjang);
        UITheme.styleTable(tblKeranjang);
        UITheme.alignRight(tblKeranjang, 3);
        itemCard.add(UITheme.scrollPane(tblKeranjang), BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        footer.setBackground(UITheme.SURFACE);
        JButton btnResetForm = UITheme.secondaryButton("Reset Form");
        btnResetForm.addActionListener(e -> resetForm());
        JButton btnSimpan = UITheme.primaryButton("Simpan Peminjaman");
        btnSimpan.addActionListener(e -> handleSimpanPeminjaman());
        footer.add(btnResetForm);
        footer.add(btnSimpan);
        itemCard.add(footer, BorderLayout.SOUTH);

        container.add(itemCard, BorderLayout.CENTER);
        return container;
    }

    public void openNewLoanTab() {
        refreshData();
        tabs.setSelectedIndex(1);
    }

    public void refreshData() {
        loadDaftar();
        loadFormDropdowns();
    }

    private void loadDaftar() {
        try {
            daftarList = peminjamanService.getAll(
                    txtCari.getText(),
                    (String) cmbStatus.getSelectedItem(),
                    null,
                    null
            );
            modelDaftar.setRowCount(0);
            for (Peminjaman p : daftarList) {
                modelDaftar.addRow(new Object[]{
                    p.getKodePeminjaman(),
                    p.getNamaPeminjam(),
                    p.getNamaAdmin(),
                    p.getTanggalPinjam(),
                    p.getTanggalJatuhTempo(),
                    p.getStatusTampilan()
                });
            }
        } catch (SQLException ex) {
            UITheme.showError(this, "Gagal memuat daftar peminjaman: " + ex.getMessage());
        }
    }

    private void loadFormDropdowns() {
        try {
            txtKodeTrx.setText(peminjamanService.generateKodePeminjaman());

            cmbPeminjam.removeAllItems();
            for (Peminjam pm : peminjamService.getAllAktif()) {
                cmbPeminjam.addItem(pm);
            }

            cmbBarang.removeAllItems();
            for (Barang b : barangService.getAllAktif()) {
                if (b.getStokTersedia() > 0) {
                    cmbBarang.addItem(b);
                }
            }
        } catch (SQLException ex) {
            UITheme.showError(this, "Gagal memuat data referensi form: " + ex.getMessage());
        }
    }

    private void handleAddItemToCart() {
        Barang b = (Barang) cmbBarang.getSelectedItem();
        if (b == null) {
            UITheme.showError(this, "Tidak ada barang tersedia yang dipilih.");
            return;
        }
        int qty;
        try {
            qty = Integer.parseInt(txtJumlah.getText().trim());
        } catch (NumberFormatException ex) {
            UITheme.showError(this, "Jumlah pinjam harus berupa angka bulat.");
            return;
        }
        if (qty <= 0) {
            UITheme.showError(this, "Jumlah pinjaman harus lebih dari 0.");
            return;
        }

        for (DetailPeminjaman d : keranjang) {
            if (d.getIdBarang() == b.getIdBarang()) {
                int gabungan = d.getJumlahPinjam() + qty;
                if (gabungan > b.getStokTersedia()) {
                    UITheme.showError(this, "Total jumlah melebihi stok tersedia (" + b.getStokTersedia() + ").");
                    return;
                }
                d.setJumlahPinjam(gabungan);
                refreshKeranjangTable();
                return;
            }
        }

        if (qty > b.getStokTersedia()) {
            UITheme.showError(this, "Stok tersedia tidak mencukupi. Stok saat ini: " + b.getStokTersedia() + ".");
            return;
        }

        DetailPeminjaman det = new DetailPeminjaman();
        det.setIdBarang(b.getIdBarang());
        det.setKodeBarang(b.getKodeBarang());
        det.setNamaBarang(b.getNamaBarang());
        det.setSatuan(b.getSatuan());
        det.setJumlahPinjam(qty);
        keranjang.add(det);
        refreshKeranjangTable();
    }

    private void handleRemoveItemFromCart() {
        int row = tblKeranjang.getSelectedRow();
        if (row < 0 || row >= keranjang.size()) {
            UITheme.showError(this, "Pilih baris barang yang akan dihapus dari daftar.");
            return;
        }
        keranjang.remove(row);
        refreshKeranjangTable();
    }

    private void refreshKeranjangTable() {
        modelKeranjang.setRowCount(0);
        for (DetailPeminjaman d : keranjang) {
            modelKeranjang.addRow(new Object[]{
                d.getKodeBarang(),
                d.getNamaBarang(),
                d.getSatuan(),
                d.getJumlahPinjam()
            });
        }
    }

    private void resetForm() {
        keranjang.clear();
        refreshKeranjangTable();
        txtTglPinjam.setText(LocalDate.now().toString());
        txtTglTempo.setText(LocalDate.now().plusDays(3).toString());
        txtCatatan.setText("");
        txtJumlah.setText("1");
        loadFormDropdowns();
    }

    private void handleSimpanPeminjaman() {
        Peminjam peminjam = (Peminjam) cmbPeminjam.getSelectedItem();
        if (peminjam == null) {
            UITheme.showError(this, "Peminjam wajib dipilih.");
            return;
        }
        if (keranjang.isEmpty()) {
            UITheme.showError(this, "Tambahkan minimal satu barang ke transaksi.");
            return;
        }

        LocalDate tglPinjam;
        LocalDate tglTempo;
        try {
            tglPinjam = LocalDate.parse(txtTglPinjam.getText().trim());
            tglTempo = LocalDate.parse(txtTglTempo.getText().trim());
        } catch (DateTimeParseException ex) {
            UITheme.showError(this, "Format tanggal harus yyyy-MM-dd (contoh: 2026-12-22).");
            return;
        }
        if (tglTempo.isBefore(tglPinjam)) {
            UITheme.showError(this, "Tanggal jatuh tempo tidak boleh sebelum tanggal pinjam.");
            return;
        }

        if (!UITheme.confirm(this,
                "Simpan transaksi peminjaman untuk " + peminjam.getNamaLengkap()
                + " dengan " + keranjang.size() + " jenis barang?",
                "Konfirmasi Peminjaman")) {
            return;
        }

        Peminjaman p = new Peminjaman();
        p.setKodePeminjaman(txtKodeTrx.getText().trim());
        p.setIdPeminjam(peminjam.getIdPeminjam());
        p.setIdAdmin(currentAdmin.getIdAdmin());
        p.setTanggalPinjam(tglPinjam);
        p.setTanggalJatuhTempo(tglTempo);
        p.setCatatan(txtCatatan.getText().trim());
        p.setDetails(new ArrayList<>(keranjang));

        try {
            String kode = peminjamanService.buatPeminjaman(p);
            UITheme.showInfo(this, "Transaksi peminjaman berhasil disimpan.\nNomor Transaksi: " + kode);
            resetForm();
            loadDaftar();
            tabs.setSelectedIndex(0);
        } catch (SQLException ex) {
            UITheme.showError(this, ex.getMessage());
        }
    }

    private void handleLihatDetail() {
        int row = tblDaftar.getSelectedRow();
        if (row < 0 || row >= daftarList.size()) {
            UITheme.showError(this, "Pilih satu transaksi pada tabel.");
            return;
        }
        Peminjaman p = daftarList.get(row);
        try {
            List<DetailPeminjaman> details = peminjamanService.getDetails(p.getIdPeminjaman());
            Frame owner = (Frame) SwingUtilities.getWindowAncestor(this);
            JDialog dialog = new JDialog(owner, "Detail Transaksi — " + p.getKodePeminjaman(), true);
            dialog.setSize(620, 360);
            dialog.setLocationRelativeTo(this);

            DefaultTableModel m = new DefaultTableModel(
                    new String[]{"Kode", "Nama Barang", "Satuan", "Pinjam", "Baik", "Rusak", "Hilang"}, 0) {
                @Override
                public boolean isCellEditable(int r, int c) {
                    return false;
                }
            };
            for (DetailPeminjaman d : details) {
                m.addRow(new Object[]{
                    d.getKodeBarang(),
                    d.getNamaBarang(),
                    d.getSatuan(),
                    d.getJumlahPinjam(),
                    d.getJumlahBaik(),
                    d.getJumlahRusak(),
                    d.getJumlahHilang()
                });
            }
            JTable t = new JTable(m);
            UITheme.styleTable(t);
            UITheme.alignRight(t, 3, 4, 5, 6);

            JPanel panel = new JPanel(new BorderLayout(0, 10));
            panel.setBackground(UITheme.SURFACE);
            panel.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
            panel.add(new JLabel("Peminjam: " + p.getNamaPeminjam() + "   |   Status: " + p.getStatusTampilan()),
                    BorderLayout.NORTH);
            panel.add(UITheme.scrollPane(t), BorderLayout.CENTER);
            JButton btnClose = UITheme.secondaryButton("Tutup");
            btnClose.addActionListener(e -> dialog.dispose());
            JPanel foot = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
            foot.setBackground(UITheme.SURFACE);
            foot.add(btnClose);
            panel.add(foot, BorderLayout.SOUTH);

            dialog.setContentPane(panel);
            dialog.setVisible(true);
        } catch (SQLException ex) {
            UITheme.showError(this, ex.getMessage());
        }
    }

    private void handleBatalkan() {
        int row = tblDaftar.getSelectedRow();
        if (row < 0 || row >= daftarList.size()) {
            UITheme.showError(this, "Pilih satu transaksi yang akan dibatalkan.");
            return;
        }
        Peminjaman p = daftarList.get(row);
        if (!"DIPINJAM".equalsIgnoreCase(p.getStatus())) {
            UITheme.showError(this, "Hanya transaksi berstatus DIPINJAM yang dapat dibatalkan.");
            return;
        }
        if (!UITheme.confirm(this,
                "Batalkan transaksi " + p.getKodePeminjaman() + "? Stok barang akan dikembalikan.",
                "Konfirmasi Pembatalan")) {
            return;
        }
        try {
            peminjamanService.batalkanPeminjaman(p.getIdPeminjaman());
            UITheme.showInfo(this, "Transaksi berhasil dibatalkan dan stok dikembalikan.");
            refreshData();
        } catch (SQLException ex) {
            UITheme.showError(this, ex.getMessage());
        }
    }
}
