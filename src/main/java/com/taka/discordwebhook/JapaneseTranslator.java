package com.taka.discordwebhook;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.Map;

public class JapaneseTranslator {
    private static Map<String, String> translations = Collections.emptyMap();

    public static void load() {
        String path = "/assets/discordwebhook/lang/default_ja_jp.json";

        try (InputStream is = JapaneseTranslator.class.getResourceAsStream(path)) {
            if (is != null) {
                InputStreamReader reader = new InputStreamReader(is, StandardCharsets.UTF_8);
                Type type = new TypeToken<Map<String, String>>() {}.getType();
                translations = new Gson().fromJson(reader, type);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static String translate(Component component) {
        if (component.getContents() instanceof TranslatableContents translatable) {
            String key = translatable.getKey();
            String template = translations.get(key);

            if (template != null) {
                Object[] rawArgs = translatable.getArgs();
                Object[] formattedArgs = new Object[rawArgs.length];

                for (int i = 0; i < rawArgs.length; i++) {
                    if (rawArgs[i] instanceof Component argComp) {
                        formattedArgs[i] = translate(argComp);
                    } else {
                        formattedArgs[i] = String.valueOf(rawArgs[i]);
                    }
                }

                try {
                    return String.format(template, formattedArgs);
                } catch (Exception e) {
                    return component.getString();
                }
            }
        }

        return component.getString();
    }
}
