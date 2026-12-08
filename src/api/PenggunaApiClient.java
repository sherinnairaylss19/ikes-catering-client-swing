package api;

import java.lang.reflect.Type;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import model.Pengguna;

public class PenggunaApiClient {
    private static final String BASE_URL = "http://localhost/ikes-catering-application-php/public/pengguna";
    private final HttpClient client = HttpClient.newHttpClient();
    private final Gson gson = new Gson();

    public List<Pengguna> findAll() throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL))
                .GET()
                .build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        Type type = new TypeToken<ApiResponse<List<Pengguna>>>() {
        }.getType();
        ApiResponse<List<Pengguna>> resp = parse(response, type);
        return resp.data != null ? resp.data : new ArrayList<>();
    }

    /** Menambah pengguna baru. Password wajib diisi. */
    public void create(Pengguna p, String password) throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(toJson(p, password)))
                .build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        parse(response, new TypeToken<ApiResponse<Object>>() {
        }.getType());
    }

    /** Mengubah pengguna. Jika password null atau kosong, password lama tidak diubah. */
    public void update(Pengguna p, String password) throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/" + p.getId()))
                .header("Content-Type", "application/json")
                .PUT(HttpRequest.BodyPublishers.ofString(toJson(p, password)))
                .build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        parse(response, new TypeToken<ApiResponse<Object>>() {
        }.getType());
    }

    public void delete(int id) throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/" + id))
                .DELETE()
                .build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        parse(response, new TypeToken<ApiResponse<Object>>() {
        }.getType());
    }

    private String toJson(Pengguna p, String password) {
        Map<String, Object> body = new HashMap<>();
        body.put("username", p.getUsername());
        body.put("nama_lengkap", p.getNamaLengkap());
        body.put("id_role", p.getIdRole());
        body.put("aktif", p.isAktif());
        if (password != null && !password.isEmpty()) {
            body.put("password", password);
        }
        return gson.toJson(body);
    }

    /** Membaca respons dan melempar Exception dengan pesan dari server bila gagal. */
    private <T> ApiResponse<T> parse(HttpResponse<String> response, Type type) throws Exception {
        int status = response.statusCode();
        ApiResponse<T> resp = null;
        try {
            resp = gson.fromJson(response.body(), type);
        } catch (Exception ignored) {
            // isi respons bukan JSON, ditangani di bawah
        }
        if (resp == null) {
            throw new Exception("Respons server tidak valid (HTTP " + status + ")");
        }
        boolean httpOk = status >= 200 && status < 300;
        if (!httpOk || !resp.success) {
            throw new Exception(resp.message != null ? resp.message : "Permintaan gagal (HTTP " + status + ")");
        }
        return resp;
    }

    private static class ApiResponse<T> {
        boolean success;
        String message;
        T data;
    }
}
