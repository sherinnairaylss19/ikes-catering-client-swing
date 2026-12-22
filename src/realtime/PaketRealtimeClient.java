package realtime;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.WebSocket;
import java.util.concurrent.CompletionStage;
import java.util.function.Consumer;

import config.AppConfig;

/**
 * Client WebSocket untuk menerima pemberitahuan perubahan data paket. Alamat server dibaca dari
 * {@link AppConfig#websocketUrl()} (app.properties / environment / system property).
 */
public class PaketRealtimeClient {
    private final Consumer<String> onPaketChanged;
    private WebSocket webSocket;

    public PaketRealtimeClient(Consumer<String> onPaketChanged) {
        this.onPaketChanged = onPaketChanged;
    }

    public void connect() {
        HttpClient.newHttpClient()
                .newWebSocketBuilder()
                .buildAsync(URI.create(AppConfig.websocketUrl()), new WebSocket.Listener() {
                    private final StringBuilder buffer = new StringBuilder();

                    @Override
                    public void onOpen(WebSocket ws) {
                        webSocket = ws;
                        ws.sendText("{\"type\":\"subscribe\",\"channel\":\"paket_updated\"}", true);
                        WebSocket.Listener.super.onOpen(ws);
                    }

                    @Override
                    public CompletionStage<?> onText(WebSocket ws, CharSequence data, boolean last) {
                        // pesan besar dapat datang terpotong; gabungkan sampai frame terakhir
                        buffer.append(data);
                        if (last) {
                            String message = buffer.toString();
                            buffer.setLength(0);
                            if (message.contains("paket") && onPaketChanged != null) {
                                onPaketChanged.accept(message);
                            }
                        }
                        return WebSocket.Listener.super.onText(ws, data, last);
                    }

                    @Override
                    public void onError(WebSocket ws, Throwable error) {
                        System.err.println("WebSocket paket error: " + error.getMessage());
                    }
                })
                .exceptionally(error -> {
                    // server realtime opsional: aplikasi tetap berjalan tanpa koneksi ini
                    System.err.println("Tidak dapat terhubung ke WebSocket (" + AppConfig.websocketUrl()
                            + "): " + error.getMessage());
                    return null;
                });
    }

    public void close() {
        if (webSocket != null) {
            webSocket.sendClose(WebSocket.NORMAL_CLOSURE, "Closing client");
            webSocket = null;
        }
    }
}
