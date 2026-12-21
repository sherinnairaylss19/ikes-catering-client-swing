package ui;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableColumn;

/** Small reusable Swing styling helpers for screens and data tables. */
public final class ComponentStyler {
    private static final Locale LOCALE_ID = Locale.forLanguageTag("id-ID");

    private ComponentStyler() {
    }

    public static void styleTable(JTable table) {
        table.setFillsViewportHeight(true);
        table.setRowHeight(36);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        table.setForeground(ThemeManager.TEXT);
        table.setBackground(ThemeManager.SURFACE);
        table.setSelectionBackground(ThemeManager.SOFT_RED);
        table.setSelectionForeground(ThemeManager.TEXT);
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setGridColor(ThemeManager.BORDER);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setAutoCreateRowSorter(false);
        JTableHeader header = table.getTableHeader();
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(0, 39));
        header.setFont(new Font("Segoe UI", Font.BOLD, 11));
        header.setForeground(ThemeManager.PRIMARY_DARK);
        header.setBackground(ThemeManager.SOFT_ORANGE);
    }

    /** Tombol aksi utama (merah, teks putih, tebal). */
    public static void stylePrimaryButton(JButton button) {
        button.setBackground(ThemeManager.PRIMARY);
        button.setForeground(Color.WHITE);
        button.setFont(button.getFont().deriveFont(Font.BOLD));
    }

    /** Judul halaman/frame. */
    public static void styleTitle(JLabel label) {
        label.setFont(label.getFont().deriveFont(Font.BOLD, 18f));
        label.setForeground(ThemeManager.PRIMARY_DARK);
    }

    /**
     * Mengatur lebar preferensi kolom. Dengan mode auto-resize bawaan JTable, kolom
     * akan ikut melebar/menyempit secara proporsional saat frame di-resize.
     */
    public static void setColumnWidths(JTable table, int... widths) {
        for (int i = 0; i < widths.length && i < table.getColumnModel().getColumnCount(); i++) {
            TableColumn column = table.getColumnModel().getColumn(i);
            column.setPreferredWidth(widths[i]);
        }
    }

    /** Menampilkan kolom angka sebagai rupiah (rata kanan), misalnya "Rp 15.000". */
    public static void styleCurrencyColumn(JTable table, int columnIndex) {
        table.getColumnModel().getColumn(columnIndex).setCellRenderer(new CurrencyRenderer());
    }

    /** Format rupiah gaya Indonesia: pemisah ribuan titik, desimal koma (maks. 2 digit). */
    public static String formatRupiah(Number value) {
        if (value == null) {
            return "Rp 0";
        }
        NumberFormat format = NumberFormat.getNumberInstance(LOCALE_ID);
        format.setMinimumFractionDigits(0);
        format.setMaximumFractionDigits(2);
        return "Rp " + format.format(new BigDecimal(value.toString()));
    }

    private static final class CurrencyRenderer extends DefaultTableCellRenderer {
        CurrencyRenderer() {
            setHorizontalAlignment(RIGHT);
        }

        @Override
        protected void setValue(Object value) {
            if (value instanceof Number number) {
                setText(formatRupiah(number));
            } else {
                setText(value == null ? "" : value.toString());
            }
        }
    }
}
