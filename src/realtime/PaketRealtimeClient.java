package realtime;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.WebSocket;
import java.util.concurrent.CompletionStage;
import java.util.function.Consumer;

public class PaketRealtimeClient {
    private static final String WS_URL = "ws://localhost:8080";
    private final Consumer<String> onPaketChanged;
    private WebSocket webSocket;

    public PaketRealtimeClient(Consumer<String> onPaketChanged) {
        this.onPaketChanged = onPaketChanged;
    }

    public void connect() {
        HttpClient.newHttpClient()
                .newWebSocketBuilder()
                .buildAsync(URI.create(WS_URL), new WebSocket.Listener() {
                    @Override
                    public void onOpen(WebSocket ws) {
                        webSocket = ws;
                        ws.sendText("{\"type\":\"subscribe\",\"channel\":\"paket_updated\"}", true);
                        WebSocket.Listener.super.onOpen(ws);
                    }

                    @Override
                    public CompletionStage<?> onText(WebSocket ws, CharSequence data, boolean last) {
                        String message = data.toString();
                        if (message.contains("paket") && onPaketChanged != null) {
                            onPaketChanged.accept(message);
                        }
                        return WebSocket.Listener.super.onText(ws, data, last);
                    }
                });
    }

    public void close() {
        if (webSocket != null) {
            webSocket.sendClose(WebSocket.NORMAL_CLOSURE, "Closing client");
        }
    }
}
