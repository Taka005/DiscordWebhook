package com.taka.discordwebhook;

import com.taka.discordwebhook.config.Config;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;
import java.nio.file.Path;
import java.util.concurrent.ExecutorService;

public class WebhookManager {
    public static void init(@Nullable Path configPath, ExecutorService threadExecutor) {
        if (configPath != null) {
            Config.init(configPath);
        }

        WebhookHandler.init(threadExecutor);
    }

    public static void chatMessageEvent(String messageContent, String senderName, String uuid) {
        String data = WebhookHandler.assembleMessage(messageContent, senderName, Colors.BLUE.colorCode, uuid);
        WebhookHandler.post(data);
    }

    public static void serverStartingEvent() {
        String data = WebhookHandler.assembleMessage(Component.translatable("discordwebhook.server.starting").getString(), Config.SERVER_NAME, Colors.DARK_GREEN.colorCode);
        WebhookHandler.post(data);
    }

    public static void serverStartedEvent() {
        String data = WebhookHandler.assembleMessage(Component.translatable("discordwebhook.server.started").getString(), Config.SERVER_NAME, Colors.GREEN.colorCode);
        WebhookHandler.post(data);
    }

    public static void serverStoppingEvent() {
        String data = WebhookHandler.assembleMessage(Component.translatable("discordwebhook.server.stopping").getString(), Config.SERVER_NAME, Colors.DARK_RED.colorCode);
        WebhookHandler.post(data);
    }

    public static void serverStoppedEvent() {
        String data = WebhookHandler.assembleMessage(Component.translatable("discordwebhook.server.stopped").getString(), Config.SERVER_NAME, Colors.RED.colorCode);
        WebhookHandler.post(data);
    }

    public static void playerJoinedEvent(String playerName) {
        String data = WebhookHandler.assembleMessage(Component.translatable("discordwebhook.player.join",playerName).getString(), Config.SERVER_NAME, Colors.GREEN.colorCode);
        WebhookHandler.post(data);
    }

    public static void playerLeaveEvent(String playerName) {
        String data = WebhookHandler.assembleMessage(Component.translatable("discordwebhook.player.leave",playerName).getString(), Config.SERVER_NAME, Colors.RED.colorCode);
        WebhookHandler.post(data, true);
    }

    public static void playerDiedEvent(String reason) {
        String data = WebhookHandler.assembleMessage(reason, Config.SERVER_NAME, Colors.RED.colorCode);
        WebhookHandler.post(data, true);
    }

    public static void playerAdvancementEvent(String playerName,String title) {
        String data = WebhookHandler.assembleMessage(Component.translatable("discordwebhook.player.advancement",playerName,title).getString(), Config.SERVER_NAME, Colors.BLUE.colorCode);
        WebhookHandler.post(data);
    }
}