package view;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

import javax.swing.BorderFactory;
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
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import controller.PenggunaController;
import model.Pengguna;
import view.tablemodel.PenggunaTableModel;

/**
 * Tampilan modul Manajemen Pengguna.
 * Layout memakai BorderLayout + JScrollPane sehingga menyesuaikan ukuran frame (responsif).
 */
public class PenggunaFrame extends JFrame {
    private final JTextField txtCari = new JTextField(24);
    private final JButton btnTambah = new JButton("Tambah Pengguna");
    private final JButton btnUbah = new JButton("Ubah");
    private final JButton btnHapus = new JButton("Hapus");
    private final JButton btnRefresh = new JButton("Refresh");

    private final PenggunaTableModel tableModel = new PenggunaTableModel();
    private final JTable table = new JTable(tableModel);

    private final JLabel lblStatus = new JLabel("Siap");
    private final JLabel lblJumlah = new JLabel("0 Pengguna");
    private final JProgressBar progress = new JProgressBar();

    private final PenggunaController controller;

    public PenggunaFrame() {
        super("Ike's Catering POS - Manajemen Pengguna");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(900, 560);
        setMinimumSize(new Dimension(640, 360));
        setLocationRelativeTo(null);

        buildUi();
        controller = new PenggunaController(this);
        wireEvents();
        controller.load();
    }

    private void buildUi() {
        // Bagian atas: pencarian di kiri, tombol di kanan
        JPanel kiri = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        kiri.add(new JLabel("Cari:"));
        kiri.add(txtCari);

        JPanel kanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        kanan.add(btnHapus);
        kanan.add(btnUbah);
        kanan.add(btnRefresh);
        kanan.add(btnTambah);

        JPanel atas = new JPanel(new BorderLayout());
        atas.setBorder(BorderFactory.createEmptyBorder(12, 12, 8, 12));
        atas.add(new JLabel("Daftar Pengguna Aplikasi"), BorderLayout.NORTH);
        JPanel baris = new JPanel(new BorderLayout());
        baris.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));
        baris.add(kiri, BorderLayout.WEST);
        baris.add(kanan, BorderLayout.EAST);
        atas.add(baris, BorderLayout.CENTER);

        // Bagian tengah: tabel (mengisi sisa ruang)
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(24);
        table.getTableHeader().setReorderingAllowed(false);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));

        // Bagian bawah: status dan jumlah data
        progress.setIndeterminate(true);
        progress.setVisible(false);
        progress.setPreferredSize(new Dimension(120, 12));
        JPanel kiriBawah = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        kiriBawah.add(lblStatus);
        kiriBawah.add(progress);
        JPanel bawah = new JPanel(new BorderLayout());
        bawah.setBorder(BorderFactory.createEmptyBorder(8, 12, 10, 12));
        bawah.add(kiriBawah, BorderLayout.WEST);
        bawah.add(lblJumlah, BorderLayout.EAST);

        setLayout(new BorderLayout());
        add(atas, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
        add(bawah, BorderLayout.SOUTH);
    }

    private void wireEvents() {
        btnTambah.addActionListener(e -> controller.tambah());
        btnUbah.addActionListener(e -> controller.ubah());
        btnHapus.addActionListener(e -> controller.hapus());
        btnRefresh.addActionListener(e -> controller.load());

        txtCari.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                controller.cari();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                controller.cari();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                controller.cari();
            }
        });

        // Klik dua kali pada baris untuk mengubah
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && table.getSelectedRow() >= 0) {
                    controller.ubah();
                }
            }
        });
    }

    // ---- method yang dipanggil controller ----

    public void showData(List<Pengguna> data) {
        tableModel.setData(data);
        lblJumlah.setText(data.size() + " Pengguna");
    }

    public String getKeyword() {
        return txtCari.getText().trim();
    }

    /** Pengguna pada baris terpilih, atau null bila belum ada yang dipilih. */
    public Pengguna getSelected() {
        int row = table.getSelectedRow();
        return row >= 0 ? tableModel.getPengguna(table.convertRowIndexToModel(row)) : null;
    }

    public void setBusy(boolean busy, String message) {
        progress.setVisible(busy);
        lblStatus.setText(message);
        btnTambah.setEnabled(!busy);
        btnUbah.setEnabled(!busy);
        btnHapus.setEnabled(!busy);
        btnRefresh.setEnabled(!busy);
    }

    public void showInfo(String message) {
        JOptionPane.showMessageDialog(this, message, "Informasi", JOptionPane.INFORMATION_MESSAGE);
    }

    public void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Terjadi kesalahan", JOptionPane.ERROR_MESSAGE);
    }

    public boolean confirm(String message) {
        return JOptionPane.showConfirmDialog(this, message, "Konfirmasi",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE) == JOptionPane.YES_OPTION;
    }
}
