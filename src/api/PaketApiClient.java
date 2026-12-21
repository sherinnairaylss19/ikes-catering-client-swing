package api;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;

import config.AppConfig;
import model.Paket;

public class PaketApiClient {
    private static final String RESOURCE = "paket";

    private String url() {
        return AppConfig.endpoint(RESOURCE);
    }

    public List<Paket> findAll() throws Exception {
        var request = ApiSupport.request(url()).GET().build();
        ApiSupport.Envelope<List<Paket>> resp = ApiSupport.send(request,
                new TypeToken<ApiSupport.Envelope<List<Paket>>>() {
                }.getType());
        return resp.data != null ? resp.data : new ArrayList<>();
    }

    /**
     * Menambah paket. Selain bentuk JSON model (camelCase, sesuai kontrak POST), body juga
     * memuat field snake_case yang sama dengan PUT, termasuk {@code kategori_id}, sehingga
     * kategori yang dipilih di dialog selalu sampai ke server.
     */
    public void create(Paket p) throws Exception {
        JsonObject body = ApiSupport.gson().toJsonTree(p).getAsJsonObject();
        for (Map.Entry<String, Object> e : snakeCaseBody(p).entrySet()) {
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

    public void update(Paket p) throws Exception {
        String json = ApiSupport.gson().toJson(snakeCaseBody(p));
        var request = ApiSupport.jsonRequest(url() + "/" + p.getId())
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

    private Map<String, Object> snakeCaseBody(Paket p) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("kategori_id", p.getKategoriId());
        body.put("kode_paket", p.getKodePaket());
        body.put("nama_paket", p.getNamaPaket());
        body.put("harga", p.getHarga());
        body.put("satuan", p.getSatuan());
        body.put("deskripsi", p.getDeskripsi());
        body.put("tersedia", p.isTersedia());
        return body;
    }
}
