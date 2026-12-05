package worker.kategori;

import java.util.List;

import javax.swing.JOptionPane;
import javax.swing.SwingWorker;

import api.KategoriPaketApiClient;
import model.KategoriPaket;
import view.KategoriPaketFrame;

public class LoadKategoriPaketWorker extends SwingWorker<List<KategoriPaket>, Void> {
    private final KategoriPaketFrame frame;
    private final KategoriPaketApiClient apiClient;

    public LoadKategoriPaketWorker(KategoriPaketFrame frame, KategoriPaketApiClient apiClient) {
        this.frame = frame;
        this.apiClient = apiClient;
        frame.getProgressBar().setIndeterminate(true);
        frame.getProgressBar().setString("Memuat kategori paket...");
    }

    @Override
    protected List<KategoriPaket> doInBackground() throws Exception {
        return apiClient.findAll();
    }

    @Override
    protected void done() {
        frame.getProgressBar().setIndeterminate(false);
        try {
            List<KategoriPaket> result = get();
            frame.getProgressBar().setString(result.size() + " kategori dimuat");
        } catch (Exception e) {
            frame.getProgressBar().setString("Gagal memuat kategori paket");
            JOptionPane.showMessageDialog(frame,
                    "Error memuat kategori paket:\n" + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}