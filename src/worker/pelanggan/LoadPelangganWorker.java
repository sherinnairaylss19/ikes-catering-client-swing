package worker.pelanggan;

import java.util.List;

import javax.swing.JOptionPane;
import javax.swing.SwingWorker;

import api.PelangganApiClient;
import model.Pelanggan;
import view.PelangganFrame;

public class LoadPelangganWorker extends SwingWorker<List<Pelanggan>, Void> {
    private final PelangganFrame frame;
    private final PelangganApiClient pelangganApiClient;

    public LoadPelangganWorker(PelangganFrame frame, PelangganApiClient pelangganApiClient) {
        this.frame = frame;
        this.pelangganApiClient = pelangganApiClient;
        frame.getProgressBar().setIndeterminate(true);
        frame.getProgressBar().setString("Memuat data pelanggan...");
    }

    @Override
    protected List<Pelanggan> doInBackground() throws Exception {
        return pelangganApiClient.findAll();
    }

    @Override
    protected void done() {
        frame.getProgressBar().setIndeterminate(false);
        try {
            List<Pelanggan> result = get();
            frame.getProgressBar().setString(result.size() + " pelanggan dimuat");
        } catch (Exception e) {
            frame.getProgressBar().setString("Gagal memuat data pelanggan");
            JOptionPane.showMessageDialog(frame,
                    "Terjadi kesalahan saat memuat data:\n" + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}