package com.taka.discordwebhook.config;

import com.taka.discordwebhook.Main;
import java.nio.file.Path;

public class Config {
    public static String WEBHOOK_URI;
    public static String SERVER_NAME;
    public static String USER_AVATAR_URL;

    public static String WEBHOOK_MODE;
    public static String CLASSIC_MESSAGE_FORMAT;

    public static boolean EVENT_PLAYER_MESSAGE_ENABLED;

    public static boolean EVENT_SERVER_STARTING_ENABLED;

    public static boolean EVENT_SERVER_STOPPING_ENABLED;

    public static void init(Path path) {
        SimpleConfig config = SimpleConfig.of("discordwebhook", path).provider((String name) -> DefaultConfig.DEFAULTCONFIG).request();

        init(config.getOrDefault("webhook-uri", ""), config.getOrDefault("server-webhook-name", "Server"), config.getOrDefault("user-avatar-url", "https://mc-heads.net/avatar/%s"),
                verifyWebhookMode(config.getOrDefault("webhook-mode", "message")), config.getOrDefault("list-message-format", "%s > %s"), config.getOrDefault("event-player-message-enabled", true),
                config.getOrDefault("event-server-starting-enabled",  false),
                config.getOrDefault("event-server-stopping-enabled", false));
    }

    public static void init(String webhookURI, String serverName, String userAvatarUrl, String webhookMode, String classicMessageFormat, boolean eventPlayerMessageEnabled, boolean eventServerStartingEnabled, boolean eventServerStoppingEnabled) {
        WEBHOOK_URI = webhookURI;
        SERVER_NAME = serverName;
        USER_AVATAR_URL = userAvatarUrl;

        WEBHOOK_MODE = webhookMode;
        CLASSIC_MESSAGE_FORMAT = classicMessageFormat;

        EVENT_PLAYER_MESSAGE_ENABLED = eventPlayerMessageEnabled;

        EVENT_SERVER_STARTING_ENABLED = eventServerStartingEnabled;

        EVENT_SERVER_STOPPING_ENABLED = eventServerStoppingEnabled;


        Main.LOGGER.info("Webhook URL: " + (!WEBHOOK_URI.isEmpty() ? WEBHOOK_URI.substring(0, 35).concat("***************************************************") : ""));
    }

    private static String verifyWebhookMode(String mode) {
        if (mode.equalsIgnoreCase("message") || mode.equalsIgnoreCase("embed") || mode.equalsIgnoreCase("list")) {
            return mode;
        }

        return "message";
    }
}