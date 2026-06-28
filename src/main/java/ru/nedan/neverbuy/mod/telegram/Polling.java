package ru.nedan.neverbuy.mod.telegram;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.client.MinecraftClient;
import ru.nedan.neverbuy.NeverBuy;
import ru.nedan.neverbuy.annotation.Comment;
import ru.nedan.neverbuy.mod.Mod;
import ru.nedan.neverbuy.util.Configuration;

import java.io.File;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

@Comment("Основной класс для работы телеграма")
public class Polling extends Mod {

    public Polling() {
        super("telegram");
    }

    private Configuration telegramConfig;
    private List<Consumer<TelegramObject>> callbacks;
    private Queue<String> sendQueue;

    private HttpClient httpClient;

    private long updateOffset = 0;
    private ScheduledExecutorService executorService;

    @Override
    public void preLoad(MinecraftClient client, NeverBuy clientInstance) {
        super.preLoad(client, clientInstance);

        telegramConfig = Configuration.readFile(new File("telegram.json"), "{}");
        callbacks = new ArrayList<>();
        sendQueue = new ConcurrentLinkedQueue<>();

        httpClient = HttpClient.newBuilder()
                .version(HttpClient.Version.HTTP_2)
                .connectTimeout(Duration.ofSeconds(10))
                .build();

        executorService = Executors.newSingleThreadScheduledExecutor(
                t -> new Thread(t, "Telegram-Polling")
        );
    }

    @Override
    public void init(MinecraftClient client, NeverBuy clientInstance) {
        super.init(client, clientInstance);

        executorService.scheduleWithFixedDelay(this::_poll,
                0, 5, TimeUnit.SECONDS);

        executorService.scheduleWithFixedDelay(this::_flushQueue,
                0, 3, TimeUnit.SECONDS);
    }

    @Override
    public void destroy() {
        executorService.shutdownNow();
    }

    public void addCallback(Consumer<TelegramObject> callback) {
        if (!hasInit()) {
            _debug("Мод telegram не был запущен.");
            return;
        }

        callbacks.add(callback);
    }

    public void sendMessage(String text) {
        if (!hasInit()) {
            _debug("Мод telegram не был запущен.");
            return;
        }

        sendQueue.offer(text);
    }

    public void setToken(String token) {
        telegramConfig.set("token", token);
        telegramConfig.save();
    }

    public void setChatID(long chatID) {
        telegramConfig.set("chatID", chatID);
        telegramConfig.save();
    }

    public String getToken() {
        return telegramConfig.getString("token", "");
    }

    public long getChatID() {
        return telegramConfig.getLong("chatID", 0L);
    }

    private void _poll() {
        try {
            String token = telegramConfig.getString("token", "");

            if (token.isEmpty()) {
                return;
            }

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(
                            "https://api.telegram.org/bot" + token +
                                    "/getUpdates?offset=" + updateOffset +
                                    "&timeout=3"
                    ))
                    .GET()
                    .build();

            HttpResponse<String> response = httpClient.send(
                    request,
                    HttpResponse.BodyHandlers.ofString()
            );

            JsonObject root = JsonParser.parseString(response.body())
                    .getAsJsonObject();

            if (!root.get("ok").getAsBoolean()) {
                _debug("Telegram error: " + response.body());
                return;
            }

            JsonArray result = root.getAsJsonArray("result");

            for (JsonElement element : result) {
                JsonObject update = element.getAsJsonObject();

                updateOffset = update.get("update_id").getAsLong() + 1;

                if (!update.has("message")) {
                    continue;
                }

                JsonObject message = update.getAsJsonObject("message");

                if (!message.has("text")) {
                    continue;
                }

                TelegramObject telegramObject =
                        new TelegramObject(message.get("text").getAsString());

                callbacks.forEach(callback -> {
                    try {
                        callback.accept(telegramObject);
                    } catch (Exception e) {
                        _debug(e);
                    }
                });
            }

        } catch (Exception ex) {
            _debug(ex);
        }
    }

    private void _flushQueue() {
        try {
            String message = sendQueue.poll();

            if (message == null) {
                return;
            }

            _sendNow(message);
        } catch (Exception ex) {
            _debug(ex);
        }
    }

    private void _sendNow(String text) throws Exception {
        String token = telegramConfig.getString("token", "");
        long chatID = telegramConfig.getLong("chatID", 0L);

        if (token.isEmpty() || chatID == 0L) {
            return;
        }

        String body =
                "chat_id=" + chatID +
                        "&text=" + URLEncoder.encode(text, StandardCharsets.UTF_8);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(
                        "https://api.telegram.org/bot" + token + "/sendMessage"
                ))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();

        HttpResponse<String> response = httpClient.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );

        _debug("Telegram response: " + response.body());
    }
}
