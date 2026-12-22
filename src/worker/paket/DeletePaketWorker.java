package worker.paket;

import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;

import javax.swing.SwingWorker;

import api.PaketApiClient;

/** Menghapus paket catering di background thread agar UI tidak freeze. */
public class DeletePaketWorker extends SwingWorker<Void, Void> {
    private final PaketApiClient api;
    private final int id;
    private final Runnable onSuccess;
    private final Consumer<String> onError;

    public DeletePaketWorker(PaketApiClient api, int id, Runnable onSuccess, Consumer<String> onError) {
        this.api = api;
        this.id = id;
        this.onSuccess = onSuccess;
        this.onError = onError;
    }

    @Override
    protected Void doInBackground() throws Exception {
        api.delete(id);
        return null;
    }

    @Override
    protected void done() {
        try {
            get();
            onSuccess.run();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            onError.accept("Penghapusan dibatalkan");
        } catch (ExecutionException e) {
            Throwable cause = e.getCause() != null ? e.getCause() : e;
            onError.accept(cause.getMessage() != null ? cause.getMessage() : cause.toString());
        }
    }
}
