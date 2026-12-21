package worker.pengguna;

import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;

import javax.swing.SwingWorker;

import api.PenggunaApiClient;
import model.Pengguna;

/** Memuat daftar pengguna di background thread agar UI tidak freeze. */
public class LoadPenggunaWorker extends SwingWorker<List<Pengguna>, Void> {
    private final PenggunaApiClient api;
    private final Consumer<List<Pengguna>> onSuccess;
    private final Consumer<String> onError;

    public LoadPenggunaWorker(PenggunaApiClient api, Consumer<List<Pengguna>> onSuccess, Consumer<String> onError) {
        this.api = api;
        this.onSuccess = onSuccess;
        this.onError = onError;
    }

    @Override
    protected List<Pengguna> doInBackground() throws Exception {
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
