package api;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Map;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

public class TransaksiApiClient {

    // URL sementara untuk PHP Development Server
    private static final String BASE_URL =
        "http://127.0.0.1:8000/?url=";

    private final HttpClient client =
        HttpClient.newBuilder()
                .version(HttpClient.Version.HTTP_1_1)
                .connectTimeout(Duration.ofSeconds(30))
                .build();

    private final Gson gson = new Gson();

    // =========================================
    // API PEMINJAMAN
    // =========================================

    public JsonElement findAllPeminjaman()
            throws Exception {

        return get("peminjaman");
    }

    public JsonElement findPeminjamanById(long id)
            throws Exception {

        return get("peminjaman/" + id);
    }

    public JsonElement createPeminjaman(
            Map<String, Object> data)
            throws Exception {

        return post("peminjaman", data);
    }

    // =========================================
    // API PENGEMBALIAN
    // =========================================

    public JsonElement findAllPengembalian()
            throws Exception {

        return get("pengembalian");
    }

    public JsonElement findPengembalianById(long id)
            throws Exception {

        return get("pengembalian/" + id);
    }

    public JsonElement createPengembalian(
            Map<String, Object> data)
            throws Exception {

        return post("pengembalian", data);
    }

    // =========================================
    // API RIWAYAT TRANSAKSI
    // =========================================

    public JsonElement findAllRiwayat()
            throws Exception {

        return get("riwayattransaksi");
    }

    public JsonElement findRiwayatById(long id)
            throws Exception {

        return get("riwayattransaksi/" + id);
    }

    // =========================================
    // FILTER RIWAYAT TRANSAKSI
    // =========================================

    public JsonElement filterRiwayat(
            String keyword,
            String jenis,
            Integer bulan,
            Integer tahun,
            int page,
            int limit)
            throws Exception {

        StringBuilder endpoint =
                new StringBuilder("riwayattransaksi");

        endpoint.append("&keyword=")
                .append(encode(keyword));

        endpoint.append("&jenis=")
                .append(encode(
                        jenis == null ? "semua" : jenis
                ));

        if (bulan != null) {

            endpoint.append("&bulan=")
                    .append(bulan);
        }

        if (tahun != null) {

            endpoint.append("&tahun=")
                    .append(tahun);
        }

        endpoint.append("&page=")
                .append(page);

        endpoint.append("&limit=")
                .append(limit);

        return get(endpoint.toString());
    }

    // =========================================
    // HTTP GET
    // =========================================

    private JsonElement get(String endpoint)
            throws Exception {

        HttpRequest request =
                HttpRequest.newBuilder()

                .uri(URI.create(BASE_URL + endpoint))

                .header("Accept", "application/json")

                .timeout(Duration.ofSeconds(60))

                .GET()

                .build();

        HttpResponse<String> response =
                client.send(
                        request,
                        HttpResponse.BodyHandlers.ofString()
                );

        return handleResponse(response);
    }

    // =========================================
    // HTTP POST
    // =========================================

    private JsonElement post(
            String endpoint,
            Map<String, Object> data)
            throws Exception {

        String json = gson.toJson(data);

        HttpRequest request =
                HttpRequest.newBuilder()

                .uri(URI.create(BASE_URL + endpoint))

                .header(
                        "Content-Type",
                        "application/json"
                )

                .header(
                        "Accept",
                        "application/json"
                )

                .timeout(Duration.ofSeconds(15))

                .POST(
                        HttpRequest.BodyPublishers
                                .ofString(json)
                )

                .build();

        HttpResponse<String> response =
                client.send(
                        request,
                        HttpResponse.BodyHandlers.ofString()
                );

        return handleResponse(response);
    }

    // =========================================
    // PENANGANAN RESPONSE API
    // =========================================

    private JsonElement handleResponse(
            HttpResponse<String> response)
            throws Exception {

        JsonObject result;

        try {

            result = gson.fromJson(
                    response.body(),
                    JsonObject.class
            );

        } catch (Exception e) {

            throw new Exception(
                    "HTTP " + response.statusCode()
                    + ": Response server bukan JSON valid",
                    e
            );
        }

        if (result == null) {

            throw new Exception(
                    "Response server kosong"
            );
        }

        String message = "Terjadi kesalahan pada server";

        if (result.has("message")
                && result.get("message").isJsonPrimitive()) {

            message = result.get("message").getAsString();
        }

        if (response.statusCode() < 200
                || response.statusCode() >= 300) {

            throw new Exception(
                    "HTTP " + response.statusCode()
                    + ": " + message
            );
        }

        if (!result.has("success")
                || !result.get("success").isJsonPrimitive()
                || !result.get("success").getAsBoolean()) {

            throw new Exception(message);
        }

        return result.get("data");
    }

    // =========================================
    // ENCODE PARAMETER URL
    // =========================================

    private String encode(String value) {

        return URLEncoder.encode(
                value == null ? "" : value,
                StandardCharsets.UTF_8
        );
    }
}