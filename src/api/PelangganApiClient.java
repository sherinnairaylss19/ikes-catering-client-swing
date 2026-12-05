package api;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import model.Pelanggan;

public class PelangganApiClient {
    private static final String BASE_URL = "http://localhost/ikes-catering-application-php/public/pelanggan";
    private final HttpClient client = HttpClient.newHttpClient();
    private final Gson gson = new Gson();

    public List<Pelanggan> findAll() throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL))
                .GET()
                .build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        checkStatus(response);
        ApiResponse<List<Pelanggan>> apiResp = gson.fromJson(response.body(),
                new TypeToken<ApiResponse<List<Pelanggan>>>() {
                }.getType());
        if (apiResp == null) {
            throw new Exception("Respons kosong dari server");
        }
        if (!apiResp.success) {
            throw new Exception(apiResp.message);
        }
        return apiResp.data;
    }

    public void create(Pelanggan p) throws Exception {
        String json = gson.toJson(p);
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        System.out.println("Raw response:\n" + response.body());
        handleResponse(response);
    }

    public void update(Pelanggan p) throws Exception {
        String json = gson.toJson(p);
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/" + p.getId()))
                .header("Content-Type", "application/json")
                .PUT(HttpRequest.BodyPublishers.ofString(json))
                .build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        System.out.println("Raw response:\n" + response.body());
        handleResponse(response);
    }

    public void delete(int id) throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/" + id))
                .DELETE()
                .build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        System.out.println("Raw response:\n" + response.body());
        handleResponse(response);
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

    private void handleResponse(HttpResponse<String> response) throws Exception {
        checkStatus(response);
        ApiResponse<?> apiResp = gson.fromJson(response.body(), ApiResponse.class);
        if (apiResp == null) {
            throw new Exception("Respons kosong dari server");
        }
        if (!apiResp.success) {
            throw new Exception(apiResp.message);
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
