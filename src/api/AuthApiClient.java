package api;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.HashMap;

import com.google.gson.Gson;

import model.User;

public class AuthApiClient {
    private static final String BASE_URL = "http://localhost/ikes-catering-application-php/public/auth/login";
    private final HttpClient client = HttpClient.newHttpClient();
    private final Gson gson = new Gson();

    public User login(String username, String password) throws Exception {
        var body = new HashMap<String, String>();
        body.put("username", username);
        body.put("password", password);
        String json = gson.toJson(body);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            throw new RuntimeException("HTTP " + response.statusCode() + ": Gagal login");
        }

        LoginResponse resp = gson.fromJson(response.body(), LoginResponse.class);
        if (resp == null) {
            throw new Exception("Respons kosong dari server");
        }
        if (!resp.success) {
            throw new Exception(resp.message != null ? resp.message : "Username atau password salah");
        }
        return resp.data;
    }

    private static class LoginResponse {
        boolean success;
        User data;
        String message;
    }
}