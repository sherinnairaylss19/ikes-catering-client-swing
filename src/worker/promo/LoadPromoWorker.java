package worker.promo;

import java.util.List;

import javax.swing.JOptionPane;
import javax.swing.SwingWorker;

import api.PromoApiClient;
import model.Promo;
import view.PromoFrame;

public class LoadPromoWorker extends SwingWorker<List<Promo>, Void> {
    private final PromoFrame frame;
    private final PromoApiClient promoApiClient;

    public LoadPromoWorker(PromoFrame frame, PromoApiClient promoApiClient) {
        this.frame = frame;
        this.promoApiClient = promoApiClient;
        frame.getProgressBar().setIndeterminate(true);
        frame.getProgressBar().setString("Memuat data promo...");
    }

    @Override
    protected List<Promo> doInBackground() throws Exception {
        return promoApiClient.findAll();
    }

    @Override
    protected void done() {
        frame.getProgressBar().setIndeterminate(false);
        try {
            List<Promo> result = get();
            frame.getProgressBar().setString(result.size() + " promo dimuat");
        } catch (Exception e) {
            frame.getProgressBar().setString("Gagal memuat data promo");
            JOptionPane.showMessageDialog(frame,
                    "Terjadi kesalahan saat memuat data:\n" + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}