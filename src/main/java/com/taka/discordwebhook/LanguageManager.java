package com.taka.discordwebhook;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.util.FormattedCharSequence;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public class LanguageManager {

    public static void applyMyModJapanese() {
        Map<String, String> jaMap = new HashMap<>();
        Gson gson = new Gson();

        String[] paths = {
                "assets/discordwebhook/lang/ja_jp.json",
                "assets/discordwebhook/lang/default_ja_jp.json"
        };

        ClassLoader classLoader = Thread.currentThread().getContextClassLoader();

        for (String path : paths) {
            try (InputStream is = classLoader.getResourceAsStream(path)) {
                if (is != null) {
                    Map<String, String> loaded = gson.fromJson(
                            new InputStreamReader(is, StandardCharsets.UTF_8),
                            new TypeToken<Map<String, String>>() {}.getType()
                    );
                    if (loaded != null) {
                        jaMap.putAll(loaded);
                        Main.LOGGER.info("[DiscordWebhook] 言語ファイルを読み込みました: {} ({}件)", path, loaded.size());
                    }
                } else {
                    Main.LOGGER.warn("[DiscordWebhook] 言語ファイルが見つかりません: {}", path);
                }
            } catch (Exception e) {
                Main.LOGGER.error("[DiscordWebhook] 言語ファイルの読み込みエラー: " + path, e);
            }
        }

        Language defaultEn = Language.getInstance();

        Language customLanguage = new Language() {
            @Override
            public String getOrDefault(String key, String defaultValue) {
                return jaMap.getOrDefault(key, defaultEn.getOrDefault(key, defaultValue));
            }

            @Override
            public boolean has(String key) {
                return jaMap.containsKey(key) || defaultEn.has(key);
            }

            @Override
            public boolean isDefaultRightToLeft() {
                return false;
            }

            @Override
            public FormattedCharSequence getVisualOrder(FormattedText text) {
                return defaultEn.getVisualOrder(text);
            }
        };

        Language.inject(customLanguage);
    }
}
