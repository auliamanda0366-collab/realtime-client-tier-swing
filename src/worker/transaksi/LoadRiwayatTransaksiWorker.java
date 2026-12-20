package worker.transaksi;

import javax.swing.SwingWorker;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.CancellationException;
import java.util.function.Consumer;

import com.google.gson.JsonElement;

import api.TransaksiApiClient;

public class LoadRiwayatTransaksiWorker
        extends SwingWorker<JsonElement, Void> {

    private final TransaksiApiClient apiClient;

    private final Consumer<JsonElement> onSuccess;

    private final Consumer<String> onError;

    private final String keyword;

    private final String jenis;

    private final Integer bulan;

    private final Integer tahun;

    private final int page;

    private final int limit;

    // =========================================
    // CONSTRUCTOR TANPA FILTER
    // =========================================

    public LoadRiwayatTransaksiWorker(
            TransaksiApiClient apiClient,
            Consumer<JsonElement> onSuccess,
            Consumer<String> onError) {

        this(
                apiClient,
                "",
                "semua",
                null,
                null,
                1,
                100,
                onSuccess,
                onError
        );
    }

    // =========================================
    // CONSTRUCTOR DENGAN FILTER
    // =========================================

    public LoadRiwayatTransaksiWorker(
            TransaksiApiClient apiClient,
            String keyword,
            String jenis,
            Integer bulan,
            Integer tahun,
            int page,
            int limit,
            Consumer<JsonElement> onSuccess,
            Consumer<String> onError) {

        this.apiClient = apiClient;

        this.keyword = keyword;

        this.jenis = jenis;

        this.bulan = bulan;

        this.tahun = tahun;

        this.page = page;

        this.limit = limit;

        this.onSuccess = onSuccess;

        this.onError = onError;
    }

    // =========================================
    // MENGAMBIL RIWAYAT DI BACKGROUND
    // =========================================

    @Override
    protected JsonElement doInBackground()
            throws Exception {

        return apiClient.filterRiwayat(
                keyword,
                jenis,
                bulan,
                tahun,
                page,
                limit
        );
    }

    // =========================================
    // PROSES SETELAH BACKGROUND SELESAI
    // =========================================

    @Override
    protected void done() {

        try {

            JsonElement result = get();

            if (onSuccess != null) {

                onSuccess.accept(result);
            }

        } catch (CancellationException e) {

            System.out.println(
                    "Pemuatan riwayat transaksi dibatalkan"
            );

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

            if (onError != null) {

                onError.accept(
                        "Pemuatan riwayat transaksi terhenti"
                );
            }

        } catch (ExecutionException e) {
            e.printStackTrace();

            Throwable cause = e.getCause();

            String message = cause != null
                    ? cause.getMessage()
                    : e.getMessage();

            if (message == null || message.isBlank()) {

                message =
                        "Gagal mengambil riwayat transaksi";
            }

            if (onError != null) {

                onError.accept(message);
            }
        }
    }
}