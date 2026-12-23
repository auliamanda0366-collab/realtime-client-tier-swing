package api;

import java.net.URI;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

import javax.swing.SwingUtilities;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

public final class RealtimeClient {

    private static RealtimeClient instance;

    private final Map<String, List<Runnable>> listeners =
            new ConcurrentHashMap<>();

    private WebSocketClientHandler wsClient;

    private RealtimeClient() {
        connect();
    }

    public static synchronized RealtimeClient getInstance() {
        if (instance == null) {
            instance = new RealtimeClient();
        }
        return instance;
    }

    private void connect() {
        try {
            URI uri = new URI(ApiConfig.WS_URL);

            wsClient = new WebSocketClientHandler(
                    uri,
                    this::dispatch
            );

            wsClient.connect();

        } catch (Exception e) {
            System.err.println(
                    "WebSocket init failed: " + e.getMessage()
            );
        }
    }

    public void on(String event, Runnable callback) {
        listeners.computeIfAbsent(
                event,
                key -> new CopyOnWriteArrayList<>()
        ).add(callback);
    }

    private void dispatch(String rawMessage) {
        try {
            System.out.println(
                    "Pesan WebSocket diterima: " + rawMessage
            );

            JsonObject obj = JsonParser
                    .parseString(rawMessage)
                    .getAsJsonObject();

            String event = obj.has("event")
                    && !obj.get("event").isJsonNull()
                    ? obj.get("event").getAsString()
                    : "";

            System.out.println("Event diterima: " + event);

            List<Runnable> callbacks = listeners.get(event);

            if (callbacks != null) {
                for (Runnable callback : callbacks) {
                    SwingUtilities.invokeLater(callback);
                }
            } else {
                System.out.println(
                        "Belum ada listener untuk event: " + event
                );
            }

        } catch (Exception e) {
            System.err.println(
                    "Gagal memproses pesan WebSocket: "
                    + e.getMessage()
            );
        }
    }
}
