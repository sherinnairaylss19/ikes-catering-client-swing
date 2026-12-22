package view;

import java.awt.Dimension;
import java.awt.Font;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.UIManager;

import model.MetodePembayaran;
import model.Paket;
import model.Pelanggan;
import net.miginfocom.swing.MigLayout;
import view.tablemodel.PesananDetailTableModel;

public class KasirFrame extends JFrame {

    private final JComboBox<Pelanggan> pelangganCombo = new JComboBox<>();
    private final JComboBox<MetodePembayaran> metodeCombo = new JComboBox<>();
    private final JTextField tanggalAcaraField = new JTextField(12);

    private final JComboBox<Paket> paketCombo = new JComboBox<>();
    private final JTextField porsiField = new JTextField("1", 6);
    private final JButton tambahItemButton = new JButton("Tambah Paket");
    private final JButton hapusItemButton = new JButton("Hapus Baris");

    private final JTable detailTable = new JTable();
    private final PesananDetailTableModel detailTableModel = new PesananDetailTableModel();

    private final JLabel totalPorsiLabel = new JLabel("Total porsi: 0");
    private final JLabel subtotalLabel = new JLabel("Subtotal: Rp 0");
    private final JLabel promoLabel = new JLabel("Promo: -");
    private final JLabel diskonLabel = new JLabel("Diskon: Rp 0");
    private final JLabel totalBayarLabel = new JLabel("Total bayar: Rp 0");
    private final JTextField jumlahBayarField = new JTextField("0", 12);
    private final JLabel kembalianLabel = new JLabel("Kembalian: Rp 0");

    private final JButton simpanButton = new JButton("Simpan Pesanan");
    private final JButton resetButton = new JButton("Reset");
    private final JProgressBar progressBar = new JProgressBar();

    public KasirFrame() {
        initializeUI();
    }

    private void initializeUI() {
        setTitle("Ike's Catering POS - Kasir / Pemesanan");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new MigLayout("fill, insets 20", "[grow]", "[]10[]10[grow]10[]10[]"));

        detailTable.setModel(detailTableModel);
        progressBar.setStringPainted(true);

        JLabel title = new JLabel("Pesanan Baru");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 18f));
        add(title, "wrap");

        // Data pesanan
        add(createHeaderPanel(), "growx, wrap");

        // Detail
        add(new JScrollPane(detailTable), "grow, wrap");

        // Ringkasan
        add(createSummaryPanel(), "growx, wrap");
        add(progressBar, "growx, h 20!");

        pack();
        setMinimumSize(new Dimension(950, 650));
        setLocationRelativeTo(null);
    }

    private javax.swing.JPanel createHeaderPanel() {
        javax.swing.JPanel p = new javax.swing.JPanel(new MigLayout("insets 0", "[]8[grow]15[]8[grow]15[]8[]"));
        p.add(new JLabel("Pelanggan:"));
        p.add(pelangganCombo, "growx");
        p.add(new JLabel("Metode:"));
        p.add(metodeCombo, "growx");
        p.add(new JLabel("Tgl Acara (YYYY-MM-DD):"));
        p.add(Kalender.dengan(tanggalAcaraField), "wrap");

        p.add(new JLabel("Paket:"));
        p.add(paketCombo, "growx");
        p.add(new JLabel("Porsi:"));
        p.add(porsiField, "split 3");
        tambahItemButton.setBackground(UIManager.getColor("Button.default.background"));
        tambahItemButton.setForeground(UIManager.getColor("Button.default.foreground"));
        tambahItemButton.setFont(tambahItemButton.getFont().deriveFont(Font.BOLD));
        p.add(tambahItemButton);
        p.add(hapusItemButton);
        return p;
    }

    private javax.swing.JPanel createSummaryPanel() {
        javax.swing.JPanel p = new javax.swing.JPanel(new MigLayout("insets 0, fillx", "[grow]push[]"));
        javax.swing.JPanel kiri = new javax.swing.JPanel(new MigLayout("insets 0, wrap 1"));
        kiri.add(totalPorsiLabel);
        kiri.add(subtotalLabel);
        kiri.add(promoLabel);
        kiri.add(diskonLabel);
        totalBayarLabel.setFont(totalBayarLabel.getFont().deriveFont(Font.BOLD, 16f));
        kiri.add(totalBayarLabel);

        javax.swing.JPanel kanan = new javax.swing.JPanel(new MigLayout("insets 0, wrap 2", "[]8[]"));
        kanan.add(new JLabel("Jumlah bayar:"));
        kanan.add(jumlahBayarField);
        kanan.add(kembalianLabel, "span 2");
        simpanButton.setBackground(UIManager.getColor("Button.default.background"));
        simpanButton.setForeground(UIManager.getColor("Button.default.foreground"));
        simpanButton.setFont(simpanButton.getFont().deriveFont(Font.BOLD));
        kanan.add(resetButton, "span 2, split 2, right");
        kanan.add(simpanButton);

        p.add(kiri, "top");
        p.add(kanan, "top");
        return p;
    }

    public void setPelangganList(List<Pelanggan> list) {
        pelangganCombo.removeAllItems();
        for (Pelanggan x : list) {
            pelangganCombo.addItem(x);
        }
    }

    public void setMetodeList(List<MetodePembayaran> list) {
        metodeCombo.removeAllItems();
        for (MetodePembayaran x : list) {
            metodeCombo.addItem(x);
        }
    }

    public void setPaketList(List<Paket> list) {
        paketCombo.removeAllItems();
        for (Paket x : list) {
            paketCombo.addItem(x);
        }
    }

    public JComboBox<Pelanggan> getPelangganCombo() {
        return pelangganCombo;
    }

    public JComboBox<MetodePembayaran> getMetodeCombo() {
        return metodeCombo;
    }

    public JTextField getTanggalAcaraField() {
        return tanggalAcaraField;
    }

    public JComboBox<Paket> getPaketCombo() {
        return paketCombo;
    }

    public JTextField getPorsiField() {
        return porsiField;
    }

    public JButton getTambahItemButton() {
        return tambahItemButton;
    }

    public JButton getHapusItemButton() {
        return hapusItemButton;
    }

    public JTable getDetailTable() {
        return detailTable;
    }

    public PesananDetailTableModel getDetailTableModel() {
        return detailTableModel;
    }

    public JLabel getTotalPorsiLabel() {
        return totalPorsiLabel;
    }

    public JLabel getSubtotalLabel() {
        return subtotalLabel;
    }

    public JLabel getPromoLabel() {
        return promoLabel;
    }

    public JLabel getDiskonLabel() {
        return diskonLabel;
    }

    public JLabel getTotalBayarLabel() {
        return totalBayarLabel;
    }

    public JTextField getJumlahBayarField() {
        return jumlahBayarField;
    }

    public JLabel getKembalianLabel() {
        return kembalianLabel;
    }

    public JButton getSimpanButton() {
        return simpanButton;
    }

    public JButton getResetButton() {
        return resetButton;
    }

    public JProgressBar getProgressBar() {
        return progressBar;
    }
}