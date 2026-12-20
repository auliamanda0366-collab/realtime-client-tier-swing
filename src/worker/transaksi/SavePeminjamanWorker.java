package worker.transaksi;

import javax.swing.SwingWorker;

import java.util.Map;
import java.util.HashMap;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.CancellationException;
import java.util.function.Consumer;

import com.google.gson.JsonElement;

import api.TransaksiApiClient;

public class SavePeminjamanWorker
        extends SwingWorker<JsonElement, Void> {

    private final TransaksiApiClient apiClient;

    private final Map<String, Object> data;

    private final Consumer<JsonElement> onSuccess;

    private final Consumer<String> onError;

    // =========================================
    // CONSTRUCTOR
    // =========================================

    public SavePeminjamanWorker(
            TransaksiApiClient apiClient,
            Map<String, Object> data,
            Consumer<JsonElement> onSuccess,
            Consumer<String> onError) {

        this.apiClient = apiClient;

        this.data = new HashMap<>(data);

        this.onSuccess = onSuccess;

        this.onError = onError;
    }

    // =========================================
    // PROSES PENYIMPANAN DI BACKGROUND
    // =========================================

    @Override
    protected JsonElement doInBackground()
            throws Exception {

        return apiClient.createPeminjaman(data);
    }

    // =========================================
    // PROSES SETELAH PENYIMPANAN SELESAI
    // =========================================

    @Override
    protected void done() {

        try {

            JsonElement result = get();

            if (onSuccess != null) {

                onSuccess.accept(result);
            }

        } catch (CancellationException e) {

            if (onError != null) {

                onError.accept(
                        "Proses penyimpanan dibatalkan. "
                        + "Periksa status transaksi."
                );
            }

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

            if (onError != null) {

                onError.accept(
                        "Proses penyimpanan terhenti"
                );
            }

        } catch (ExecutionException e) {

            Throwable cause = e.getCause();

            String message = cause != null
                    ? cause.getMessage()
                    : e.getMessage();

            if (message == null || message.isBlank()) {

                message = "Gagal menyimpan peminjaman";
            }

            if (onError != null) {

                onError.accept(message);
            }
        }
    }
}