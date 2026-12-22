package view;

import java.awt.*;
import javax.swing.*;

import net.miginfocom.swing.MigLayout;
import view.tablemodel.PesananTableModel;

public class StatusPesananFrame extends JFrame {

    public final JComboBox<String> filterCombo = new JComboBox<>(
            new String[] { "SEMUA", "MENUNGGU", "DIPROSES", "DIKIRIM", "SELESAI", "DIBATALKAN" });
    public final JButton refreshButton = new JButton("Refresh");
    public final JLabel jumlahLabel = new JLabel("0 pesanan");
    public final PesananTableModel tableModel = new PesananTableModel();

    public StatusPesananFrame() {
        setTitle("Ike's Catering - Status Pesanan");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new MigLayout("fill, wrap, insets 20", "[grow,fill]", "[][]10[]10[grow,fill]10[]"));

        JLabel judul = new JLabel("Status Pesanan");
        judul.setFont(judul.getFont().deriveFont(Font.BOLD, 20f));
        add(judul);
        add(new JLabel("Pantau perkembangan pesanan dari menunggu sampai selesai."));

        JPanel atas = new JPanel(new MigLayout("insets 0, fillx", "[][][]push[]"));
        atas.add(new JLabel("Filter Status:"));
        atas.add(filterCombo);
        atas.add(refreshButton);
        atas.add(jumlahLabel);
        add(atas);
        add(new JScrollPane(new JTable(tableModel)));
        add(new JLabel("Status pesanan dapat diperbarui dari menu Riwayat Pesanan."));

        setMinimumSize(new Dimension(1000, 560));
        setLocationRelativeTo(null);
    }
}
