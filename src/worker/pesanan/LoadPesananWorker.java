package worker.pesanan;

import javax.swing.JOptionPane;
import javax.swing.SwingWorker;

import api.PesananApiClient;
import api.PesananApiClient.PesananPage;
import view.PesananFrame;

public class LoadPesananWorker extends SwingWorker<PesananPage, Void> {
    private final PesananFrame frame;
    private final PesananApiClient pesananApiClient;
    private final int page;
    private final int limit;
    private final String keyword;
    private final String status;

    public LoadPesananWorker(PesananFrame frame, PesananApiClient pesananApiClient,
            int page, int limit, String keyword, String status) {
        this.frame = frame;
        this.pesananApiClient = pesananApiClient;
        this.page = page;
        this.limit = limit;
        this.keyword = keyword;
        this.status = status;
        frame.getProgressBar().setIndeterminate(true);
        frame.getProgressBar().setString("Memuat riwayat pesanan...");
    }

    @Override
    protected PesananPage doInBackground() throws Exception {
        return pesananApiClient.findPage(page, limit, keyword, status);
    }

    @Override
    protected void done() {
        frame.getProgressBar().setIndeterminate(false);
        try {
            PesananPage result = get();
            frame.getProgressBar().setString(result.items.size() + " pesanan dimuat");
        } catch (Exception e) {
            frame.getProgressBar().setString("Gagal memuat riwayat pesanan");
            JOptionPane.showMessageDialog(frame,
                    "Terjadi kesalahan saat memuat data:\n" + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}