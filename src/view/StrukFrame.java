package view;

import java.awt.*;
import javax.swing.*;

import model.Pesanan;
import net.miginfocom.swing.MigLayout;

public class StrukFrame extends JFrame {

    public final JComboBox<Pesanan> pesananCombo = new JComboBox<>();
    public final JLabel infoLabel = new JLabel(" ");
    public final JButton refreshButton = new JButton("Refresh Pesanan");
    public final JButton tampilkanButton = new JButton("Tampilkan Struk");

    public StrukFrame() {
        tampilkanButton.setBackground(UIManager.getColor("Button.default.background"));
        tampilkanButton.setForeground(UIManager.getColor("Button.default.foreground"));
        setTitle("Ike's Catering - Struk Pesanan");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new MigLayout("fillx, wrap, insets 28", "[grow,fill]", "[][]20[]20[]"));

        JLabel judul = new JLabel("Struk Pesanan");
        judul.setFont(judul.getFont().deriveFont(Font.BOLD, 22f));
        add(judul);
        add(new JLabel("Pilih transaksi untuk melihat detail dan mencetak struk."));

        JPanel kotak = new JPanel(new MigLayout("fillx, wrap, insets 20", "[grow,fill]"));
        kotak.setBorder(BorderFactory.createLineBorder(new Color(0xF0D9D0)));
        kotak.add(new JLabel("PESANAN"));
        kotak.add(pesananCombo);
        kotak.add(infoLabel);
        add(kotak);

        JPanel bawah = new JPanel(new MigLayout("insets 0, fillx", "[]push[][]"));
        bawah.add(new JLabel("Struk berisi pelanggan, item, total, pembayaran, dan status."));
        bawah.add(refreshButton);
        bawah.add(tampilkanButton);
        add(bawah);

        setMinimumSize(new Dimension(700, 400));
        setLocationRelativeTo(null);
    }
}
