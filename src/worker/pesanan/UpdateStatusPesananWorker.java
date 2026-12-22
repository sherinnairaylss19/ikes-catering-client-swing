package worker.pesanan;

import javax.swing.JOptionPane;
import javax.swing.SwingWorker;

import api.PesananApiClient;
import model.Pesanan;
import view.PesananFrame;

public class UpdateStatusPesananWorker extends SwingWorker<Void, Void> {
    private final PesananFrame frame;
    private final PesananApiClient pesananApiClient;
    private final Pesanan pesanan;
    private final String statusBaru;

    public UpdateStatusPesananWorker(PesananFrame frame, PesananApiClient pesananApiClient,
            Pesanan pesanan, String statusBaru) {
        this.frame = frame;
        this.pesananApiClient = pesananApiClient;
        this.pesanan = pesanan;
        this.statusBaru = statusBaru;
        frame.getProgressBar().setIndeterminate(true);
        frame.getProgressBar().setString("Memperbarui status pesanan...");
    }

    @Override
    protected Void doInBackground() throws Exception {
        pesananApiClient.updateStatus(pesanan.getId(), statusBaru);
        return null;
    }

    @Override
    protected void done() {
        frame.getProgressBar().setIndeterminate(false);
        try {
            get();
            frame.getProgressBar().setString("Status berhasil diperbarui");
            JOptionPane.showMessageDialog(frame,
                    "Status pesanan " + pesanan.getKodePesanan() + " menjadi " + statusBaru + ".",
                    "Sukses", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            frame.getProgressBar().setString("Gagal memperbarui status");
            JOptionPane.showMessageDialog(frame,
                    "Terjadi kesalahan saat memperbarui status:\n" + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}