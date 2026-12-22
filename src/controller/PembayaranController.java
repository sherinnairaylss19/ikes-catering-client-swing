package controller;

import java.math.BigDecimal;

import javax.swing.JOptionPane;
import javax.swing.SwingWorker;

import api.PesananApiClient;
import model.Pesanan;
import realtime.RealtimeClient;
import view.PembayaranFrame;
import worker.pembayaran.SaveBayarWorker;

public class PembayaranController {
    private final PembayaranFrame frame;
    private final PesananApiClient api = new PesananApiClient();

    public PembayaranController(PembayaranFrame frame) {
        this.frame = frame;
        frame.pesananCombo.addActionListener(e -> tampilkan());
        frame.hitungButton.addActionListener(e -> bayar());
        frame.strukButton.addActionListener(e -> PesananComboLoader.struk(frame, api, dipilih()));
        load();
        RealtimeClient.listen(frame, "pesanan_updated", this::load);
    }

    private Pesanan dipilih() {
        return (Pesanan) frame.pesananCombo.getSelectedItem();
    }

    private void load() {
        PesananComboLoader.load(frame, api, "", page -> PesananComboLoader.isi(frame.pesananCombo, page.items));
    }

    private void tampilkan() {
        Pesanan p = dipilih();
        if (p == null) {
            return;
        }
        frame.kodeLabel.setText(p.getKodePesanan());
        frame.pelangganLabel.setText(p.getNamaPelanggan());
        frame.statusLabel.setText(p.getStatusPesanan());
        frame.totalLabel.setText("Rp " + p.getTotalBayar().toPlainString());
        frame.dibayarField.setText(p.getJumlahBayar().toPlainString());
        frame.kembalianLabel.setText("Rp " + p.getKembalian().toPlainString());
    }

    private void bayar() {
        Pesanan p = dipilih();
        if (p == null) {
            JOptionPane.showMessageDialog(frame, "Pilih pesanan terlebih dahulu.");
            return;
        }
        BigDecimal jumlah;
        try {
            jumlah = new BigDecimal(frame.dibayarField.getText().trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(frame, "Jumlah dibayar harus berupa angka tanpa titik.");
            return;
        }
        if (jumlah.compareTo(p.getTotalBayar()) < 0) {
            JOptionPane.showMessageDialog(frame, "Jumlah dibayar kurang dari total.");
            return;
        }
        String kembali = jumlah.subtract(p.getTotalBayar()).toPlainString();
        frame.kembalianLabel.setText("Rp " + kembali);
        if (JOptionPane.showConfirmDialog(frame, "Kembalian Rp " + kembali + ". Simpan pembayaran?",
                "Konfirmasi", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return;
        }
        SaveBayarWorker worker = new SaveBayarWorker(frame, api, p.getId(), jumlah);
        worker.addPropertyChangeListener(evt -> {
            if (SwingWorker.StateValue.DONE.equals(evt.getNewValue())) {
                load();
            }
        });
        worker.execute();
    }
}
