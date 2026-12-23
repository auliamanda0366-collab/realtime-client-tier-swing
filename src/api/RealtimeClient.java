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

    private final Map<String, List<Runnable>> listeners = new ConcurrentHashMap<>();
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

    public void on(String event, Runnable callback) {
        listeners.computeIfAbsent(event, k -> new CopyOnWriteArrayList<>()).add(callback);
    }

    private void connect() {
        try {
            wsClient = new WebSocketClientHandler(new URI(ApiConfig.WS_URL), this::dispatch);
            wsClient.connect();
        } catch (Exception e) {
            System.err.println("WebSocket init failed: " + e.getMessage());
        }
    }

    private void dispatch(String rawMessage) {
        try {
            JsonObject obj = JsonParser.parseString(rawMessage).getAsJsonObject();
            String event = obj.has("event") && !obj.get("event").isJsonNull()
                ? obj.get("event").getAsString()
                : "";
            List<Runnable> callbacks = listeners.get(event);
            if (callbacks != null) {
                for (Runnable cb : callbacks) {
                    SwingUtilities.invokeLater(cb);
                }
            }
        } catch (Exception ignored) {
        }
    }
}
