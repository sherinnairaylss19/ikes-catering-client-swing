package worker.paket;

import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;

import javax.swing.SwingWorker;

import api.PaketApiClient;
import model.Paket;

/** Memuat daftar paket catering di background thread agar UI tidak freeze. */
public class LoadPaketWorker extends SwingWorker<List<Paket>, Void> {
    private final PaketApiClient api;
    private final Consumer<List<Paket>> onSuccess;
    private final Consumer<String> onError;

    public LoadPaketWorker(PaketApiClient api, Consumer<List<Paket>> onSuccess, Consumer<String> onError) {
        this.api = api;
        this.onSuccess = onSuccess;
        this.onError = onError;
    }

    @Override
    protected List<Paket> doInBackground() throws Exception {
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
