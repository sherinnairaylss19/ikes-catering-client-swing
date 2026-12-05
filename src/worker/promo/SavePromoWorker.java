package worker.promo;

import javax.swing.JOptionPane;
import javax.swing.SwingWorker;

import api.PromoApiClient;
import model.Promo;
import view.PromoFrame;

public class SavePromoWorker extends SwingWorker<Void, Void> {
    private final PromoFrame frame;
    private final PromoApiClient promoApiClient;
    private final Promo promo;

    public SavePromoWorker(PromoFrame frame, PromoApiClient promoApiClient, Promo promo) {
        this.frame = frame;
        this.promoApiClient = promoApiClient;
        this.promo = promo;
        frame.getProgressBar().setIndeterminate(true);
        frame.getProgressBar().setString("Menyimpan promo baru...");
    }

    @Override
    protected Void doInBackground() throws Exception {
        promoApiClient.create(promo);
        return null;
    }

    @Override
    protected void done() {
        frame.getProgressBar().setIndeterminate(false);
        try {
            get();
            frame.getProgressBar().setString("Promo berhasil disimpan");
            JOptionPane.showMessageDialog(frame,
                    "Promo \"" + promo.getNamaPromo() + "\" berhasil disimpan.",
                    "Sukses", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            frame.getProgressBar().setString("Gagal menyimpan promo");
            JOptionPane.showMessageDialog(frame,
                    "Terjadi kesalahan saat menyimpan data:\n" + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}