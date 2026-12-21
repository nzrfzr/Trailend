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
import trailend.Entity.Kategori;
import trailend.Imple.KategoriImple;
import trailend.Interface.KategoriInterface;

/**
 * Panel CRUD data kategori barang outdoor.
 */
public class KategoriPanel extends JPanel {

    private final KategoriInterface kategoriService = new KategoriImple();
    private List<Kategori> currentList = new ArrayList<>();

    private JTextField txtCari;
    private JTable table;
    private DefaultTableModel model;

    public KategoriPanel() {
        setLayout(new BorderLayout(0, 14));
        setBackground(UITheme.BG_APP);
        initUI();
    }

    private void initUI() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UITheme.BG_APP);

        JPanel titleBox = new JPanel(new GridLayout(2, 1, 0, 2));
        titleBox.setBackground(UITheme.BG_APP);
        titleBox.add(UITheme.pageTitle("Kategori Barang"));
        titleBox.add(UITheme.pageSubtitle("Kelola pengelompokan jenis perlengkapan outdoor"));

        JButton btnTambah = UITheme.primaryButton("+ Tambah Kategori");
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
        txtCari = UITheme.textField(24);
        txtCari.addActionListener(e -> refreshData());
        JButton btnCari = UITheme.secondaryButton("Cari");
        btnCari.addActionListener(e -> refreshData());
        JButton btnReset = UITheme.secondaryButton("Reset");
        btnReset.addActionListener(e -> {
            txtCari.setText("");
            refreshData();
        });
        searchBox.add(new JLabel("Cari:"));
        searchBox.add(txtCari);
        searchBox.add(btnCari);
        searchBox.add(btnReset);

        JPanel actionBox = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actionBox.setBackground(UITheme.SURFACE);
        JButton btnEdit = UITheme.secondaryButton("Ubah");
        btnEdit.addActionListener(e -> handleEdit());
        JButton btnHapus = UITheme.dangerButton("Hapus");
        btnHapus.addActionListener(e -> handleDelete());
        actionBox.add(btnEdit);
        actionBox.add(btnHapus);

        toolbar.add(searchBox, BorderLayout.WEST);
        toolbar.add(actionBox, BorderLayout.EAST);
        card.add(toolbar, BorderLayout.NORTH);

        model = new DefaultTableModel(new String[]{"ID", "Nama Kategori", "Deskripsi"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        UITheme.styleTable(table);
        table.getColumnModel().getColumn(0).setMaxWidth(70);
        UITheme.alignRight(table, 0);

        card.add(UITheme.scrollPane(table), BorderLayout.CENTER);
        add(card, BorderLayout.CENTER);
    }

    public void refreshData() {
        try {
            currentList = kategoriService.search(txtCari.getText());
            model.setRowCount(0);
            for (Kategori k : currentList) {
                model.addRow(new Object[]{
                    k.getIdKategori(),
                    k.getNamaKategori(),
                    k.getDeskripsi() != null ? k.getDeskripsi() : "-"
                });
            }
        } catch (SQLException ex) {
            UITheme.showError(this, "Gagal memuat kategori: " + ex.getMessage());
        }
    }

    private Kategori getSelected() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= currentList.size()) {
            UITheme.showError(this, "Pilih satu kategori pada tabel terlebih dahulu.");
            return null;
        }
        return currentList.get(row);
    }

    private void handleEdit() {
        Kategori selected = getSelected();
        if (selected != null) {
            openFormDialog(selected);
        }
    }

    private void handleDelete() {
        Kategori selected = getSelected();
        if (selected == null) {
            return;
        }
        if (!UITheme.confirm(this,
                "Hapus kategori '" + selected.getNamaKategori() + "'?",
                "Konfirmasi Hapus")) {
            return;
        }
        try {
            kategoriService.delete(selected.getIdKategori());
            UITheme.showInfo(this, "Kategori berhasil dihapus.");
            refreshData();
        } catch (SQLException ex) {
            UITheme.showError(this, ex.getMessage());
        }
    }

    private void openFormDialog(Kategori existing) {
        Frame owner = (Frame) SwingUtilities.getWindowAncestor(this);
        JDialog dialog = new JDialog(owner, existing == null ? "Tambah Kategori" : "Ubah Kategori", true);
        dialog.setSize(420, 310);
        dialog.setLocationRelativeTo(this);

        JPanel content = new JPanel(new GridBagLayout());
        content.setBackground(UITheme.SURFACE);
        content.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 4, 0);
        content.add(UITheme.fieldLabel("Nama Kategori *"), gbc);

        JTextField txtNama = UITheme.textField(24);
        if (existing != null) {
            txtNama.setText(existing.getNamaKategori());
        }
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 12, 0);
        content.add(txtNama, gbc);

        gbc.gridy = 2;
        gbc.insets = new Insets(0, 0, 4, 0);
        content.add(UITheme.fieldLabel("Deskripsi"), gbc);

        JTextArea txtDeskripsi = new JTextArea(4, 24);
        txtDeskripsi.setLineWrap(true);
        txtDeskripsi.setWrapStyleWord(true);
        UITheme.styleInput(txtDeskripsi);
        if (existing != null && existing.getDeskripsi() != null) {
            txtDeskripsi.setText(existing.getDeskripsi());
        }
        gbc.gridy = 3;
        gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.insets = new Insets(0, 0, 16, 0);
        content.add(new JScrollPane(txtDeskripsi), gbc);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btns.setBackground(UITheme.SURFACE);
        JButton btnBatal = UITheme.secondaryButton("Batal");
        btnBatal.addActionListener(e -> dialog.dispose());
        JButton btnSimpan = UITheme.primaryButton("Simpan");
        btnSimpan.addActionListener(e -> {
            String nama = txtNama.getText().trim();
            if (nama.isEmpty()) {
                UITheme.showError(dialog, "Nama kategori wajib diisi.");
                return;
            }
            Kategori k = existing != null ? existing : new Kategori();
            k.setNamaKategori(nama);
            k.setDeskripsi(txtDeskripsi.getText().trim());
            try {
                if (existing == null) {
                    kategoriService.insert(k);
                } else {
                    kategoriService.update(k);
                }
                dialog.dispose();
                UITheme.showInfo(this, "Data kategori berhasil disimpan.");
                refreshData();
            } catch (SQLException ex) {
                UITheme.showError(dialog, ex.getMessage());
            }
        });
        btns.add(btnBatal);
        btns.add(btnSimpan);

        gbc.gridy = 4;
        gbc.weighty = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(0, 0, 0, 0);
        content.add(btns, gbc);

        dialog.setContentPane(content);
        dialog.setVisible(true);
    }
}
