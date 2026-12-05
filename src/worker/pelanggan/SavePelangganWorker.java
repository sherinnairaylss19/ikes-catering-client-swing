package worker.pelanggan;

import javax.swing.JOptionPane;
import javax.swing.SwingWorker;

import api.PelangganApiClient;
import model.Pelanggan;
import view.PelangganFrame;

public class SavePelangganWorker extends SwingWorker<Void, Void> {
    private final PelangganFrame frame;
    private final PelangganApiClient pelangganApiClient;
    private final Pelanggan pelanggan;

    public SavePelangganWorker(PelangganFrame frame, PelangganApiClient pelangganApiClient, Pelanggan pelanggan) {
        this.frame = frame;
        this.pelangganApiClient = pelangganApiClient;
        this.pelanggan = pelanggan;
        frame.getProgressBar().setIndeterminate(true);
        frame.getProgressBar().setString("Menyimpan pelanggan baru...");
    }

    @Override
    protected Void doInBackground() throws Exception {
        pelangganApiClient.create(pelanggan);
        return null;
    }

    @Override
    protected void done() {
        frame.getProgressBar().setIndeterminate(false);
        try {
            get();
            frame.getProgressBar().setString("Pelanggan berhasil disimpan");
            JOptionPane.showMessageDialog(frame,
                    "Pelanggan \"" + pelanggan.getNamaPelanggan() + "\" berhasil disimpan.",
                    "Sukses", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            frame.getProgressBar().setString("Gagal menyimpan pelanggan");
            JOptionPane.showMessageDialog(frame,
                    "Terjadi kesalahan saat menyimpan data:\n" + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}