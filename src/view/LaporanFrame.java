package view;

import java.awt.Dimension;
import java.awt.Font;
import java.math.BigDecimal;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingWorker;
import javax.swing.UIManager;

import api.LaporanApiClient;
import model.LaporanItem;
import net.miginfocom.swing.MigLayout;
import view.tablemodel.LaporanTableModel;

public class LaporanFrame extends JFrame {

    private final JComboBox<String> jenisLaporanCombo = new JComboBox<>(
            new String[] { "Harian", "Periode", "Per Paket" });
    private final JTextField dariTanggalField = new JTextField("2026-12-01", 12);
    private final JTextField sampaiTanggalField = new JTextField("2026-12-05", 12);
    private final JButton tampilkanButton = new JButton("Tampilkan Laporan");

    private final JTable laporanTable = new JTable();
    private final LaporanTableModel tableModel = new LaporanTableModel();
    private final JLabel ringkasanLabel = new JLabel("Total Pendapatan: Rp 0");

    private final LaporanApiClient laporanApiClient = new LaporanApiClient();

    public LaporanFrame() {
        initializeUI();
    }

    private void initializeUI() {
        setTitle("Ike's Catering POS - Laporan");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new MigLayout("fill, insets 20", "[grow]", "[]12[]12[grow]10[]"));

        laporanTable.setModel(tableModel);

        JLabel titleLabel = new JLabel("Laporan Penjualan & Paket");
        titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD, 18f));

        JPanel filterPanel = new JPanel(new MigLayout("fillx", "[]8[]15[]8[]15[]8[]15[]", "[]"));
        filterPanel.add(new JLabel("Jenis:"));
        filterPanel.add(jenisLaporanCombo, "");
        filterPanel.add(new JLabel("Dari (YYYY-MM-DD):"));
        filterPanel.add(dariTanggalField, "");
        filterPanel.add(new JLabel("Sampai:"));
        filterPanel.add(sampaiTanggalField, "");

        tampilkanButton.setBackground(UIManager.getColor("Button.default.background"));
        tampilkanButton.setForeground(UIManager.getColor("Button.default.foreground"));
        tampilkanButton.setFont(tampilkanButton.getFont().deriveFont(Font.BOLD));
        tampilkanButton.addActionListener(e -> muatLaporan());
        filterPanel.add(tampilkanButton, "right");

        ringkasanLabel.setFont(ringkasanLabel.getFont().deriveFont(Font.BOLD));

        add(titleLabel, "wrap");
        add(filterPanel, "growx, wrap");
        add(new JScrollPane(laporanTable), "grow, wrap");
        add(ringkasanLabel, "right");

        pack();
        setMinimumSize(new Dimension(920, 560));
        setLocationRelativeTo(null);
    }

    private void muatLaporan() {
        String jenis = (String) jenisLaporanCombo.getSelectedItem();
        String dari = dariTanggalField.getText().trim();
        String sampai = sampaiTanggalField.getText().trim();

        tampilkanButton.setEnabled(false);
        SwingWorker<List<LaporanItem>, Void> worker = new SwingWorker<>() {
            @Override
            protected List<LaporanItem> doInBackground() throws Exception {
                return laporanApiClient.fetchLaporan(jenis, dari, sampai);
            }

            @Override
            protected void done() {
                tampilkanButton.setEnabled(true);
                try {
                    List<LaporanItem> data = get();
                    tableModel.setItems(data);
                    BigDecimal total = BigDecimal.ZERO;
                    for (LaporanItem item : data) {
                        if (item.getTotalPendapatan() != null) {
                            total = total.add(item.getTotalPendapatan());
                        }
                    }
                    ringkasanLabel.setText("Total Pendapatan: Rp " + total.toPlainString());
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(LaporanFrame.this,
                            "Gagal memuat laporan: " + ex.getMessage(),
                            "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        worker.execute();
    }
}