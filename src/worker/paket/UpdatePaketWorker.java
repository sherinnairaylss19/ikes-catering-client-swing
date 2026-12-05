package worker.paket;

import javax.swing.JOptionPane;
import javax.swing.SwingWorker;

import api.PaketApiClient;
import model.Paket;
import view.PaketFrame;

public class UpdatePaketWorker extends SwingWorker<Void, Void> {
    private final PaketFrame frame;
    private final PaketApiClient paketApiClient;
    private final Paket paket;

    public UpdatePaketWorker(PaketFrame frame, PaketApiClient paketApiClient, Paket paket) {
        this.frame = frame;
        this.paketApiClient = paketApiClient;
        this.paket = paket;
        frame.getProgressBar().setIndeterminate(true);
        frame.getProgressBar().setString("Memperbarui data paket...");
    }

    @Override
    protected Void doInBackground() throws Exception {
        paketApiClient.update(paket);
        return null;
    }

    @Override
    protected void done() {
        frame.getProgressBar().setIndeterminate(false);
        try {
            get();
            frame.getProgressBar().setString("Paket berhasil diperbarui");
            JOptionPane.showMessageDialog(frame,
                    "Data paket \"" + paket.getNamaPaket() + "\" berhasil diperbarui.",
                    "Sukses", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            frame.getProgressBar().setString("Gagal memperbarui paket");
            JOptionPane.showMessageDialog(frame,
                    "Terjadi kesalahan saat memperbarui data:\n" + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}