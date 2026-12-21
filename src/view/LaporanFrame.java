package view;

import java.awt.Dimension;
import java.io.File;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingWorker;
import javax.swing.filechooser.FileNameExtensionFilter;

import api.LaporanApiClient;
import model.LaporanItem;
import net.miginfocom.swing.MigLayout;
import ui.ComponentStyler;
import view.tablemodel.LaporanTableModel;

/**
 * Tampilan Laporan Penjualan & Paket.
 *
 * <p>Responsif: tabel berada di JScrollPane dengan constraint {@code grow, push} sehingga
 * mengisi seluruh ruang tersisa saat frame di-resize; filter di atas dan ringkasan/tombol
 * export di bawah tetap menempel di tepinya. Pemuatan data dan penyimpanan file dilakukan di
 * SwingWorker (UI tidak freeze); progress bar menyala dan tombol dikunci selama proses.
 */
public class LaporanFrame extends JFrame {

    private static final String[] JENIS_LAPORAN = { "Harian", "Periode", "Per Paket" };

    private final JComboBox<String> jenisLaporanCombo = new JComboBox<>(JENIS_LAPORAN);
    private final JTextField dariTanggalField = new JTextField(LocalDate.now().withDayOfMonth(1).toString(), 10);
    private final JTextField sampaiTanggalField = new JTextField(LocalDate.now().toString(), 10);
    private final JButton tampilkanButton = new JButton("Tampilkan Laporan");
    private final JButton exportCsvButton = new JButton("Export CSV");
    private final JButton exportTxtButton = new JButton("Export TXT");

    private final JTable laporanTable = new JTable();
    private final LaporanTableModel tableModel = new LaporanTableModel();
    private final JLabel ringkasanLabel = new JLabel("Total Pendapatan: Rp 0");
    private final JProgressBar progressBar = new JProgressBar();

    private final LaporanApiClient laporanApiClient = new LaporanApiClient();

    /** Parameter laporan yang datanya sedang tampil (dipakai sebagai judul file hasil export). */
    private String tampilJenis;
    private String tampilDari;
    private String tampilSampai;
    private boolean busy;

    public LaporanFrame() {
        initializeUI();
    }

    private void initializeUI() {
        setTitle("Ike's Catering POS - Laporan");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        laporanTable.setModel(tableModel);
        ComponentStyler.styleTable(laporanTable);
        ComponentStyler.setColumnWidths(laporanTable, 380, 130, 110, 160);
        ComponentStyler.styleCurrencyColumn(laporanTable, 3);

        progressBar.setStringPainted(true);
        progressBar.setString("Pilih jenis dan periode, lalu klik Tampilkan Laporan");

        JLabel titleLabel = new JLabel("Laporan Penjualan & Paket");
        ComponentStyler.styleTitle(titleLabel);

        ComponentStyler.stylePrimaryButton(tampilkanButton);
        tampilkanButton.addActionListener(e -> muatLaporan());
        exportCsvButton.addActionListener(e -> exportLaporan(LaporanExporter.Format.CSV));
        exportTxtButton.addActionListener(e -> exportLaporan(LaporanExporter.Format.TXT));
        exportCsvButton.setEnabled(false);
        exportTxtButton.setEnabled(false);
        ringkasanLabel.setFont(ringkasanLabel.getFont().deriveFont(java.awt.Font.BOLD));

        setLayout(new MigLayout("fill, insets 16", "[grow,fill]", "[]10[]10[grow,fill]10[]8[]"));
        add(titleLabel, "wrap");
        add(createFilterPanel(), "growx, wrap");
        add(new JScrollPane(laporanTable), "grow, push, wrap");
        add(progressBar, "growx, h 20!, wrap");
        add(createFooterPanel(), "growx");

        setSize(980, 620);
        setMinimumSize(new Dimension(820, 480));
        setLocationRelativeTo(null);
    }

    private JPanel createFilterPanel() {
        JPanel panel = new JPanel(new MigLayout("insets 0, fillx", "[]6[]18[]6[]18[]6[]18[]", "[]"));
        panel.setOpaque(false);
        panel.add(new JLabel("Jenis:"));
        panel.add(jenisLaporanCombo);
        panel.add(new JLabel("Dari (YYYY-MM-DD):"));
        panel.add(dariTanggalField, "wmin 100");
        panel.add(new JLabel("Sampai:"));
        panel.add(sampaiTanggalField, "wmin 100");
        panel.add(tampilkanButton);
        return panel;
    }

    private JPanel createFooterPanel() {
        JPanel panel = new JPanel(new MigLayout("insets 0, fillx", "[grow,fill]12[][]", "[]"));
        panel.setOpaque(false);
        panel.add(ringkasanLabel);
        panel.add(exportCsvButton);
        panel.add(exportTxtButton);
        return panel;
    }

    // ------------------------------------------------------------------ muat data

