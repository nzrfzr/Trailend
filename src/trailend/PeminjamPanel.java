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
import trailend.Entity.Peminjam;
import trailend.Entity.Peminjaman;
import trailend.Imple.PeminjamImple;
import trailend.Imple.PeminjamanImple;
import trailend.Interface.PeminjamInterface;
import trailend.Interface.PeminjamanInterface;

/**
 * Panel CRUD data peminjam perlengkapan outdoor.
 */
public class PeminjamPanel extends JPanel {

    private final PeminjamInterface peminjamService = new PeminjamImple();
    private final PeminjamanInterface peminjamanService = new PeminjamanImple();
    private List<Peminjam> currentList = new ArrayList<>();

    private JTextField txtCari;
    private JComboBox<String> cmbStatus;
    private JTable table;
    private DefaultTableModel model;

    public PeminjamPanel() {
        setLayout(new BorderLayout(0, 14));
        setBackground(UITheme.BG_APP);
        initUI();
    }

    private void initUI() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UITheme.BG_APP);

        JPanel titleBox = new JPanel(new GridLayout(2, 1, 0, 2));
        titleBox.setBackground(UITheme.BG_APP);
        titleBox.add(UITheme.pageTitle("Data Peminjam"));
        titleBox.add(UITheme.pageSubtitle("Kelola identitas peminjam dan riwayat transaksi"));

        JButton btnTambah = UITheme.primaryButton("+ Tambah Peminjam");
        btnTambah.addActionListener(e -> openFormDialog(null));

        JPanel rightHdr = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        rightHdr.setBackground(UITheme.BG_APP);
        rightHdr.add(btnTambah);

        header.add(titleBox, BorderLayout.WEST);
        header.add(rightHdr, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        JPanel card = UITheme.cardPanel();
        card.setLayout(new BorderLayout(0, 12));

        JPanel toolbar = new JPanel(new BorderLayout(8, 0));
        toolbar.setBackground(UITheme.SURFACE);

        JPanel searchBox = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        searchBox.setBackground(UITheme.SURFACE);
        txtCari = UITheme.textField(20);
        txtCari.addActionListener(e -> refreshData());
        cmbStatus = new JComboBox<>(new String[]{"SEMUA", "AKTIF", "NONAKTIF"});
        UITheme.styleInput(cmbStatus);
        cmbStatus.addActionListener(e -> refreshData());
        JButton btnCari = UITheme.secondaryButton("Cari");
        btnCari.addActionListener(e -> refreshData());

        searchBox.add(new JLabel("Cari:"));
        searchBox.add(txtCari);
        searchBox.add(new JLabel("Status:"));
        searchBox.add(cmbStatus);
        searchBox.add(btnCari);

        JPanel actionBox = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actionBox.setBackground(UITheme.SURFACE);
        JButton btnRiwayat = UITheme.secondaryButton("Riwayat");
        btnRiwayat.addActionListener(e -> handleRiwayat());
        JButton btnEdit = UITheme.secondaryButton("Ubah");
        btnEdit.addActionListener(e -> handleEdit());
        JButton btnToggle = UITheme.dangerButton("Aktif/Nonaktif");
        btnToggle.addActionListener(e -> handleToggleStatus());

        actionBox.add(btnRiwayat);
        actionBox.add(btnEdit);
        actionBox.add(btnToggle);

        toolbar.add(searchBox, BorderLayout.WEST);
        toolbar.add(actionBox, BorderLayout.EAST);
        card.add(toolbar, BorderLayout.NORTH);

        model = new DefaultTableModel(
                new String[]{"Kode", "Nama Lengkap", "NIK", "No. Telepon", "Alamat", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        UITheme.styleTable(table);

        card.add(UITheme.scrollPane(table), BorderLayout.CENTER);
        add(card, BorderLayout.CENTER);
    }

    public void refreshData() {
        try {
            currentList = peminjamService.getAll(txtCari.getText(), (String) cmbStatus.getSelectedItem());
            model.setRowCount(0);
            for (Peminjam p : currentList) {
                model.addRow(new Object[]{
                    p.getKodePeminjam() != null ? p.getKodePeminjam() : "-",
                    p.getNamaLengkap(),
                    p.getNik() != null ? p.getNik() : "-",
                    p.getNoTelepon(),
                    p.getAlamat() != null ? p.getAlamat() : "-",
                    p.getStatus()
                });
            }
        } catch (SQLException ex) {
            UITheme.showError(this, "Gagal memuat data peminjam: " + ex.getMessage());
        }
    }

    private Peminjam getSelected() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= currentList.size()) {
            UITheme.showError(this, "Pilih satu peminjam pada tabel terlebih dahulu.");
            return null;
        }
        return currentList.get(row);
    }

    private void handleEdit() {
        Peminjam p = getSelected();
        if (p != null) {
            openFormDialog(p);
        }
    }

    private void handleToggleStatus() {
        Peminjam p = getSelected();
        if (p == null) {
            return;
        }
        String target = p.isAktif() ? "NONAKTIF" : "AKTIF";
        if (!UITheme.confirm(this,
                "Ubah status peminjam '" + p.getNamaLengkap() + "' menjadi " + target + "?",
                "Konfirmasi Status")) {
            return;
        }
        try {
            peminjamService.setStatus(p.getIdPeminjam(), target);
            UITheme.showInfo(this, "Status peminjam diperbarui.");
            refreshData();
        } catch (SQLException ex) {
            UITheme.showError(this, ex.getMessage());
        }
    }

    private void handleRiwayat() {
        Peminjam p = getSelected();
        if (p == null) {
            return;
        }
        try {
            List<Peminjaman> all = peminjamanService.getAll(p.getNamaLengkap(), null, null, null);
            Frame owner = (Frame) SwingUtilities.getWindowAncestor(this);
            JDialog dialog = new JDialog(owner, "Riwayat Peminjaman — " + p.getNamaLengkap(), true);
            dialog.setSize(620, 360);
            dialog.setLocationRelativeTo(this);

            DefaultTableModel m = new DefaultTableModel(
                    new String[]{"Kode Transaksi", "Tgl Pinjam", "Jatuh Tempo", "Status"}, 0) {
                @Override
                public boolean isCellEditable(int row, int col) {
                    return false;
                }
            };
            for (Peminjaman trx : all) {
                if (trx.getIdPeminjam() == p.getIdPeminjam()) {
                    m.addRow(new Object[]{
                        trx.getKodePeminjaman(),
                        trx.getTanggalPinjam(),
                        trx.getTanggalJatuhTempo(),
                        trx.getStatusTampilan()
                    });
                }
            }
            JTable tbl = new JTable(m);
            UITheme.styleTable(tbl);

            JPanel panel = new JPanel(new BorderLayout(0, 10));
            panel.setBackground(UITheme.SURFACE);
            panel.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
            panel.add(UITheme.scrollPane(tbl), BorderLayout.CENTER);

            JButton btnTutup = UITheme.secondaryButton("Tutup");
            btnTutup.addActionListener(e -> dialog.dispose());
            JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
            footer.setBackground(UITheme.SURFACE);
            footer.add(btnTutup);
            panel.add(footer, BorderLayout.SOUTH);

            dialog.setContentPane(panel);
            dialog.setVisible(true);
        } catch (SQLException ex) {
            UITheme.showError(this, ex.getMessage());
        }
    }

    private void openFormDialog(Peminjam existing) {
        Frame owner = (Frame) SwingUtilities.getWindowAncestor(this);
        JDialog dialog = new JDialog(owner, existing == null ? "Tambah Peminjam" : "Ubah Peminjam", true);
        dialog.setSize(450, 470);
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
        JTextField txtNik = UITheme.textField(20);
        JTextField txtTelp = UITheme.textField(20);
        JTextArea txtAlamat = new JTextArea(3, 20);
        txtAlamat.setLineWrap(true);
        txtAlamat.setWrapStyleWord(true);
        UITheme.styleInput(txtAlamat);

        if (existing != null) {
            txtKode.setText(existing.getKodePeminjam() != null ? existing.getKodePeminjam() : "");
            txtNama.setText(existing.getNamaLengkap());
            txtNik.setText(existing.getNik() != null ? existing.getNik() : "");
            txtTelp.setText(existing.getNoTelepon());
            txtAlamat.setText(existing.getAlamat() != null ? existing.getAlamat() : "");
        }

        int row = 0;
        row = addField(content, gbc, row, "Kode Peminjam (Opsional)", txtKode);
        row = addField(content, gbc, row, "Nama Lengkap *", txtNama);
        row = addField(content, gbc, row, "NIK (Opsional)", txtNik);
        row = addField(content, gbc, row, "No. Telepon *", txtTelp);

        gbc.gridy = row++;
        gbc.insets = new Insets(0, 0, 4, 0);
        content.add(UITheme.fieldLabel("Alamat"), gbc);
        gbc.gridy = row++;
        gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.insets = new Insets(0, 0, 14, 0);
        content.add(new JScrollPane(txtAlamat), gbc);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btns.setBackground(UITheme.SURFACE);
        JButton btnBatal = UITheme.secondaryButton("Batal");
        btnBatal.addActionListener(e -> dialog.dispose());
        JButton btnSimpan = UITheme.primaryButton("Simpan");
        btnSimpan.addActionListener(e -> {
            Peminjam p = existing != null ? existing : new Peminjam();
            p.setKodePeminjam(txtKode.getText().trim());
            p.setNamaLengkap(txtNama.getText().trim());
            p.setNik(txtNik.getText().trim());
            p.setNoTelepon(txtTelp.getText().trim());
            p.setAlamat(txtAlamat.getText().trim());
            try {
                if (existing == null) {
                    peminjamService.insert(p);
                } else {
                    peminjamService.update(p);
                }
                dialog.dispose();
                UITheme.showInfo(this, "Data peminjam berhasil disimpan.");
                refreshData();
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
