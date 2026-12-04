package com.taka.discordwebhook.config;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.common.ModConfigSpec;

public class NeoConfig
{
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    private static final ModConfigSpec.ConfigValue<String> WEBHOOK_URI = BUILDER
            .comment("Discord webhook URI", "How to get a webhook: https://support.discord.com/hc/en-us/articles/228383668-Intro-to-Webhooks")
            .define("webhook-uri", "");
    private static final ModConfigSpec.ConfigValue<String> SERVER_NAME = BUILDER
            .comment("Server name", "Can be set to anything, and shows for server-related events")
            .define("server-webhook-name", "Server");
    private static final ModConfigSpec.ConfigValue<String> USER_AVATAR_URL = BUILDER
            .comment("User avatar provider", "Replace the part where the UUID is located with %s")
            .define("user-avatar-url", "https://mc-heads.net/avatar/%s");

    private static final ModConfigSpec.ConfigValue<String> WEBHOOK_MODE = BUILDER
            .comment("Webhook mode", "Options: \"message\", \"embed\" or \"list\"", "\"message\" sends messages with the bot using the persons mc username. \"embed\" sends everything in embeds. \"list\" sends messages like a list.")
            .define("webhook-mode", "message", NeoConfig::verifyWebhookMode);
    private static final ModConfigSpec.ConfigValue<String> CLASSIC_MESSAGE_FORMAT = BUILDER
            .comment("Format for sending messages in \"list\" mode", "First %s is username Second %s is message content", "Default: %s > %s")
            .define("list-message-format", "**%s** > %s");

    private static final ModConfigSpec.BooleanValue EVENT_PLAYER_MESSAGE_ENABLED = BUILDER
            .comment("Player Message")
            .define("event-player-message-enabled", true);

    private static final ModConfigSpec.BooleanValue EVENT_SERVER_STARTING_ENABLED = BUILDER
            .comment("Server starting")
            .define("event-server-starting-enabled", false);

    private static final ModConfigSpec.BooleanValue EVENT_SERVER_STOPPING_ENABLED = BUILDER
            .comment("Server stopping")
            .define("event-server-stopping-enabled", false);

    public static final ModConfigSpec SPEC = BUILDER.build();

    @SubscribeEvent
    static void onLoad(final ModConfigEvent event) {
        Config.init(WEBHOOK_URI.get(), SERVER_NAME.get(), USER_AVATAR_URL.get(),
                WEBHOOK_MODE.get(), CLASSIC_MESSAGE_FORMAT.get(), EVENT_PLAYER_MESSAGE_ENABLED.get(), EVENT_SERVER_STARTING_ENABLED.get(),
                EVENT_SERVER_STOPPING_ENABLED.get());
    }

    private static boolean verifyWebhookMode(final Object obj) {
        if (obj instanceof String mode) {
            return mode.equalsIgnoreCase("message") || mode.equalsIgnoreCase("embed") || mode.equalsIgnoreCase("list");
        }

        return false;
    }
}