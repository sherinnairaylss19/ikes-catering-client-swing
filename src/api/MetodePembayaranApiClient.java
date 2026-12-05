package api;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import model.MetodePembayaran;

public class MetodePembayaranApiClient {
    private static final String BASE_URL = "http://localhost/ikes-catering-application-php/public/metode-pembayaran";
    private final HttpClient client = HttpClient.newHttpClient();
    private final Gson gson = new Gson();

    public List<MetodePembayaran> findAll() throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL))
                .GET()
                .build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            throw new RuntimeException("HTTP " + response.statusCode() + ": " + extractErrorMessage(response.body()));
        }
        ApiResponse<List<MetodePembayaran>> apiResp = gson.fromJson(response.body(),
                new TypeToken<ApiResponse<List<MetodePembayaran>>>() {
                }.getType());
        if (apiResp == null) {
            throw new Exception("Respons kosong dari server");
        }
        if (!apiResp.success) {
            throw new Exception(apiResp.message);
        }
        return apiResp.data;
    }

    private static class ApiResponse<T> {
        boolean success;
        T data;
        String message;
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