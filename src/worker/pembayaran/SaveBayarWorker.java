package worker.pembayaran;

import java.math.BigDecimal;

import javax.swing.JOptionPane;
import javax.swing.SwingWorker;

import api.PesananApiClient;
import view.PembayaranFrame;

public class SaveBayarWorker extends SwingWorker<Void, Void> {
    private final PembayaranFrame frame;
    private final PesananApiClient api;
    private final long id;
    private final BigDecimal jumlah;

    public SaveBayarWorker(PembayaranFrame frame, PesananApiClient api, long id, BigDecimal jumlah) {
        this.frame = frame;
        this.api = api;
        this.id = id;
        this.jumlah = jumlah;
        frame.progressBar.setIndeterminate(true);
        frame.hitungButton.setEnabled(false);
    }

    @Override
    protected Void doInBackground() throws Exception {
        api.bayar(id, jumlah);
        return null;
    }

    @Override
    protected void done() {
        frame.progressBar.setIndeterminate(false);
        frame.hitungButton.setEnabled(true);
        try {
            get();
            JOptionPane.showMessageDialog(frame, "Pembayaran tersimpan.");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(frame, "Gagal menyimpan pembayaran:\n" + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
