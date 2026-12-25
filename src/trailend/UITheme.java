package trailend;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.text.NumberFormat;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.table.DefaultTableCellRenderer;

/**
 * Helper komponen UI Trailend menggunakan gaya default Java Swing.
 */
public final class UITheme {

    public static final Color BG_APP = UIManager.getColor("Panel.background");
    public static final Color SURFACE = UIManager.getColor("Panel.background");
    public static final Color TEXT_PRIMARY = UIManager.getColor("Label.foreground");
    public static final Color TEXT_SECONDARY = Color.DARK_GRAY;
    public static final Color ACCENT = new Color(0x33, 0x66, 0x99);
    public static final Color ACCENT_HOVER = new Color(0x26, 0x4D, 0x73);
    public static final Color BORDER = Color.GRAY;
    public static final Color SUCCESS = new Color(0x2E, 0x7D, 0x32);
    public static final Color WARNING = new Color(0xB7, 0x79, 0x1F);
    public static final Color DANGER = new Color(0xC6, 0x28, 0x28);
    public static final Color DISABLED_BG = UIManager.getColor("TextField.inactiveBackground");

    public static final Font FONT_TITLE = new Font("Dialog", Font.BOLD, 18);
    public static final Font FONT_SUBTITLE = new Font("Dialog", Font.PLAIN, 12);
    public static final Font FONT_SECTION = new Font("Dialog", Font.BOLD, 14);
    public static final Font FONT_BODY = new Font("Dialog", Font.PLAIN, 12);
    public static final Font FONT_BODY_BOLD = new Font("Dialog", Font.BOLD, 12);
    public static final Font FONT_SMALL = new Font("Dialog", Font.PLAIN, 11);
    public static final Font FONT_KPI = new Font("Dialog", Font.BOLD, 24);

    private UITheme() {
    }

    public static JButton primaryButton(String text) {
        return new JButton(text);
    }

    public static JButton secondaryButton(String text) {
        return new JButton(text);
    }

    public static JButton dangerButton(String text) {
        return new JButton(text);
    }

    public static JTextField textField(int columns) {
        return new JTextField(columns);
    }

    public static JPasswordField passwordField(int columns) {
        return new JPasswordField(columns);
    }

    public static void styleInput(JComponent comp) {
        // Menggunakan tampilan default Java Swing
    }

    public static JPanel cardPanel() {
        JPanel p = new JPanel();
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEtchedBorder(),
                BorderFactory.createEmptyBorder(12, 14, 12, 14)
        ));
        return p;
    }

    public static void styleTable(JTable table) {
        table.setRowHeight(24);
        table.setFillsViewportHeight(true);
        table.getTableHeader().setReorderingAllowed(false);
    }

    public static JScrollPane scrollPane(Component view) {
        return new JScrollPane(view);
    }

    public static JLabel pageTitle(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(FONT_TITLE);
        return lbl;
    }

    public static JLabel pageSubtitle(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(FONT_SUBTITLE);
        return lbl;
    }

    public static JLabel fieldLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(FONT_BODY_BOLD);
        return lbl;
    }

    public static void alignRight(JTable table, int... columnIndices) {
        DefaultTableCellRenderer right = new DefaultTableCellRenderer();
        right.setHorizontalAlignment(SwingConstants.RIGHT);
        for (int idx : columnIndices) {
            if (idx >= 0 && idx < table.getColumnModel().getColumnCount()) {
                table.getColumnModel().getColumn(idx).setCellRenderer(right);
            }
        }
    }

    public static String formatRupiah(Number amount) {
        NumberFormat nf = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID"));
        return nf.format(amount == null ? 0 : amount);
    }

    public static void showError(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Kesalahan", JOptionPane.ERROR_MESSAGE);
    }

    public static void showInfo(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Informasi", JOptionPane.INFORMATION_MESSAGE);
    }

    public static boolean confirm(Component parent, String message, String title) {
        return JOptionPane.showConfirmDialog(parent, message, title,
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE) == JOptionPane.YES_OPTION;
    }
}
