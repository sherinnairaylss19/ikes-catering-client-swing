package api;

import java.net.http.HttpRequest;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.google.gson.reflect.TypeToken;

import config.AppConfig;
import model.Pengguna;

public class PenggunaApiClient {
    private static final String RESOURCE = "pengguna";

    private String url() {
        return AppConfig.endpoint(RESOURCE);
    }

    public List<Pengguna> findAll() throws Exception {
        var request = ApiSupport.request(url()).GET().build();
        ApiSupport.Envelope<List<Pengguna>> resp = ApiSupport.send(request,
                new TypeToken<ApiSupport.Envelope<List<Pengguna>>>() {
                }.getType());
        return resp.data != null ? resp.data : new ArrayList<>();
    }

    /** Menambah pengguna baru. Password wajib diisi. */
    public void create(Pengguna p, String password) throws Exception {
        var request = ApiSupport.jsonRequest(url())
                .POST(HttpRequest.BodyPublishers.ofString(toJson(p, password)))
                .build();
        ApiSupport.send(request, new TypeToken<ApiSupport.Envelope<Object>>() {
        }.getType());
    }

    /** Mengubah pengguna. Jika password null atau kosong, password lama tidak diubah. */
    public void update(Pengguna p, String password) throws Exception {
        var request = ApiSupport.jsonRequest(url() + "/" + p.getId())
                .PUT(HttpRequest.BodyPublishers.ofString(toJson(p, password)))
                .build();
        ApiSupport.send(request, new TypeToken<ApiSupport.Envelope<Object>>() {
        }.getType());
    }

    public void delete(int id) throws Exception {
        var request = ApiSupport.request(url() + "/" + id).DELETE().build();
        ApiSupport.send(request, new TypeToken<ApiSupport.Envelope<Object>>() {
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
        return ApiSupport.gson().toJson(body);
    }
}
