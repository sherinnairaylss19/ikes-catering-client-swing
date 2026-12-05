package worker.paket;

import javax.swing.JOptionPane;
import javax.swing.SwingWorker;

import api.PaketApiClient;
import model.Paket;
import view.PaketFrame;

public class SavePaketWorker extends SwingWorker<Void, Void> {
    private final PaketFrame frame;
    private final PaketApiClient paketApiClient;
    private final Paket paket;

    public SavePaketWorker(PaketFrame frame, PaketApiClient paketApiClient, Paket paket) {
        this.frame = frame;
        this.paketApiClient = paketApiClient;
        this.paket = paket;
        frame.getProgressBar().setIndeterminate(true);
        frame.getProgressBar().setString("Menyimpan paket baru...");
    }

    @Override
    protected Void doInBackground() throws Exception {
        paketApiClient.create(paket);
        return null;
    }

    @Override
    protected void done() {
        frame.getProgressBar().setIndeterminate(false);
        try {
            get();
            frame.getProgressBar().setString("Paket berhasil disimpan");
            JOptionPane.showMessageDialog(frame,
                    "Paket catering \"" + paket.getNamaPaket() + "\" berhasil disimpan.",
                    "Sukses", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            frame.getProgressBar().setString("Gagal menyimpan paket");
            JOptionPane.showMessageDialog(frame,
                    "Terjadi kesalahan saat menyimpan data:\n" + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}