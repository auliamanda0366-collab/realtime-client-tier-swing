package api;

import java.lang.reflect.Type;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.google.gson.Gson;
import com.google.gson.annotations.SerializedName;
import com.google.gson.reflect.TypeToken;

import model.Buku;
import model.OptionItem;

public class BukuApiClient {
    private static final String BUKU_ENDPOINT = ApiConfig.BASE_URL + "/buku";
    private static final String KATEGORI_ENDPOINT = ApiConfig.BASE_URL + "/kategori";
    private static final String PENERBIT_ENDPOINT = ApiConfig.BASE_URL + "/penerbit";

    private final HttpClient client = HttpClient.newBuilder()
        .connectTimeout(Duration.ofSeconds(5))
        .build();
    private final Gson gson = new Gson();

    private static class KategoriDto {
        @SerializedName("id_kategori")
        long idKategori;
        @SerializedName("nama_kategori")
        String namaKategori;
    }

    private static class PenerbitDto {
        @SerializedName("id_penerbit")
        long idPenerbit;
        @SerializedName("nama_penerbit")
        String namaPenerbit;
    }

    public ApiResponse.PagedResult<Buku> findAll(String q, Long idKategori, int limit) throws Exception {
        StringBuilder url = new StringBuilder(BUKU_ENDPOINT)
            .append("?limit=").append(limit);

        if (q != null && !q.isBlank()) {
            url.append("&q=").append(encode(q.trim()));
        }
        if (idKategori != null && idKategori > 0) {
            url.append("&id_kategori=").append(idKategori);
        }

        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(url.toString()))
            .timeout(Duration.ofSeconds(10))
            .GET()
            .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        ensureSuccessStatus(response);

        Type type = new TypeToken<ApiResponse<List<Buku>>>() {}.getType();
        ApiResponse<List<Buku>> apiResp = gson.fromJson(response.body(), type);
        if (apiResp == null || !apiResp.success) {
            throw new Exception(apiResp != null && apiResp.message != null
                ? apiResp.message
                : "Gagal mengambil data buku.");
        }

        List<Buku> rows = apiResp.data != null ? apiResp.data : List.of();
        int total = apiResp.total != null ? apiResp.total : rows.size();
        return new ApiResponse.PagedResult<>(rows, total);
    }

    public List<OptionItem> getKategoriList() throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(KATEGORI_ENDPOINT))
            .timeout(Duration.ofSeconds(10))
            .GET()
            .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        ensureSuccessStatus(response);

        Type type = new TypeToken<ApiResponse<List<KategoriDto>>>() {}.getType();
        ApiResponse<List<KategoriDto>> apiResp = gson.fromJson(response.body(), type);
        if (apiResp == null || !apiResp.success) {
            throw new Exception("Gagal mengambil daftar kategori.");
        }

        List<OptionItem> items = new ArrayList<>();
        if (apiResp.data != null) {
            for (KategoriDto dto : apiResp.data) {
                items.add(new OptionItem(dto.idKategori, dto.namaKategori));
            }
        }
        return items;
    }

    public List<OptionItem> getPenerbitList() throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(PENERBIT_ENDPOINT))
            .timeout(Duration.ofSeconds(10))
            .GET()
            .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        ensureSuccessStatus(response);

        Type type = new TypeToken<ApiResponse<List<PenerbitDto>>>() {}.getType();
        ApiResponse<List<PenerbitDto>> apiResp = gson.fromJson(response.body(), type);
        if (apiResp == null || !apiResp.success) {
            throw new Exception("Gagal mengambil daftar penerbit.");
        }

        List<OptionItem> items = new ArrayList<>();
        if (apiResp.data != null) {
            for (PenerbitDto dto : apiResp.data) {
                items.add(new OptionItem(dto.idPenerbit, dto.namaPenerbit));
            }
        }
        return items;
    }

    public Buku create(Buku buku) throws Exception {
        String json = gson.toJson(toPayload(buku));
        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(BUKU_ENDPOINT))
            .timeout(Duration.ofSeconds(10))
            .header("Content-Type", "application/json")
            .POST(HttpRequest.BodyPublishers.ofString(json))
            .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        ensureSuccessStatus(response);

        Type type = new TypeToken<ApiResponse<Buku>>() {}.getType();
        ApiResponse<Buku> apiResp = gson.fromJson(response.body(), type);
        if (apiResp == null || !apiResp.success) {
            throw new Exception(apiResp != null && apiResp.message != null
                ? apiResp.message
                : "Gagal menambahkan buku.");
        }
        return apiResp.data;
    }

    public Buku update(Buku buku) throws Exception {
        String json = gson.toJson(toPayload(buku));
        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(BUKU_ENDPOINT + "/" + buku.getIdBuku()))
            .timeout(Duration.ofSeconds(10))
            .header("Content-Type", "application/json")
            .PUT(HttpRequest.BodyPublishers.ofString(json))
            .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        ensureSuccessStatus(response);

        Type type = new TypeToken<ApiResponse<Buku>>() {}.getType();
        ApiResponse<Buku> apiResp = gson.fromJson(response.body(), type);
        if (apiResp == null || !apiResp.success) {
            throw new Exception(apiResp != null && apiResp.message != null
                ? apiResp.message
                : "Gagal memperbarui data buku.");
        }
        return apiResp.data;
    }

    public void delete(long idBuku) throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(BUKU_ENDPOINT + "/" + idBuku))
            .timeout(Duration.ofSeconds(10))
            .DELETE()
            .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        ensureSuccessStatus(response);

        ApiResponse<?> apiResp = gson.fromJson(response.body(), ApiResponse.class);
        if (apiResp == null || !apiResp.success) {
            throw new Exception(apiResp != null && apiResp.message != null
                ? apiResp.message
                : "Gagal menghapus buku.");
        }
    }

    private Map<String, Object> toPayload(Buku b) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("kode_buku", b.getKodeBuku());
        payload.put("isbn", emptyToNull(b.getIsbn()));
        payload.put("judul", b.getJudul());
        payload.put("penulis", b.getPenulis());
        payload.put("id_penerbit", b.getIdPenerbit());
        payload.put("id_kategori", b.getIdKategori());
        payload.put("tahun_terbit", b.getTahunTerbit());
        payload.put("stok", b.getStok());
        payload.put("lokasi_rak", emptyToNull(b.getLokasiRak()));
        payload.put("deskripsi", emptyToNull(b.getDeskripsi()));
        return payload;
    }

    private String emptyToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }

    private void ensureSuccessStatus(HttpResponse<String> response) throws Exception {
        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            throw new Exception(extractErrorMessage(response));
        }
    }

    private String extractErrorMessage(HttpResponse<String> response) {
        try {
            ApiResponse<?> resp = gson.fromJson(response.body(), ApiResponse.class);
            if (resp != null && resp.message != null && !resp.message.isBlank()) {
                return resp.message;
            }
        } catch (Exception ignored) {
        }
        return "HTTP " + response.statusCode() + ": gagal menghubungi server.";
    }
}
