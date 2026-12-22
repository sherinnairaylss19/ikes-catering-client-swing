package realtime;

import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.WebSocket;
import java.util.concurrent.CompletionStage;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

/** Berlangganan satu channel; koneksi ditutup saat frame ditutup. */
public final class RealtimeClient {

    private static final String WS_URL = "ws://localhost:8080";

    private RealtimeClient() {
    }

    public static void listen(JFrame frame, String channel, Runnable onChange) {
        HttpClient.newHttpClient().newWebSocketBuilder()
                .buildAsync(URI.create(WS_URL), new WebSocket.Listener() {
                    @Override
                    public void onOpen(WebSocket ws) {
                        ws.sendText("{\"type\":\"subscribe\",\"channel\":\"" + channel + "\"}", true);
                        ws.request(1);
                    }

                    @Override
                    public CompletionStage<?> onText(WebSocket ws, CharSequence data, boolean last) {
                        if (last) {
                            SwingUtilities.invokeLater(onChange);
                        }
                        ws.request(1);
                        return null;
                    }
                })
                .thenAccept(ws -> SwingUtilities.invokeLater(() -> {
                    if (!frame.isDisplayable()) {
                        ws.abort();
                        return;
                    }
                    frame.addWindowListener(new WindowAdapter() {
                        @Override
                        public void windowClosed(WindowEvent e) {
                            ws.abort();
                        }
                    });
                }))
                .exceptionally(ex -> {
                    System.err.println("Realtime server tidak aktif: " + ex.getMessage());
                    return null;
                });
    }
}
