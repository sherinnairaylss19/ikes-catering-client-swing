package worker.kategori;

import javax.swing.JOptionPane;
import javax.swing.SwingWorker;

import api.KategoriPaketApiClient;
import model.KategoriPaket;
import view.KategoriPaketFrame;

public class SaveKategoriPaketWorker extends SwingWorker<Void, Void> {
    private final KategoriPaketFrame frame;
    private final KategoriPaketApiClient apiClient;
    private final KategoriPaket kategori;

    public SaveKategoriPaketWorker(KategoriPaketFrame frame, KategoriPaketApiClient apiClient, KategoriPaket kategori) {
        this.frame = frame;
        this.apiClient = apiClient;
        this.kategori = kategori;
        frame.getProgressBar().setIndeterminate(true);
        frame.getProgressBar().setString("Menyimpan kategori paket...");
    }

    @Override
    protected Void doInBackground() throws Exception {
        apiClient.create(kategori);
        return null;
    }

    @Override
    protected void done() {
        frame.getProgressBar().setIndeterminate(false);
        try {
            get();
            frame.getProgressBar().setString("Kategori berhasil disimpan");
            JOptionPane.showMessageDialog(frame,
                    "Kategori \"" + kategori.getNamaKategori() + "\" berhasil disimpan.",
                    "Sukses", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            frame.getProgressBar().setString("Gagal menyimpan kategori");
            JOptionPane.showMessageDialog(frame,
                    "Error menyimpan kategori:\n" + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}