package worker.pesanan;

import javax.swing.JOptionPane;
import javax.swing.SwingWorker;

import api.PesananApiClient;
import model.Pesanan;
import view.KasirFrame;
import view.StrukDialog;

public class SavePesananWorker extends SwingWorker<Pesanan, Void> {
    private final KasirFrame frame;
    private final PesananApiClient pesananApiClient;
    private final Pesanan pesanan;

    public SavePesananWorker(KasirFrame frame, PesananApiClient pesananApiClient, Pesanan pesanan) {
        this.frame = frame;
        this.pesananApiClient = pesananApiClient;
        this.pesanan = pesanan;
        frame.getProgressBar().setIndeterminate(true);
        frame.getProgressBar().setString("Menyimpan pesanan...");
    }

    @Override
    protected Pesanan doInBackground() throws Exception {
        return pesananApiClient.create(pesanan);
    }

    @Override
    protected void done() {
        frame.getProgressBar().setIndeterminate(false);
        try {
            Pesanan hasil = get();
            frame.getProgressBar().setString("Pesanan berhasil disimpan");
            if (hasil != null) {
                if (hasil.getNamaPelanggan() == null) {
                    hasil.setNamaPelanggan(pesanan.getNamaPelanggan());
                }
                if (hasil.getNamaMetode() == null) {
                    hasil.setNamaMetode(pesanan.getNamaMetode());
                }
                if (hasil.getDetail() == null || hasil.getDetail().isEmpty()) {
                    hasil.setDetail(pesanan.getDetail());
                }
                new StrukDialog(frame, hasil).setVisible(true);
            }
        } catch (Exception e) {
            frame.getProgressBar().setString("Gagal menyimpan pesanan");
            JOptionPane.showMessageDialog(frame,
                    "Terjadi kesalahan saat menyimpan pesanan:\n" + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}