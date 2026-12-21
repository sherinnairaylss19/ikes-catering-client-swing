package worker.pengguna;

import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;

import javax.swing.SwingWorker;

import api.PenggunaApiClient;
import model.Pengguna;

/** Mengubah data pengguna di background thread. Password kosong berarti tidak diubah. */
public class UpdatePenggunaWorker extends SwingWorker<Void, Void> {
    private final PenggunaApiClient api;
    private final Pengguna pengguna;
    private final String password;
    private final Runnable onSuccess;
    private final Consumer<String> onError;

    public UpdatePenggunaWorker(PenggunaApiClient api, Pengguna pengguna, String password,
            Runnable onSuccess, Consumer<String> onError) {
        this.api = api;
        this.pengguna = pengguna;
        this.password = password;
        this.onSuccess = onSuccess;
        this.onError = onError;
    }

    @Override
    protected Void doInBackground() throws Exception {
        api.update(pengguna, password);
        return null;
    }

    @Override
    protected void done() {
        try {
            get();
            onSuccess.run();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            onError.accept("Perubahan dibatalkan");
        } catch (ExecutionException e) {
            Throwable cause = e.getCause() != null ? e.getCause() : e;
            onError.accept(cause.getMessage() != null ? cause.getMessage() : cause.toString());
        }
    }
}
