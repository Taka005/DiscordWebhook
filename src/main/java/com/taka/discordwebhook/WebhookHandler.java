package com.taka.discordwebhook;

import com.taka.discordwebhook.config.Config;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Objects;
import java.util.concurrent.ExecutorService;
import java.util.regex.Pattern;

public class WebhookHandler {
    private static final Duration timeout = Duration.ofSeconds(15);
    private static HttpClient httpClient;

    private static boolean warnedWebhookInvalid = false;
    private static final Pattern webhookRegexPattern = Pattern.compile("http.://discord\\.com/api/webhooks/.*/.*",
            Pattern.CASE_INSENSITIVE);

    public static void init(ExecutorService threadExecutor) {
        httpClient = HttpClient.newBuilder().executor(threadExecutor).build();
    }

    public static String assembleMessage(String message, String username, int color) {
        if (message.isBlank()) {
            return "";
        } else if (Config.WEBHOOK_MODE.equalsIgnoreCase("embed")) {
            return assembleEmbed(message, username, color);
        } else if (Config.WEBHOOK_MODE.equalsIgnoreCase("list")) {
            return assembleList(message, username);
        }
        return String.format("{\"content\":\"%s\", \"username\":\"%s\"}", message, username);
    }

    public static String assembleMessage(String message, String username, int color, String uuid) {
        if (message.isBlank()) {
            return "";
        } else if (Config.WEBHOOK_MODE.equalsIgnoreCase("embed")) {
            return assembleEmbed(message, username, color, uuid);
        } else if (Config.WEBHOOK_MODE.equalsIgnoreCase("list")) {
            return assembleList(message, username);
        }

        return String.format("{\"content\":\"%s\", \"username\":\"%s\", \"avatar_url\":\"%s\"}", message, username, String.format(Config.USER_AVATAR_URL, uuid));
    }

    static String assembleEmbed(String message, String username, int color) {
        return String.format("{ \"content\": null, \"embeds\": [ { \"description\": \"%s\", \"color\": %s } ], \"username\": \"%s\" }", message, color, username);
    }

    static String assembleEmbed(String message, String username, int color, String uuid) {
        return String.format("{ \"content\": null, \"embeds\": [ { \"description\": \"%s\", \"color\": %s } ], \"username\": \"%s\", \"avatar_url\": \"%s\" }", message, color, username, String.format(Config.USER_AVATAR_URL, uuid));
    }

    static String assembleList(String message, String username) {
        return String.format("{\"content\":\"%s\", \"username\":\"%s\"}", String.format(Config.CLASSIC_MESSAGE_FORMAT, username, message), Config.SERVER_NAME);
    }

    public static void post(String data) {
        post(data, false);
    }

    public static void post(String data, boolean awaitCompletion) {
        if (data.isBlank()) return;
        String uri = Config.WEBHOOK_URI;

        if (Objects.equals(uri, "") || !webhookRegexPattern.matcher(uri).find()) {
            if (!warnedWebhookInvalid) {
                Main.LOGGER.error("Invalid Webhook URL");
                warnedWebhookInvalid = true;
            }
            return;
        }

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(uri))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(data))
                .timeout(timeout)
                .build();

        var future = httpClient.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenAccept(response -> {
                    if (response.statusCode() >= 400) {
                        Main.LOGGER.error("Discord Webhook Error ({}): {}", response.statusCode(), response.body());
                    }
                })
                .exceptionally(ex -> {
                    Main.LOGGER.error("Failed to send webhook", ex);
                    return null;
                });

        if (awaitCompletion) {
            try {
                future.get(5, java.util.concurrent.TimeUnit.SECONDS);
            } catch (Exception e) {
                Main.LOGGER.error("Timed out or interrupted while waiting for shutdown webhook", e);
            }
        }
    }
}