package worker.kategori;

import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;

import javax.swing.SwingWorker;

import api.KategoriPaketApiClient;
import model.KategoriPaket;

/** Memuat daftar kategori paket di background thread agar UI tidak freeze. */
public class LoadKategoriPaketWorker extends SwingWorker<List<KategoriPaket>, Void> {
    private final KategoriPaketApiClient api;
    private final Consumer<List<KategoriPaket>> onSuccess;
    private final Consumer<String> onError;

    public LoadKategoriPaketWorker(KategoriPaketApiClient api, Consumer<List<KategoriPaket>> onSuccess, Consumer<String> onError) {
        this.api = api;
        this.onSuccess = onSuccess;
        this.onError = onError;
    }

    @Override
    protected List<KategoriPaket> doInBackground() throws Exception {
        return api.findAll();
    }

    @Override
    protected void done() {
        try {
            onSuccess.accept(get());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            onError.accept("Pemuatan data dibatalkan");
        } catch (ExecutionException e) {
            Throwable cause = e.getCause() != null ? e.getCause() : e;
            onError.accept(cause.getMessage() != null ? cause.getMessage() : cause.toString());
        }
    }
}
