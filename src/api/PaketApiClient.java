package api;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.HashMap;
import java.util.List;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import model.Paket;

public class PaketApiClient {
    private static final String BASE_URL = "http://localhost/ikes-catering-application-php/public/paket";
    private final HttpClient client = HttpClient.newHttpClient();
    private final Gson gson = new Gson();

    public List<Paket> findAll() throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL))
                .GET()
                .build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            throw new RuntimeException("HTTP " + response.statusCode() + ": " + extractErrorMessage(response.body()));
        }
        ApiResponse<List<Paket>> apiResp = gson.fromJson(response.body(),
                new TypeToken<ApiResponse<List<Paket>>>() {
                }.getType());
        if (apiResp == null) {
            throw new Exception("Respons kosong dari server");
        }
        if (!apiResp.success) {
            throw new Exception(apiResp.message);
        }
        return apiResp.data;
    }

    public void create(Paket p) throws Exception {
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

    public void update(Paket p) throws Exception {
        var requestBody = new HashMap<String, Object>();
        requestBody.put("kategori_id", p.getKategoriId());
        requestBody.put("kode_paket", p.getKodePaket());
        requestBody.put("nama_paket", p.getNamaPaket());
        requestBody.put("harga", p.getHarga());
        requestBody.put("satuan", p.getSatuan());
        requestBody.put("deskripsi", p.getDeskripsi());
        requestBody.put("tersedia", p.isTersedia());
        String json = gson.toJson(requestBody);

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

    private void handleResponse(HttpResponse<String> response) throws Exception {
        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            throw new RuntimeException("HTTP " + response.statusCode() + ": " + extractErrorMessage(response.body()));
        }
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