    private void muatLaporan() {
        if (busy) {
            return;
        }
        String jenis = (String) jenisLaporanCombo.getSelectedItem();
        LocalDate dari;
        LocalDate sampai;
        try {
            dari = parseTanggal(dariTanggalField, "Dari");
            sampai = parseTanggal(sampaiTanggalField, "Sampai");
        } catch (IllegalArgumentException ex) {
            peringatan(ex.getMessage());
            return;
        }
        if (dari.isAfter(sampai)) {
            peringatan("Tanggal \"Dari\" tidak boleh setelah tanggal \"Sampai\".");
            return;
        }

        setBusy(true, "Memuat laporan " + jenis + "...");
        new SwingWorker<List<LaporanItem>, Void>() {
            @Override
            protected List<LaporanItem> doInBackground() throws Exception {
                return laporanApiClient.fetchLaporan(jenis, dari.toString(), sampai.toString());
            }

            @Override
            protected void done() {
                try {
                    List<LaporanItem> data = get();
                    tableModel.setItems(data);
                    tampilJenis = jenis;
                    tampilDari = dari.toString();
                    tampilSampai = sampai.toString();
                    ringkasanLabel.setText("Total Pendapatan: " + ComponentStyler.formatRupiah(hitungTotal(data)));
                    setBusy(false, data.size() + " baris laporan dimuat");
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    setBusy(false, "Pemuatan dibatalkan");
                } catch (ExecutionException ex) {
                    setBusy(false, "Gagal memuat laporan");
                    JOptionPane.showMessageDialog(LaporanFrame.this,
                            "Gagal memuat laporan:\n" + pesan(ex),
                            "Terjadi kesalahan", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    private LocalDate parseTanggal(JTextField field, String label) {
        try {
            return LocalDate.parse(field.getText().trim());
        } catch (DateTimeParseException ex) {
            field.requestFocusInWindow();
            throw new IllegalArgumentException("Tanggal \"" + label
                    + "\" tidak valid. Gunakan format YYYY-MM-DD, misalnya 2026-12-01.");
        }
    }

    private static BigDecimal hitungTotal(List<LaporanItem> data) {
        BigDecimal total = BigDecimal.ZERO;
        for (LaporanItem item : data) {
            if (item.getTotalPendapatan() != null) {
                total = total.add(item.getTotalPendapatan());
            }
        }
        return total;
    }

    // ------------------------------------------------------------------ export

    /** Menyimpan data yang sedang tampil di tabel menjadi file CSV atau TXT. */
    private void exportLaporan(LaporanExporter.Format format) {
        if (busy) {
            return;
        }
        List<LaporanItem> items = new ArrayList<>(tableModel.getItems());
        if (items.isEmpty() || tampilJenis == null) {
            peringatan("Belum ada data laporan. Klik \"Tampilkan Laporan\" terlebih dahulu.");
            return;
        }
        final String jenis = tampilJenis;
        final String dari = tampilDari;
        final String sampai = tampilSampai;

        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Simpan laporan sebagai " + format.extension().toUpperCase());
        chooser.setAcceptAllFileFilterUsed(false);
        chooser.setFileFilter(new FileNameExtensionFilter(format.description(), format.extension()));
        chooser.setSelectedFile(new File(LaporanExporter.defaultFileName(jenis, dari, sampai, format)));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        Path target = tambahkanEkstensi(chooser.getSelectedFile().toPath(), format);
        if (Files.exists(target)) {
            int pilihan = JOptionPane.showConfirmDialog(this,
                    "File \"" + target.getFileName() + "\" sudah ada. Timpa file tersebut?",
                    "Konfirmasi", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (pilihan != JOptionPane.YES_OPTION) {
                return;
            }
        }

        setBusy(true, "Menyimpan laporan " + format.extension().toUpperCase() + "...");
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                LaporanExporter.write(target, format, jenis, dari, sampai, items, LocalDateTime.now());
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    setBusy(false, "Laporan tersimpan: " + target.getFileName());
                    JOptionPane.showMessageDialog(LaporanFrame.this,
                            "Laporan berhasil disimpan ke:\n" + target.toAbsolutePath(),
                            "Export Berhasil", JOptionPane.INFORMATION_MESSAGE);
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    setBusy(false, "Penyimpanan dibatalkan");
                } catch (ExecutionException ex) {
                    setBusy(false, "Gagal menyimpan laporan");
                    JOptionPane.showMessageDialog(LaporanFrame.this,
                            "Gagal menyimpan file laporan:\n" + pesan(ex),
                            "Terjadi kesalahan", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    private static Path tambahkanEkstensi(Path path, LaporanExporter.Format format) {
        String nama = path.getFileName().toString();
        if (nama.toLowerCase().endsWith("." + format.extension())) {
            return path;
        }
        return path.resolveSibling(nama + "." + format.extension());
    }

    // ------------------------------------------------------------------ util UI

    /** Mengunci kontrol dan menyalakan progress bar selama proses di background berjalan. */
    private void setBusy(boolean value, String message) {
        busy = value;
        progressBar.setIndeterminate(value);
        progressBar.setString(message);
        boolean punyaData = tableModel.getRowCount() > 0;
        tampilkanButton.setEnabled(!value);
        exportCsvButton.setEnabled(!value && punyaData);
        exportTxtButton.setEnabled(!value && punyaData);
        for (JComponent c : new JComponent[] { jenisLaporanCombo, dariTanggalField, sampaiTanggalField }) {
            c.setEnabled(!value);
        }
    }

    private void peringatan(String message) {
        JOptionPane.showMessageDialog(this, message, "Perhatian", JOptionPane.WARNING_MESSAGE);
    }

    private static String pesan(ExecutionException ex) {
        Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
        return cause.getMessage() != null ? cause.getMessage() : cause.toString();
    }
}
