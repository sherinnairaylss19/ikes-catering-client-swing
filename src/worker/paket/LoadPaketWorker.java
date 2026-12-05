package worker.paket;

import java.util.List;

import javax.swing.JOptionPane;
import javax.swing.SwingWorker;

import api.PaketApiClient;
import model.Paket;
import view.PaketFrame;

public class LoadPaketWorker extends SwingWorker<List<Paket>, Void> {
    private final PaketFrame frame;
    private final PaketApiClient paketApiClient;

    public LoadPaketWorker(PaketFrame frame, PaketApiClient paketApiClient) {
        this.frame = frame;
        this.paketApiClient = paketApiClient;
        frame.getProgressBar().setIndeterminate(true);
        frame.getProgressBar().setString("Memuat data paket...");
    }

    @Override
    protected List<Paket> doInBackground() throws Exception {
        return paketApiClient.findAll();
    }

    @Override
    protected void done() {
        frame.getProgressBar().setIndeterminate(false);
        try {
            List<Paket> result = get();
            frame.getProgressBar().setString(result.size() + " paket dimuat");
        } catch (Exception e) {
            frame.getProgressBar().setString("Gagal memuat data paket");
            JOptionPane.showMessageDialog(frame,
                    "Terjadi kesalahan saat memuat data:\n" + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}