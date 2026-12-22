package api;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import model.Pesanan;

public class PesananApiClient {
    private static final String BASE_URL = "http://localhost/ikes-catering-application-php/public/pesanan";
    private final HttpClient client = HttpClient.newHttpClient();
    private final Gson gson = new Gson();

    /** Hasil satu halaman riwayat pesanan. */
    public static class PesananPage {
        public List<Pesanan> items;
        public int page;
        public int limit;
        public long total;
    }

    public PesananPage findPage(int page, int limit, String keyword, String status) throws Exception {
        String query = String.format("?page=%d&limit=%d&q=%s&status=%s",
                page, limit,
                URLEncoder.encode(keyword != null ? keyword : "", StandardCharsets.UTF_8),
                URLEncoder.encode(status != null ? status : "", StandardCharsets.UTF_8));

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + query))
                .GET()
                .build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        checkStatus(response);
        ApiResponse<PesananPage> apiResp = gson.fromJson(response.body(),
                new TypeToken<ApiResponse<PesananPage>>() {
                }.getType());
        if (apiResp == null) {
            throw new Exception("Respons kosong dari server");
        }
        if (!apiResp.success) {
            throw new Exception(apiResp.message);
        }
        return apiResp.data;
    }

    public Pesanan findById(long id) throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/" + id))
                .GET()
                .build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        checkStatus(response);
        ApiResponse<Pesanan> apiResp = gson.fromJson(response.body(),
                new TypeToken<ApiResponse<Pesanan>>() {
                }.getType());
        if (apiResp == null) {
            throw new Exception("Respons kosong dari server");
        }
        if (!apiResp.success) {
            throw new Exception(apiResp.message);
        }
        return apiResp.data;
    }

    /** Membuat pesanan baru beserta detailnya. Mengembalikan pesanan hasil hitung ulang server. */
    public Pesanan create(Pesanan p) throws Exception {
        String json = gson.toJson(p);
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        System.out.println("Raw response:\n" + response.body());
        checkStatus(response);
        ApiResponse<Pesanan> apiResp = gson.fromJson(response.body(),
                new TypeToken<ApiResponse<Pesanan>>() {
                }.getType());
        if (apiResp == null) {
            throw new Exception("Respons kosong dari server");
        }
        if (!apiResp.success) {
            throw new Exception(apiResp.message);
        }
        return apiResp.data;
    }

    public void updateStatus(long id, String status) throws Exception {
        var body = new HashMap<String, Object>();
        body.put("status_pesanan", status);
        String json = gson.toJson(body);
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/" + id + "/status"))
                .header("Content-Type", "application/json")
                .PUT(HttpRequest.BodyPublishers.ofString(json))
                .build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        System.out.println("Raw response:\n" + response.body());
        checkStatus(response);
        ApiResponse<?> apiResp = gson.fromJson(response.body(), ApiResponse.class);
        if (apiResp == null) {
            throw new Exception("Respons kosong dari server");
        }
        if (!apiResp.success) {
            throw new Exception(apiResp.message);
        }
    }

    public void bayar(long id, java.math.BigDecimal jumlah) throws Exception {
        var body = new HashMap<String, Object>();
        body.put("jumlah_bayar", jumlah);
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/" + id + "/bayar"))
                .header("Content-Type", "application/json")
                .PUT(HttpRequest.BodyPublishers.ofString(gson.toJson(body)))
                .build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        checkStatus(response);
    }

    private static class ApiResponse<T> {
        boolean success;
        T data;
        String message;
    }

    private void checkStatus(HttpResponse<String> response) {
        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            throw new RuntimeException("HTTP " + response.statusCode() + ": " + extractErrorMessage(response.body()));
        }
    }

    private String extractErrorMessage(String body) {
        try {
            ApiResponse<?> resp = gson.fromJson(body, ApiResponse.class);
            return resp != null && resp.message != null ? resp.message : "Unknown server error";
        } catch (Exception e) {
            return "Server returned invalid response: " + body;
        }
    }
}