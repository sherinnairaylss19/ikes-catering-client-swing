package worker.pelanggan;

import javax.swing.JOptionPane;
import javax.swing.SwingWorker;

import api.PelangganApiClient;
import model.Pelanggan;
import view.PelangganFrame;

public class UpdatePelangganWorker extends SwingWorker<Void, Void> {
    private final PelangganFrame frame;
    private final PelangganApiClient pelangganApiClient;
    private final Pelanggan pelanggan;

    public UpdatePelangganWorker(PelangganFrame frame, PelangganApiClient pelangganApiClient, Pelanggan pelanggan) {
        this.frame = frame;
        this.pelangganApiClient = pelangganApiClient;
        this.pelanggan = pelanggan;
        frame.getProgressBar().setIndeterminate(true);
        frame.getProgressBar().setString("Memperbarui data pelanggan...");
    }

    @Override
    protected Void doInBackground() throws Exception {
        pelangganApiClient.update(pelanggan);
        return null;
    }

    @Override
    protected void done() {
        frame.getProgressBar().setIndeterminate(false);
        try {
            get();
            frame.getProgressBar().setString("Pelanggan berhasil diperbarui");
            JOptionPane.showMessageDialog(frame,
                    "Data pelanggan \"" + pelanggan.getNamaPelanggan() + "\" berhasil diperbarui.",
                    "Sukses", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            frame.getProgressBar().setString("Gagal memperbarui pelanggan");
            JOptionPane.showMessageDialog(frame,
                    "Terjadi kesalahan saat memperbarui data:\n" + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}