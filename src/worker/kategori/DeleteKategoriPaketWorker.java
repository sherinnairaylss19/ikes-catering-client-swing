package worker.kategori;

import javax.swing.JOptionPane;
import javax.swing.SwingWorker;

import api.KategoriPaketApiClient;
import model.KategoriPaket;
import view.KategoriPaketFrame;

public class DeleteKategoriPaketWorker extends SwingWorker<Void, Void> {
    private final KategoriPaketFrame frame;
    private final KategoriPaketApiClient apiClient;
    private final KategoriPaket kategori;

    public DeleteKategoriPaketWorker(KategoriPaketFrame frame, KategoriPaketApiClient apiClient, KategoriPaket kategori) {
        this.frame = frame;
        this.apiClient = apiClient;
        this.kategori = kategori;
        frame.getProgressBar().setIndeterminate(true);
        frame.getProgressBar().setString("Menghapus kategori paket...");
    }

    @Override
    protected Void doInBackground() throws Exception {
        apiClient.delete(kategori.getId());
        return null;
    }

    @Override
    protected void done() {
        frame.getProgressBar().setIndeterminate(false);
        try {
            get();
            frame.getProgressBar().setString("Kategori berhasil dihapus");
            JOptionPane.showMessageDialog(frame,
                    "Kategori \"" + kategori.getNamaKategori() + "\" berhasil dihapus.",
                    "Sukses", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            frame.getProgressBar().setString("Gagal menghapus kategori");
            JOptionPane.showMessageDialog(frame,
                    "Error menghapus kategori:\n" + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}