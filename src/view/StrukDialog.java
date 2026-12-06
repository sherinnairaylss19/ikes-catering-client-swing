package view;

import java.awt.Dimension;
import java.awt.Font;
import java.math.BigDecimal;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

import model.Pesanan;
import model.PesananDetail;
import net.miginfocom.swing.MigLayout;

public class StrukDialog extends JDialog {

    private final JTextArea strukArea = new JTextArea();
    private final JButton cetakButton = new JButton("Cetak");
    private final JButton tutupButton = new JButton("Tutup");

    public StrukDialog(JFrame owner, Pesanan pesanan) {
        super(owner, "Struk Pesanan", true);
        setLayout(new MigLayout("fill, insets 20", "[grow]", "[grow]10[]"));

        strukArea.setEditable(false);
        strukArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        strukArea.setText(buatTeksStruk(pesanan));
        strukArea.setCaretPosition(0);

        add(new JScrollPane(strukArea), "grow, wrap");

        JPanel buttons = new JPanel(new MigLayout("insets 0", "[]10[]"));
        cetakButton.addActionListener(e -> cetak());
        tutupButton.addActionListener(e -> dispose());
        buttons.add(tutupButton);
        buttons.add(cetakButton);
        add(buttons, "right");

        pack();
        setMinimumSize(new Dimension(460, 560));
        setLocationRelativeTo(owner);
    }

    private void cetak() {
        try {
            strukArea.print();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal mencetak: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private String rupiah(BigDecimal v) {
        return "Rp " + (v != null ? v.toBigInteger().toString() : "0");
    }

    private String buatTeksStruk(Pesanan p) {
        StringBuilder sb = new StringBuilder();
        sb.append("        IKE'S CATERING\n");
        sb.append("     Nasi Box & Snack Box\n");
        sb.append("================================\n");
        sb.append("Kode      : ").append(nz(p.getKodePesanan())).append("\n");
        sb.append("Tgl Pesan : ").append(nz(p.getTanggalPesan())).append("\n");
        sb.append("Tgl Acara : ").append(nz(p.getTanggalAcara())).append("\n");
        sb.append("Pelanggan : ").append(nz(p.getNamaPelanggan())).append("\n");
        sb.append("Metode    : ").append(nz(p.getNamaMetode())).append("\n");
        sb.append("Status    : ").append(nz(p.getStatusPesanan())).append("\n");
        sb.append("--------------------------------\n");
        if (p.getDetail() != null) {
            for (PesananDetail d : p.getDetail()) {
                sb.append(nz(d.getNamaPaket())).append("\n");
                sb.append("  ").append(d.getJumlahPorsi()).append(" x ")
                        .append(rupiah(d.getHargaSatuan())).append(" = ")
                        .append(rupiah(d.getSubtotalItem())).append("\n");
            }
        }
        sb.append("--------------------------------\n");
        sb.append(String.format("Total porsi : %d%n", p.getTotalPorsi()));
        sb.append("Subtotal    : ").append(rupiah(p.getSubtotal())).append("\n");
        sb.append("Diskon      : ").append(rupiah(p.getDiskon())).append("\n");
        sb.append("TOTAL BAYAR : ").append(rupiah(p.getTotalBayar())).append("\n");
        sb.append("Jumlah bayar: ").append(rupiah(p.getJumlahBayar())).append("\n");
        sb.append("Kembalian   : ").append(rupiah(p.getKembalian())).append("\n");
        sb.append("================================\n");
        sb.append("   Terima kasih atas pesanan Anda\n");
        return sb.toString();
    }

    private String nz(String s) {
        return s != null ? s : "-";
    }
}