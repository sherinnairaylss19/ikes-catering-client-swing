package view;

import java.awt.*;
import javax.swing.*;

import model.Pesanan;
import net.miginfocom.swing.MigLayout;

public class PembayaranFrame extends JFrame {

    public final JComboBox<Pesanan> pesananCombo = new JComboBox<>();
    public final JLabel kodeLabel = new JLabel("-");
    public final JLabel pelangganLabel = new JLabel("-");
    public final JLabel statusLabel = new JLabel("-");
    public final JLabel totalLabel = new JLabel("Rp 0");
    public final JTextField dibayarField = new JTextField("0");
    public final JLabel kembalianLabel = new JLabel("Rp 0");
    public final JButton hitungButton = new JButton("Hitung Kembalian");
    public final JButton strukButton = new JButton("Lihat Struk");
    public final JProgressBar progressBar = new JProgressBar();

    public PembayaranFrame() {
        hitungButton.setBackground(UIManager.getColor("Button.default.background"));
        hitungButton.setForeground(UIManager.getColor("Button.default.foreground"));
        setTitle("Ike's Catering - Pembayaran");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new MigLayout("fill, wrap, insets 24", "[grow,fill]", "[][]12[grow]10[]"));

        JLabel judul = new JLabel("Pembayaran Pesanan");
        judul.setFont(judul.getFont().deriveFont(Font.BOLD, 22f));
        add(judul);
        add(new JLabel("Pilih pesanan, periksa total pembayaran, lalu hitung kembalian."));

        JPanel form = new JPanel(new MigLayout("fillx, wrap 2, insets 20", "[]40[grow,fill]", "[]12[]"));
        form.setBorder(BorderFactory.createLineBorder(new Color(0xF0D9D0)));
        totalLabel.setFont(totalLabel.getFont().deriveFont(Font.BOLD, 18f));
        totalLabel.setForeground(new Color(0xC62828));
        kembalianLabel.setFont(totalLabel.getFont());
        kembalianLabel.setForeground(new Color(0xE65100));
        baris(form, "Pilih Pesanan", pesananCombo);
        baris(form, "Kode Pesanan", kodeLabel);
        baris(form, "Pelanggan", pelangganLabel);
        baris(form, "Status", statusLabel);
        baris(form, "Total Bayar", totalLabel);
        baris(form, "Jumlah Dibayar", dibayarField);
        baris(form, "Kembalian", kembalianLabel);
        add(form, "grow");

        JPanel bawah = new JPanel(new MigLayout("fillx, insets 0", "[grow,fill][][]"));
        bawah.add(progressBar);
        bawah.add(hitungButton);
        bawah.add(strukButton);
        add(bawah);

        setMinimumSize(new Dimension(700, 520));
        setLocationRelativeTo(null);
    }

    private void baris(JPanel p, String teks, JComponent c) {
        p.add(new JLabel(teks));
        p.add(c);
    }
}
