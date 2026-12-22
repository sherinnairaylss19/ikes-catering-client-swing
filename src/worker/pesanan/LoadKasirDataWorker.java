package worker.pesanan;

import java.util.List;

import javax.swing.JOptionPane;
import javax.swing.SwingWorker;

import api.MetodePembayaranApiClient;
import api.PaketApiClient;
import api.PelangganApiClient;
import api.PromoApiClient;
import model.MetodePembayaran;
import model.Paket;
import model.Pelanggan;
import model.Promo;
import view.KasirFrame;

public class LoadKasirDataWorker extends SwingWorker<LoadKasirDataWorker.KasirData, Void> {

    public static class KasirData {
        public List<Pelanggan> pelanggan;
        public List<Paket> paket;
        public List<MetodePembayaran> metode;
        public List<Promo> promo;
    }

    private final KasirFrame frame;

    public LoadKasirDataWorker(KasirFrame frame) {
        this.frame = frame;
        frame.getProgressBar().setIndeterminate(true);
        frame.getProgressBar().setString("Memuat data kasir...");
    }

    @Override
    protected KasirData doInBackground() throws Exception {
        KasirData d = new KasirData();
        d.pelanggan = new PelangganApiClient().findAll();
        d.paket = new PaketApiClient().findAll();
        d.metode = new MetodePembayaranApiClient().findAll();
        d.promo = new PromoApiClient().findAll();
        return d;
    }

    @Override
    protected void done() {
        frame.getProgressBar().setIndeterminate(false);
        try {
            get();
            frame.getProgressBar().setString("Siap");
        } catch (Exception e) {
            frame.getProgressBar().setString("Gagal memuat data kasir");
            JOptionPane.showMessageDialog(frame,
                    "Terjadi kesalahan saat memuat data kasir:\n" + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}