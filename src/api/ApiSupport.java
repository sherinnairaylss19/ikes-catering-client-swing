package api;

import java.io.IOException;
import java.lang.reflect.Type;
import java.net.ConnectException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpConnectTimeoutException;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.time.Duration;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;

/**
 * Helper HTTP bersama untuk API client modul Paket, Kategori, Pengguna, dan Laporan.
 *
 * <p>Tujuannya menyeragamkan penanganan error: apa pun kegagalannya (server mati, timeout,
 * HTTP non-2xx, body bukan JSON, atau {@code success=false}), pemanggil selalu menerima
 * {@link Exception} dengan pesan berbahasa Indonesia yang siap ditampilkan ke pengguna.
 * Method di sini bersifat blocking, jadi harus dipanggil dari background thread (SwingWorker).
 */
public final class ApiSupport {
    private static final Duration CONNECT_TIMEOUT = Duration.ofSeconds(10);
    private static final Duration REQUEST_TIMEOUT = Duration.ofSeconds(20);

    private static final HttpClient CLIENT = HttpClient.newBuilder()
            .connectTimeout(CONNECT_TIMEOUT)
            .build();
    private static final Gson GSON = new Gson();

    private ApiSupport() {
    }

    /** Bentuk respons standar backend: {@code {"success":..., "message":..., "data":...}}. */
    public static final class Envelope<T> {
        public boolean success;
        public String message;
        public T data;
    }

    public static Gson gson() {
        return GSON;
    }

    /** Builder request dengan timeout dan header Accept standar. */
    public static HttpRequest.Builder request(String url) {
        return HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(REQUEST_TIMEOUT)
                .header("Accept", "application/json");
    }

    public static HttpRequest.Builder jsonRequest(String url) {
        return request(url).header("Content-Type", "application/json");
    }

    /**
     * Mengirim request lalu membaca respons sebagai {@link Envelope}.
     *
     * @throws Exception dengan pesan siap-tampil bila request gagal secara teknis, HTTP
     *                   bukan 2xx, body bukan JSON, atau backend mengembalikan success=false
     */
    public static <T> Envelope<T> send(HttpRequest request, Type envelopeType) throws Exception {
        HttpResponse<String> response = execute(request);
        int status = response.statusCode();
        boolean httpOk = status >= 200 && status < 300;

        Envelope<T> envelope = null;
        try {
            envelope = GSON.fromJson(response.body(), envelopeType);
        } catch (JsonParseException ignored) {
            // body bukan JSON (misalnya halaman error PHP); ditangani di bawah
        }

        if (envelope == null) {
            throw new Exception(httpOk
                    ? "Respons server kosong atau bukan JSON yang valid."
                    : "Server mengembalikan respons tidak valid (HTTP " + status + ").");
        }
        if (!httpOk || !envelope.success) {
            String message = envelope.message != null && !envelope.message.isBlank()
                    ? envelope.message
                    : "Permintaan gagal";
            throw new Exception(httpOk ? message : message + " (HTTP " + status + ")");
        }
        return envelope;
    }

    private static HttpResponse<String> execute(HttpRequest request) throws Exception {
        try {
            return CLIENT.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (HttpConnectTimeoutException | ConnectException e) {
            throw new Exception("Tidak dapat terhubung ke server (" + request.uri().getAuthority()
                    + "). Pastikan backend PHP/Laragon sudah berjalan dan alamat API di app.properties benar.", e);
        } catch (HttpTimeoutException e) {
            throw new Exception("Server tidak merespons dalam batas waktu. Coba lagi beberapa saat.", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new Exception("Permintaan dibatalkan.", e);
        } catch (IOException e) {
            throw new Exception("Gagal berkomunikasi dengan server: "
                    + (e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName()), e);
        }
    }
}
