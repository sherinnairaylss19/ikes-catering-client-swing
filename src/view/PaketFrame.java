package view;

import java.awt.Dimension;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

import model.Paket;
import net.miginfocom.swing.MigLayout;
import realtime.PaketRealtimeClient;
import ui.ComponentStyler;
import view.tablemodel.PaketTableModel;

/**
 * Tampilan Master Paket Catering.
 *
 * <p>Responsif: root memakai MigLayout "fill" dengan kolom {@code grow} dan baris tabel
 * {@code grow, push}, sehingga tabel (di dalam JScrollPane) selalu mengisi sisa ruang saat
 * frame di-resize, kolom pencarian ikut melebar, dan toolbar/status tetap menempel di
 * tepi atas/bawah. Ukuran minimum menjaga toolbar tidak terpotong.
 */
public class PaketFrame extends JFrame {

    private final JTextField searchField = new JTextField(24);
    private final JButton addButton = new JButton("Tambah Paket");
    private final JButton editButton = new JButton("Ubah");
    private final JButton refreshButton = new JButton("Refresh");
    private final JButton deleteButton = new JButton("Hapus");
    private final JLabel totalRecordsLabel = new JLabel("0 Paket");

    private final JTable paketTable = new JTable();
    private final PaketTableModel paketTableModel = new PaketTableModel();
    private final JProgressBar progressBar = new JProgressBar();

    private PaketRealtimeClient realtimeClient;
    private Timer realtimeRefreshTimer;

    public PaketFrame() {
        initializeUI();
    }

    /**
     * Mengaktifkan sinkronisasi realtime paket dengan debounce agar event beruntun
     * tidak memicu refresh tabel berkali-kali.
     */
    public void enableRealtimeUpdates(Runnable onRefreshRequested) {
        disableRealtimeUpdates();
        if (onRefreshRequested == null) {
            return;
        }

        realtimeRefreshTimer = new Timer(400, e -> {
            if (isDisplayable()) {
                onRefreshRequested.run();
            }
        });
        realtimeRefreshTimer.setRepeats(false);

        realtimeClient = new PaketRealtimeClient(message -> SwingUtilities.invokeLater(() -> {
            if (!isDisplayable() || realtimeRefreshTimer == null) {
                return;
            }
            if (realtimeRefreshTimer.isRunning()) {
                realtimeRefreshTimer.restart();
            } else {
                realtimeRefreshTimer.start();
            }
        }));
        realtimeClient.connect();
    }

    public void disableRealtimeUpdates() {
        if (realtimeRefreshTimer != null) {
            realtimeRefreshTimer.stop();
            realtimeRefreshTimer = null;
        }
        if (realtimeClient != null) {
            realtimeClient.close();
            realtimeClient = null;
        }
    }

    @Override
    public void dispose() {
        disableRealtimeUpdates();
        super.dispose();
    }

    private void initializeUI() {
        setTitle("Ike's Catering POS - Manajemen Paket");
        // DISPOSE (bukan EXIT): menutup jendela ini tidak boleh mematikan seluruh aplikasi.
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        paketTable.setModel(paketTableModel);
        ComponentStyler.styleTable(paketTable);
        paketTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        ComponentStyler.setColumnWidths(paketTable, 50, 110, 240, 150, 120, 90, 120);
        ComponentStyler.styleCurrencyColumn(paketTable, 4);

        progressBar.setStringPainted(true);
        progressBar.setString("Siap");
        ComponentStyler.stylePrimaryButton(addButton);

        JLabel titleLabel = new JLabel("Daftar Paket Catering");
        ComponentStyler.styleTitle(titleLabel);

        setLayout(new MigLayout("fill, insets 16", "[grow,fill]", "[]10[]10[grow,fill]10[]"));
        add(titleLabel, "wrap");
        add(createToolbar(), "growx, wrap");
        add(new JScrollPane(paketTable), "grow, push, wrap");
        add(createStatusBar(), "growx");

        setSize(1000, 620);
        setMinimumSize(new Dimension(760, 460));
        setLocationRelativeTo(null);
    }

    private JPanel createToolbar() {
        JPanel panel = new JPanel(new MigLayout("insets 0, fillx", "[][grow,fill]16[][][][]", "[]"));
        panel.setOpaque(false);
        panel.add(new JLabel("Cari:"));
        panel.add(searchField, "growx, wmin 120");
        panel.add(deleteButton);
        panel.add(editButton);
        panel.add(refreshButton);
        panel.add(addButton);
        return panel;
    }

    private JPanel createStatusBar() {
        JPanel panel = new JPanel(new MigLayout("insets 0, fillx", "[grow,fill]12[]", "[]"));
        panel.setOpaque(false);
        panel.add(progressBar, "growx, h 20!");
        panel.add(totalRecordsLabel);
        return panel;
    }

    // ---- dipanggil controller ----

    public void showPaket(List<Paket> list) {
        paketTableModel.setPaketList(list);
        totalRecordsLabel.setText(list.size() + " Paket");
    }

    /** Paket pada baris terpilih, atau null bila belum ada yang dipilih. */
    public Paket getSelectedPaket() {
        int row = paketTable.getSelectedRow();
        return row >= 0 ? paketTableModel.getPaketAt(paketTable.convertRowIndexToModel(row)) : null;
    }

    /** Mengatur progress bar dan mengunci tombol selama request jaringan berjalan. */
    public void setBusy(boolean busy, String message) {
        progressBar.setIndeterminate(busy);
        progressBar.setString(message);
        addButton.setEnabled(!busy);
        editButton.setEnabled(!busy);
        deleteButton.setEnabled(!busy);
        refreshButton.setEnabled(!busy);
    }

    public void showInfo(String message) {
        JOptionPane.showMessageDialog(this, message, "Informasi", JOptionPane.INFORMATION_MESSAGE);
    }

    public void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Terjadi kesalahan", JOptionPane.ERROR_MESSAGE);
    }

    public boolean confirm(String message) {
        return JOptionPane.showConfirmDialog(this, message, "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE) == JOptionPane.YES_OPTION;
    }

    public JTextField getSearchField() {
        return searchField;
    }

    public JButton getAddButton() {
        return addButton;
    }

    public JButton getEditButton() {
        return editButton;
    }

    public JButton getRefreshButton() {
        return refreshButton;
    }

    public JButton getDeleteButton() {
        return deleteButton;
    }

    public JTable getPaketTable() {
        return paketTable;
    }

    public PaketTableModel getPaketTableModel() {
        return paketTableModel;
    }

    public JProgressBar getProgressBar() {
        return progressBar;
    }

    public JLabel getTotalRecordsLabel() {
        return totalRecordsLabel;
    }
}