package api;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import com.google.gson.reflect.TypeToken;

import config.AppConfig;
import model.LaporanItem;

public class LaporanApiClient {
    private static final String RESOURCE = "laporan";

    public List<LaporanItem> fetchLaporan(String jenis, String tanggalMulai, String tanggalAkhir) throws Exception {
        String query = String.format("?jenis=%s&dari=%s&sampai=%s",
                URLEncoder.encode(jenis, StandardCharsets.UTF_8),
                URLEncoder.encode(tanggalMulai, StandardCharsets.UTF_8),
                URLEncoder.encode(tanggalAkhir, StandardCharsets.UTF_8));

        var request = ApiSupport.request(AppConfig.endpoint(RESOURCE) + query).GET().build();
        ApiSupport.Envelope<List<LaporanItem>> resp = ApiSupport.send(request,
                new TypeToken<ApiSupport.Envelope<List<LaporanItem>>>() {
                }.getType());
        return resp.data != null ? resp.data : new ArrayList<>();
    }
}
