package worker.kategori;

import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;

import javax.swing.SwingWorker;

import api.KategoriPaketApiClient;
import model.KategoriPaket;

/** Menyimpan kategori paket di background thread agar UI tidak freeze. */
public class SaveKategoriPaketWorker extends SwingWorker<Void, Void> {
    private final KategoriPaketApiClient api;
    private final KategoriPaket item;
    private final Runnable onSuccess;
    private final Consumer<String> onError;

    public SaveKategoriPaketWorker(KategoriPaketApiClient api, KategoriPaket item, Runnable onSuccess, Consumer<String> onError) {
        this.api = api;
        this.item = item;
        this.onSuccess = onSuccess;
        this.onError = onError;
    }

    @Override
    protected Void doInBackground() throws Exception {
        api.create(item);
        return null;
    }

    @Override
    protected void done() {
        try {
            get();
            onSuccess.run();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            onError.accept("Penyimpanan dibatalkan");
        } catch (ExecutionException e) {
            Throwable cause = e.getCause() != null ? e.getCause() : e;
            onError.accept(cause.getMessage() != null ? cause.getMessage() : cause.toString());
        }
    }
}
