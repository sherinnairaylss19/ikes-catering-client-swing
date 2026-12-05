package worker.promo;

import javax.swing.JOptionPane;
import javax.swing.SwingWorker;

import api.PromoApiClient;
import model.Promo;
import view.PromoFrame;

public class UpdatePromoWorker extends SwingWorker<Void, Void> {
    private final PromoFrame frame;
    private final PromoApiClient promoApiClient;
    private final Promo promo;

    public UpdatePromoWorker(PromoFrame frame, PromoApiClient promoApiClient, Promo promo) {
        this.frame = frame;
        this.promoApiClient = promoApiClient;
        this.promo = promo;
        frame.getProgressBar().setIndeterminate(true);
        frame.getProgressBar().setString("Memperbarui data promo...");
    }

    @Override
    protected Void doInBackground() throws Exception {
        promoApiClient.update(promo);
        return null;
    }

    @Override
    protected void done() {
        frame.getProgressBar().setIndeterminate(false);
        try {
            get();
            frame.getProgressBar().setString("Promo berhasil diperbarui");
            JOptionPane.showMessageDialog(frame,
                    "Data promo \"" + promo.getNamaPromo() + "\" berhasil diperbarui.",
                    "Sukses", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            frame.getProgressBar().setString("Gagal memperbarui promo");
            JOptionPane.showMessageDialog(frame,
                    "Terjadi kesalahan saat memperbarui data:\n" + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}