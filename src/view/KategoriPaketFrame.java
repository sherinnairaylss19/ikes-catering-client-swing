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

import model.KategoriPaket;
import net.miginfocom.swing.MigLayout;
import ui.ComponentStyler;
import view.tablemodel.KategoriPaketTableModel;

/**
 * Tampilan Kategori Paket. Layout responsif: MigLayout "fill" dengan tabel {@code grow, push}
 * di dalam JScrollPane, field pencarian ikut melebar, dan status bar menempel di bawah.
 */
public class KategoriPaketFrame extends JFrame {

    private final JTextField searchField = new JTextField(24);
    private final JButton addButton = new JButton("Tambah Kategori");
    private final JButton editButton = new JButton("Ubah");
    private final JButton refreshButton = new JButton("Refresh");
    private final JButton deleteButton = new JButton("Hapus");
    private final JLabel totalRecordsLabel = new JLabel("0 Kategori");

    private final JTable kategoriTable = new JTable();
    private final KategoriPaketTableModel kategoriTableModel = new KategoriPaketTableModel();
    private final JProgressBar progressBar = new JProgressBar();

    public KategoriPaketFrame() {
        initializeUI();
    }

    private void initializeUI() {
        setTitle("Ike's Catering POS - Kategori Paket");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        kategoriTable.setModel(kategoriTableModel);
        ComponentStyler.styleTable(kategoriTable);
        kategoriTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        ComponentStyler.setColumnWidths(kategoriTable, 50, 120, 220, 340, 100);

        progressBar.setStringPainted(true);
        progressBar.setString("Siap");
        ComponentStyler.stylePrimaryButton(addButton);

        JLabel titleLabel = new JLabel("Daftar Kategori Paket");
        ComponentStyler.styleTitle(titleLabel);

        setLayout(new MigLayout("fill, insets 16", "[grow,fill]", "[]10[]10[grow,fill]10[]"));
        add(titleLabel, "wrap");
        add(createToolbar(), "growx, wrap");
        add(new JScrollPane(kategoriTable), "grow, push, wrap");
        add(createStatusBar(), "growx");

        setSize(900, 560);
        setMinimumSize(new Dimension(720, 440));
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

    public void showKategori(List<KategoriPaket> list) {
        kategoriTableModel.setKategoriList(list);
        totalRecordsLabel.setText(list.size() + " Kategori");
    }

    /** Kategori pada baris terpilih, atau null bila belum ada yang dipilih. */
    public KategoriPaket getSelectedKategori() {
        int row = kategoriTable.getSelectedRow();
        return row >= 0 ? kategoriTableModel.getKategoriAt(kategoriTable.convertRowIndexToModel(row)) : null;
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

    public JTable getKategoriTable() {
        return kategoriTable;
    }

    public KategoriPaketTableModel getKategoriTableModel() {
        return kategoriTableModel;
    }

    public JProgressBar getProgressBar() {
        return progressBar;
    }

    public JLabel getTotalRecordsLabel() {
        return totalRecordsLabel;
    }
}
