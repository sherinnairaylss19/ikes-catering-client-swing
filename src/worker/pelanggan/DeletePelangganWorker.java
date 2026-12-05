package worker.pelanggan;

import javax.swing.JOptionPane;
import javax.swing.SwingWorker;

import api.PelangganApiClient;
import model.Pelanggan;
import view.PelangganFrame;

public class DeletePelangganWorker extends SwingWorker<Void, Void> {
    private final PelangganFrame frame;
    private final PelangganApiClient pelangganApiClient;
    private final Pelanggan pelanggan;

    public DeletePelangganWorker(PelangganFrame frame, PelangganApiClient pelangganApiClient, Pelanggan pelanggan) {
        this.frame = frame;
        this.pelangganApiClient = pelangganApiClient;
        this.pelanggan = pelanggan;
        frame.getProgressBar().setIndeterminate(true);
        frame.getProgressBar().setString("Menghapus data pelanggan...");
    }

    @Override
    protected Void doInBackground() throws Exception {
        pelangganApiClient.delete(pelanggan.getId());
        return null;
    }

    @Override
    protected void done() {
        frame.getProgressBar().setIndeterminate(false);
        try {
            get();
            frame.getProgressBar().setString("Pelanggan berhasil dihapus");
            JOptionPane.showMessageDialog(frame,
                    "Data pelanggan \"" + pelanggan.getNamaPelanggan() + "\" berhasil dihapus.",
                    "Sukses", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            frame.getProgressBar().setString("Gagal menghapus pelanggan");
            JOptionPane.showMessageDialog(frame,
                    "Terjadi kesalahan saat menghapus pelanggan:\n" + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}