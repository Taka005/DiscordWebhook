package com.taka.discordwebhook;

import com.taka.discordwebhook.config.NeoConfig;
import com.taka.discordwebhook.config.Config;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.event.lifecycle.FMLDedicatedServerSetupEvent;
import net.neoforged.neoforge.event.ServerChatEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.entity.player.AdvancementEvent;
import org.slf4j.Logger;
import com.mojang.logging.LogUtils;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import java.util.concurrent.Executors;

@Mod(value = Main.MODID, dist = Dist.DEDICATED_SERVER)
public class Main {

    public static final String MODID = "discordwebhook";

    public static final Logger LOGGER = LogUtils.getLogger();

    public Main(IEventBus modEventBus, ModContainer modContainer)
    {
        modEventBus.register(NeoConfig.class);
        modEventBus.addListener(this::onCommonSetup);
        modEventBus.addListener(this::onServerSetup);

        modContainer.registerConfig(ModConfig.Type.COMMON, NeoConfig.SPEC);

        NeoForge.EVENT_BUS.addListener(Main::onPlayerMessage);
        NeoForge.EVENT_BUS.addListener(Main::onServerStarting);
        NeoForge.EVENT_BUS.addListener(Main::onServerStarted);
        NeoForge.EVENT_BUS.addListener(Main::onServerStopping);
        NeoForge.EVENT_BUS.addListener(Main::onServerStopped);
        NeoForge.EVENT_BUS.addListener(Main::onPlayerJoin);
        NeoForge.EVENT_BUS.addListener(Main::onPlayerLeave);
        NeoForge.EVENT_BUS.addListener(Main::onPlayerDied);
        NeoForge.EVENT_BUS.addListener(Main::onPlayerAdvancement);
    }

    private void onServerSetup(final FMLDedicatedServerSetupEvent event) {
        event.enqueueWork(LanguageManager::applyMyModJapanese);
    }

    public void onCommonSetup(final FMLCommonSetupEvent event) {
        WebhookManager.init(null, Executors.newVirtualThreadPerTaskExecutor());
    }

    private static void onPlayerMessage(ServerChatEvent event) {
        if (!Config.EVENT_PLAYER_MESSAGE_ENABLED) return;

        WebhookManager.chatMessageEvent(event.getMessage().getString(), event.getUsername(), event.getPlayer().getUUID().toString());
    }

    private static void onServerStarting(ServerStartingEvent event) {
        if (!Config.EVENT_SERVER_STARTING_ENABLED) return;

        WebhookManager.serverStartingEvent();
    }

    private static void onServerStarted(ServerStartedEvent event) {
        WebhookManager.serverStartedEvent();
    }

    private static void onServerStopping(ServerStoppingEvent event) {
        if (!Config.EVENT_SERVER_STOPPING_ENABLED) return;

        WebhookManager.serverStoppingEvent();
    }

    private static void onServerStopped(ServerStoppedEvent event) {
        WebhookManager.serverStoppedEvent();
    }

    private static void onPlayerJoin(PlayerEvent.PlayerLoggedInEvent event) {
        WebhookManager.playerJoinedEvent(event.getEntity().getName().getString());
    }

    private static void onPlayerLeave(PlayerEvent.PlayerLoggedOutEvent event) {
        WebhookManager.playerLeaveEvent(event.getEntity().getName().getString());
    }

    private static void onPlayerDied(LivingDeathEvent event) {
        if (event.getEntity() instanceof Player player) {
            WebhookManager.playerDiedEvent(event.getSource().getLocalizedDeathMessage(player).getString());
        }
    }

    private static void onPlayerAdvancement(AdvancementEvent.AdvancementEarnEvent event) {
        var advancement = event.getAdvancement().value();

        advancement.display().ifPresent(display -> {
            if (!display.shouldAnnounceChat()) return;

            String playerName = event.getEntity().getName().getString();
            String uuid = event.getEntity().getUUID().toString();
            String title = display.getTitle().getString();

            WebhookManager.playerAdvancementEvent(playerName, uuid, title);
        });
    }
}