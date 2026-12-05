package api;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.List;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import model.LaporanItem;

public class LaporanApiClient {
    private static final String BASE_URL = "http://localhost/ikes-catering-application-php/public/laporan";
    private final HttpClient client = HttpClient.newHttpClient();
    private final Gson gson = new Gson();

    public List<LaporanItem> fetchLaporan(String jenis, String tanggalMulai, String tanggalAkhir) throws Exception {
        String query = String.format("?jenis=%s&dari=%s&sampai=%s",
                URLEncoder.encode(jenis, StandardCharsets.UTF_8),
                URLEncoder.encode(tanggalMulai, StandardCharsets.UTF_8),
                URLEncoder.encode(tanggalAkhir, StandardCharsets.UTF_8));

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + query))
                .GET()
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            throw new RuntimeException("HTTP " + response.statusCode() + ": Gagal mengambil laporan");
        }

        LaporanResponse resp = gson.fromJson(response.body(), new TypeToken<LaporanResponse>() {
        }.getType());
        if (resp == null || !resp.success) {
            throw new Exception(resp != null && resp.message != null ? resp.message : "Gagal memuat data laporan");
        }
        return resp.data;
    }

    private static class LaporanResponse {
        boolean success;
        List<LaporanItem> data;
        String message;
    }
}