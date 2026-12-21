package api;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;

import config.AppConfig;
import model.KategoriPaket;

public class KategoriPaketApiClient {
    private static final String RESOURCE = "kategori-paket";

    private String url() {
        return AppConfig.endpoint(RESOURCE);
    }

    public List<KategoriPaket> findAll() throws Exception {
        var request = ApiSupport.request(url()).GET().build();
        ApiSupport.Envelope<List<KategoriPaket>> resp = ApiSupport.send(request,
                new TypeToken<ApiSupport.Envelope<List<KategoriPaket>>>() {
                }.getType());
        return resp.data != null ? resp.data : new ArrayList<>();
    }

    /** Menambah kategori. Body memuat bentuk model (camelCase) dan field snake_case milik PUT. */
    public void create(KategoriPaket k) throws Exception {
        JsonObject body = ApiSupport.gson().toJsonTree(k).getAsJsonObject();
        for (Map.Entry<String, Object> e : snakeCaseBody(k).entrySet()) {
            if (e.getValue() != null) {
                body.add(e.getKey(), ApiSupport.gson().toJsonTree(e.getValue()));
            }
        }
        var request = ApiSupport.jsonRequest(url())
                .POST(java.net.http.HttpRequest.BodyPublishers.ofString(body.toString()))
                .build();
        ApiSupport.send(request, new TypeToken<ApiSupport.Envelope<Object>>() {
        }.getType());
    }

    public void update(KategoriPaket k) throws Exception {
        String json = ApiSupport.gson().toJson(snakeCaseBody(k));
        var request = ApiSupport.jsonRequest(url() + "/" + k.getId())
                .PUT(java.net.http.HttpRequest.BodyPublishers.ofString(json))
                .build();
        ApiSupport.send(request, new TypeToken<ApiSupport.Envelope<Object>>() {
        }.getType());
    }

    public void delete(int id) throws Exception {
        var request = ApiSupport.request(url() + "/" + id).DELETE().build();
        ApiSupport.send(request, new TypeToken<ApiSupport.Envelope<Object>>() {
        }.getType());
    }

    private Map<String, Object> snakeCaseBody(KategoriPaket k) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("kode_kategori", k.getKodeKategori());
        body.put("nama_kategori", k.getNamaKategori());
        body.put("deskripsi", k.getDeskripsi());
        body.put("aktif", k.isAktif());
        return body;
    }
}
