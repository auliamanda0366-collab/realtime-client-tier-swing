package api;

import java.lang.reflect.Type;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import model.Anggota;

public class AnggotaApiClient {
    private static final String ENDPOINT = ApiConfig.BASE_URL + "/anggota";

    private final HttpClient client = HttpClient.newBuilder()
        .connectTimeout(Duration.ofSeconds(5))
        .build();
    private final Gson gson = new Gson();

    public ApiResponse.PagedResult<Anggota> findAll(String q, String prodi, int limit) throws Exception {
        StringBuilder url = new StringBuilder(ENDPOINT)
            .append("?limit=").append(limit);

        if (q != null && !q.isBlank()) {
            url.append("&q=").append(encode(q.trim()));
        }
        if (prodi != null && !prodi.isBlank() && !prodi.equalsIgnoreCase("Semua prodi")) {
            url.append("&prodi=").append(encode(prodi.trim()));
        }

        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(url.toString()))
            .timeout(Duration.ofSeconds(10))
            .GET()
            .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        ensureSuccessStatus(response);

        Type type = new TypeToken<ApiResponse<List<Anggota>>>() {}.getType();
        ApiResponse<List<Anggota>> apiResp = gson.fromJson(response.body(), type);
        if (apiResp == null || !apiResp.success) {
            throw new Exception(apiResp != null && apiResp.message != null
                ? apiResp.message
                : "Gagal mengambil data anggota.");
        }

        List<Anggota> rows = apiResp.data != null ? apiResp.data : List.of();
        int total = apiResp.total != null ? apiResp.total : rows.size();
        return new ApiResponse.PagedResult<>(rows, total);
    }

    public Anggota create(Anggota anggota) throws Exception {
        String json = gson.toJson(toPayload(anggota));
        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(ENDPOINT))
            .timeout(Duration.ofSeconds(10))
            .header("Content-Type", "application/json")
            .POST(HttpRequest.BodyPublishers.ofString(json))
            .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        ensureSuccessStatus(response);

        Type type = new TypeToken<ApiResponse<Anggota>>() {}.getType();
        ApiResponse<Anggota> apiResp = gson.fromJson(response.body(), type);
        if (apiResp == null || !apiResp.success) {
            throw new Exception(apiResp != null && apiResp.message != null
                ? apiResp.message
                : "Gagal menambahkan anggota.");
        }
        return apiResp.data;
    }

    public Anggota update(Anggota anggota) throws Exception {
        String json = gson.toJson(toPayload(anggota));
        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(ENDPOINT + "/" + anggota.getIdAnggota()))
            .timeout(Duration.ofSeconds(10))
            .header("Content-Type", "application/json")
            .PUT(HttpRequest.BodyPublishers.ofString(json))
            .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        ensureSuccessStatus(response);

        Type type = new TypeToken<ApiResponse<Anggota>>() {}.getType();
        ApiResponse<Anggota> apiResp = gson.fromJson(response.body(), type);
        if (apiResp == null || !apiResp.success) {
            throw new Exception(apiResp != null && apiResp.message != null
                ? apiResp.message
                : "Gagal memperbarui data anggota.");
        }
        return apiResp.data;
    }

    public void delete(long idAnggota) throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(ENDPOINT + "/" + idAnggota))
            .timeout(Duration.ofSeconds(10))
            .DELETE()
            .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        ensureSuccessStatus(response);

        ApiResponse<?> apiResp = gson.fromJson(response.body(), ApiResponse.class);
        if (apiResp == null || !apiResp.success) {
            throw new Exception(apiResp != null && apiResp.message != null
                ? apiResp.message
                : "Gagal menghapus anggota.");
        }
    }

    private Map<String, Object> toPayload(Anggota a) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("nim", a.getNim());
        payload.put("nama", a.getNama());
        payload.put("email", a.getEmail());
        payload.put("program_studi", a.getProgramStudi());
        payload.put("no_telepon", emptyToNull(a.getNoTelepon()));
        payload.put("alamat", emptyToNull(a.getAlamat()));
        payload.put("status", a.getStatus());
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
