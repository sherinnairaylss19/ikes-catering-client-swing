package worker.paket;

import javax.swing.JOptionPane;
import javax.swing.SwingWorker;

import api.PaketApiClient;
import model.Paket;
import view.PaketFrame;

public class DeletePaketWorker extends SwingWorker<Void, Void> {
    private final PaketFrame frame;
    private final PaketApiClient paketApiClient;
    private final Paket paket;

    public DeletePaketWorker(PaketFrame frame, PaketApiClient paketApiClient, Paket paket) {
        this.frame = frame;
        this.paketApiClient = paketApiClient;
        this.paket = paket;
        frame.getProgressBar().setIndeterminate(true);
        frame.getProgressBar().setString("Menghapus data paket...");
    }

    @Override
    protected Void doInBackground() throws Exception {
        paketApiClient.delete(paket.getId());
        return null;
    }

    @Override
    protected void done() {
        frame.getProgressBar().setIndeterminate(false);
        try {
            get();
            frame.getProgressBar().setString("Paket berhasil dihapus");
            JOptionPane.showMessageDialog(frame,
                    "Data paket \"" + paket.getNamaPaket() + "\" berhasil dihapus.",
                    "Sukses", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            frame.getProgressBar().setString("Gagal menghapus paket");
            JOptionPane.showMessageDialog(frame,
                    "Terjadi kesalahan saat menghapus paket:\n" + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}