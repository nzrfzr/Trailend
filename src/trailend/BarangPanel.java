package trailend;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import trailend.Entity.Barang;
import trailend.Entity.Kategori;
import trailend.Imple.BarangImple;
import trailend.Imple.KategoriImple;
import trailend.Interface.BarangInterface;
import trailend.Interface.KategoriInterface;

/**
 * Panel CRUD data barang inventaris dan pengelolaan stok.
 */
public class BarangPanel extends JPanel {

    private final BarangInterface barangService = new BarangImple();
    private final KategoriInterface kategoriService = new KategoriImple();
    private List<Barang> currentList = new ArrayList<>();

    private JTextField txtCari;
    private JComboBox<Kategori> cmbFilterKategori;
    private JComboBox<String> cmbFilterStatus;
    private JTable table;
    private DefaultTableModel model;

    public BarangPanel() {
        setLayout(new BorderLayout(0, 14));
        setBackground(UITheme.BG_APP);
        initUI();
    }

    private void initUI() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UITheme.BG_APP);

        JPanel titleBox = new JPanel(new GridLayout(2, 1, 0, 2));
        titleBox.setBackground(UITheme.BG_APP);
        titleBox.add(UITheme.pageTitle("Data Barang"));
        titleBox.add(UITheme.pageSubtitle("Kelola inventaris perlengkapan outdoor, stok tersedia, dan perbaikan"));

        JButton btnTambah = UITheme.primaryButton("+ Tambah Barang");
        btnTambah.addActionListener(e -> openFormDialog(null));

        JPanel rightHdr = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        rightHdr.setBackground(UITheme.BG_APP);
        rightHdr.add(btnTambah);

        header.add(titleBox, BorderLayout.WEST);
        header.add(rightHdr, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        JPanel card = UITheme.cardPanel();
        card.setLayout(new BorderLayout(0, 12));

        JPanel toolbar = new JPanel(new BorderLayout(8, 8));
        toolbar.setBackground(UITheme.SURFACE);

        JPanel filterBox = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filterBox.setBackground(UITheme.SURFACE);

        txtCari = UITheme.textField(18);
        txtCari.addActionListener(e -> refreshData());

        cmbFilterKategori = new JComboBox<>();
        UITheme.styleInput(cmbFilterKategori);
        cmbFilterKategori.addActionListener(e -> loadTableOnly());

        cmbFilterStatus = new JComboBox<>(new String[]{"SEMUA", "AKTIF", "NONAKTIF"});
        UITheme.styleInput(cmbFilterStatus);
        cmbFilterStatus.addActionListener(e -> loadTableOnly());

        JButton btnCari = UITheme.secondaryButton("Cari");
        btnCari.addActionListener(e -> loadTableOnly());

        filterBox.add(new JLabel("Cari:"));
        filterBox.add(txtCari);
        filterBox.add(new JLabel("Kategori:"));
        filterBox.add(cmbFilterKategori);
        filterBox.add(new JLabel("Status:"));
        filterBox.add(cmbFilterStatus);
        filterBox.add(btnCari);

        JPanel actionBox = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        actionBox.setBackground(UITheme.SURFACE);

        JButton btnEdit = UITheme.secondaryButton("Ubah");
        btnEdit.addActionListener(e -> handleEdit());

        JButton btnPerbaikan = UITheme.secondaryButton("Selesai Perbaikan");
        btnPerbaikan.addActionListener(e -> handleSelesaiPerbaikan());

        JButton btnStok = UITheme.secondaryButton("Sesuaikan Stok");
        btnStok.addActionListener(e -> handleSesuaikanStok());

        JButton btnToggleStatus = UITheme.dangerButton("Aktif/Nonaktif");
        btnToggleStatus.addActionListener(e -> handleToggleStatus());

        actionBox.add(btnEdit);
        actionBox.add(btnPerbaikan);
        actionBox.add(btnStok);
        actionBox.add(btnToggleStatus);

        toolbar.add(filterBox, BorderLayout.WEST);
        toolbar.add(actionBox, BorderLayout.SOUTH);
        card.add(toolbar, BorderLayout.NORTH);

        model = new DefaultTableModel(
                new String[]{"Kode", "Nama Barang", "Kategori", "Satuan", "Total", "Tersedia", "Dipinjam", "Perbaikan", "Ketersediaan", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        UITheme.styleTable(table);
        UITheme.alignRight(table, 4, 5, 6, 7);

        card.add(UITheme.scrollPane(table), BorderLayout.CENTER);
        add(card, BorderLayout.CENTER);
    }

    public void refreshData() {
        loadKategoriFilter();
        loadTableOnly();
    }

    private void loadKategoriFilter() {
        try {
            Object prev = cmbFilterKategori.getSelectedItem();
            int prevId = (prev instanceof Kategori) ? ((Kategori) prev).getIdKategori() : 0;

            cmbFilterKategori.removeAllItems();
            Kategori all = new Kategori(0, "Semua Kategori", null);
            cmbFilterKategori.addItem(all);

            List<Kategori> list = kategoriService.getAll();
            Kategori toSelect = all;
            for (Kategori k : list) {
                cmbFilterKategori.addItem(k);
                if (k.getIdKategori() == prevId) {
                    toSelect = k;
                }
            }
            cmbFilterKategori.setSelectedItem(toSelect);
        } catch (SQLException ex) {
            UITheme.showError(this, "Gagal memuat daftar kategori: " + ex.getMessage());
        }
    }

    private void loadTableOnly() {
        try {
            Kategori selectedKat = (Kategori) cmbFilterKategori.getSelectedItem();
            Integer katId = (selectedKat != null && selectedKat.getIdKategori() > 0)
                    ? selectedKat.getIdKategori() : null;
            String status = (String) cmbFilterStatus.getSelectedItem();

            currentList = barangService.getAll(txtCari.getText(), katId, status);
            model.setRowCount(0);
            for (Barang b : currentList) {
                String ketersediaan = b.getStokTersedia() > 0 ? "Tersedia" : "Habis";
                model.addRow(new Object[]{
                    b.getKodeBarang(),
                    b.getNamaBarang(),
                    b.getNamaKategori(),
                    b.getSatuan(),
                    b.getStokTotal(),
                    b.getStokTersedia(),
                    b.getStokDipinjam(),
                    b.getStokPerbaikan(),
                    ketersediaan,
                    b.getStatus()
                });
            }
        } catch (SQLException ex) {
            UITheme.showError(this, "Gagal memuat data barang: " + ex.getMessage());
        }
    }

    private Barang getSelected() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= currentList.size()) {
            UITheme.showError(this, "Pilih satu barang pada tabel terlebih dahulu.");
            return null;
        }
        return currentList.get(row);
    }

    private void handleEdit() {
        Barang b = getSelected();
        if (b != null) {
            openFormDialog(b);
        }
    }

    private void handleToggleStatus() {
        Barang b = getSelected();
        if (b == null) {
            return;
        }
        String target = b.isAktif() ? "NONAKTIF" : "AKTIF";
        if (!UITheme.confirm(this,
                "Ubah status barang '" + b.getNamaBarang() + "' menjadi " + target + "?",
                "Konfirmasi Status")) {
            return;
        }
        try {
            barangService.setStatus(b.getIdBarang(), target);
            UITheme.showInfo(this, "Status barang diperbarui.");
            loadTableOnly();
        } catch (SQLException ex) {
            UITheme.showError(this, ex.getMessage());
        }
    }

    private void handleSelesaiPerbaikan() {
        Barang b = getSelected();
        if (b == null) {
            return;
        }
        if (b.getStokPerbaikan() <= 0) {
            UITheme.showInfo(this, "Tidak ada stok dalam perbaikan untuk barang ini.");
            return;
        }
        String input = javax.swing.JOptionPane.showInputDialog(
                this,
                "Stok perbaikan saat ini: " + b.getStokPerbaikan() + " " + b.getSatuan()
                + "\nMasukkan jumlah yang selesai diperbaiki:",
                "Selesai Perbaikan",
                javax.swing.JOptionPane.PLAIN_MESSAGE
        );
        if (input == null) {
            return;
        }
        try {
            int jumlah = Integer.parseInt(input.trim());
            barangService.selesaiPerbaikan(b.getIdBarang(), jumlah);
            UITheme.showInfo(this, "Stok perbaikan berhasil dipindahkan ke stok tersedia.");
            loadTableOnly();
        } catch (NumberFormatException ex) {
            UITheme.showError(this, "Masukkan angka bulat yang valid.");
        } catch (SQLException ex) {
            UITheme.showError(this, ex.getMessage());
        }
    }

    private void handleSesuaikanStok() {
        Barang b = getSelected();
        if (b == null) {
            return;
        }
        Frame owner = (Frame) SwingUtilities.getWindowAncestor(this);
        JDialog dialog = new JDialog(owner, "Sesuaikan Stok — " + b.getNamaBarang(), true);
        dialog.setSize(380, 290);
        dialog.setLocationRelativeTo(this);

        JPanel content = new JPanel(new GridBagLayout());
        content.setBackground(UITheme.SURFACE);
        content.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        JTextField txtTotal = UITheme.textField(10);
        txtTotal.setText(String.valueOf(b.getStokTotal()));
        JTextField txtTersedia = UITheme.textField(10);
        txtTersedia.setText(String.valueOf(b.getStokTersedia()));
        JTextField txtPerbaikan = UITheme.textField(10);
        txtPerbaikan.setText(String.valueOf(b.getStokPerbaikan()));

        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 4, 0);
        content.add(UITheme.fieldLabel("Stok Total *"), gbc);
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 10, 0);
        content.add(txtTotal, gbc);

        gbc.gridy = 2;
        gbc.insets = new Insets(0, 0, 4, 0);
        content.add(UITheme.fieldLabel("Stok Tersedia *"), gbc);
        gbc.gridy = 3;
        gbc.insets = new Insets(0, 0, 10, 0);
        content.add(txtTersedia, gbc);

        gbc.gridy = 4;
        gbc.insets = new Insets(0, 0, 4, 0);
        content.add(UITheme.fieldLabel("Stok Perbaikan *"), gbc);
        gbc.gridy = 5;
        gbc.insets = new Insets(0, 0, 14, 0);
        content.add(txtPerbaikan, gbc);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btns.setBackground(UITheme.SURFACE);
        JButton btnBatal = UITheme.secondaryButton("Batal");
        btnBatal.addActionListener(e -> dialog.dispose());
        JButton btnSimpan = UITheme.primaryButton("Simpan");
        btnSimpan.addActionListener(e -> {
            try {
                int total = Integer.parseInt(txtTotal.getText().trim());
                int tersedia = Integer.parseInt(txtTersedia.getText().trim());
                int perbaikan = Integer.parseInt(txtPerbaikan.getText().trim());
                barangService.sesuaikanStok(b.getIdBarang(), total, tersedia, perbaikan);
                dialog.dispose();
                UITheme.showInfo(this, "Stok berhasil disesuaikan.");
                loadTableOnly();
            } catch (NumberFormatException ex) {
                UITheme.showError(dialog, "Semua nilai stok harus berupa angka bulat.");
            } catch (SQLException ex) {
                UITheme.showError(dialog, ex.getMessage());
            }
        });
        btns.add(btnBatal);
        btns.add(btnSimpan);

        gbc.gridy = 6;
        gbc.insets = new Insets(0, 0, 0, 0);
        content.add(btns, gbc);

        dialog.setContentPane(content);
        dialog.setVisible(true);
    }

    private void openFormDialog(Barang existing) {
        List<Kategori> kategoriList;
        try {
            kategoriList = kategoriService.getAll();
            if (kategoriList.isEmpty()) {
                UITheme.showError(this, "Buat minimal satu kategori barang terlebih dahulu.");
                return;
            }
        } catch (SQLException ex) {
            UITheme.showError(this, ex.getMessage());
            return;
        }

        Frame owner = (Frame) SwingUtilities.getWindowAncestor(this);
        JDialog dialog = new JDialog(owner, existing == null ? "Tambah Barang" : "Ubah Barang", true);
        dialog.setSize(480, existing == null ? 520 : 420);
        dialog.setLocationRelativeTo(this);

        JPanel content = new JPanel(new GridBagLayout());
        content.setBackground(UITheme.SURFACE);
        content.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        JTextField txtKode = UITheme.textField(20);
        JTextField txtNama = UITheme.textField(20);
        JComboBox<Kategori> cmbKat = new JComboBox<>(kategoriList.toArray(new Kategori[0]));
        UITheme.styleInput(cmbKat);
        JTextField txtSatuan = UITheme.textField(12);
        txtSatuan.setText("unit");
        JTextField txtStokAwal = UITheme.textField(10);
        txtStokAwal.setText("0");
        JTextArea txtDeskripsi = new JTextArea(3, 20);
        txtDeskripsi.setLineWrap(true);
        txtDeskripsi.setWrapStyleWord(true);
        UITheme.styleInput(txtDeskripsi);

        if (existing != null) {
            txtKode.setText(existing.getKodeBarang());
            txtNama.setText(existing.getNamaBarang());
            txtSatuan.setText(existing.getSatuan());
            txtDeskripsi.setText(existing.getDeskripsi() != null ? existing.getDeskripsi() : "");
            for (Kategori k : kategoriList) {
                if (k.getIdKategori() == existing.getIdKategori()) {
                    cmbKat.setSelectedItem(k);
                    break;
                }
            }
        }

        int row = 0;
        row = addField(content, gbc, row, "Kode Barang *", txtKode);
        row = addField(content, gbc, row, "Nama Barang *", txtNama);
        row = addField(content, gbc, row, "Kategori *", cmbKat);
        row = addField(content, gbc, row, "Satuan *", txtSatuan);
        if (existing == null) {
            row = addField(content, gbc, row, "Stok Awal *", txtStokAwal);
        }

        gbc.gridy = row++;
        gbc.insets = new Insets(0, 0, 4, 0);
        content.add(UITheme.fieldLabel("Deskripsi"), gbc);
        gbc.gridy = row++;
        gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.insets = new Insets(0, 0, 14, 0);
        content.add(new JScrollPane(txtDeskripsi), gbc);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btns.setBackground(UITheme.SURFACE);
        JButton btnBatal = UITheme.secondaryButton("Batal");
        btnBatal.addActionListener(e -> dialog.dispose());
        JButton btnSimpan = UITheme.primaryButton("Simpan");
        btnSimpan.addActionListener(e -> {
            try {
                Barang b = existing != null ? existing : new Barang();
                b.setKodeBarang(txtKode.getText().trim());
                b.setNamaBarang(txtNama.getText().trim());
                Kategori selectedK = (Kategori) cmbKat.getSelectedItem();
                b.setIdKategori(selectedK != null ? selectedK.getIdKategori() : 0);
                b.setSatuan(txtSatuan.getText().trim());
                b.setDeskripsi(txtDeskripsi.getText().trim());
                if (existing == null) {
                    int stokAwal = Integer.parseInt(txtStokAwal.getText().trim());
                    if (stokAwal < 0) {
                        UITheme.showError(dialog, "Stok awal tidak boleh negatif.");
                        return;
                    }
                    b.setStokTotal(stokAwal);
                    b.setStokTersedia(stokAwal);
                    b.setStokPerbaikan(0);
                    barangService.insert(b);
                } else {
                    barangService.update(b);
                }
                dialog.dispose();
                UITheme.showInfo(this, "Data barang berhasil disimpan.");
                loadTableOnly();
            } catch (NumberFormatException ex) {
                UITheme.showError(dialog, "Stok awal harus berupa angka bulat.");
            } catch (SQLException ex) {
                UITheme.showError(dialog, ex.getMessage());
            }
        });
        btns.add(btnBatal);
        btns.add(btnSimpan);

        gbc.gridy = row;
        gbc.weighty = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(0, 0, 0, 0);
        content.add(btns, gbc);

        dialog.setContentPane(content);
        dialog.setVisible(true);
    }

    private int addField(JPanel panel, GridBagConstraints gbc, int row, String label, java.awt.Component comp) {
        gbc.gridy = row++;
        gbc.weighty = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(0, 0, 4, 0);
        panel.add(UITheme.fieldLabel(label), gbc);

        gbc.gridy = row++;
        gbc.insets = new Insets(0, 0, 10, 0);
        panel.add(comp, gbc);
        return row;
    }
}
