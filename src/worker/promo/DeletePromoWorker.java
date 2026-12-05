package worker.promo;

import javax.swing.JOptionPane;
import javax.swing.SwingWorker;

import api.PromoApiClient;
import model.Promo;
import view.PromoFrame;

public class DeletePromoWorker extends SwingWorker<Void, Void> {
    private final PromoFrame frame;
    private final PromoApiClient promoApiClient;
    private final Promo promo;

    public DeletePromoWorker(PromoFrame frame, PromoApiClient promoApiClient, Promo promo) {
        this.frame = frame;
        this.promoApiClient = promoApiClient;
        this.promo = promo;
        frame.getProgressBar().setIndeterminate(true);
        frame.getProgressBar().setString("Menghapus data promo...");
    }

    @Override
    protected Void doInBackground() throws Exception {
        promoApiClient.delete(promo.getId());
        return null;
    }

    @Override
    protected void done() {
        frame.getProgressBar().setIndeterminate(false);
        try {
            get();
            frame.getProgressBar().setString("Promo berhasil dihapus");
            JOptionPane.showMessageDialog(frame,
                    "Data promo \"" + promo.getNamaPromo() + "\" berhasil dihapus.",
                    "Sukses", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            frame.getProgressBar().setString("Gagal menghapus promo");
            JOptionPane.showMessageDialog(frame,
                    "Terjadi kesalahan saat menghapus promo:\n" + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}

