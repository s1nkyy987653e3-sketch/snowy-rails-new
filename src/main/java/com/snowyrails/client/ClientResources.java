package com.snowyrails.client;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.resources.ResourceLocation;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Lazily loads assets/snowyrails/narrator.json (death and final phrases). */
public final class ClientResources {

    private ClientResources() {}

    private static Map<String, List<String>> narrator;

    public static Map<String, List<String>> narrator() {
        if (narrator == null) {
            narrator = new HashMap<>();
            try {
                var resource = net.minecraft.client.Minecraft.getInstance().getResourceManager()
                        .getResource(new ResourceLocation("snowyrails", "narrator.json"));
                if (resource.isPresent()) {
                    try (var reader = new InputStreamReader(resource.get().open(), StandardCharsets.UTF_8)) {
                        JsonObject root = JsonParser.parseReader(reader).getAsJsonObject();
                        for (String key : root.keySet()) {
                            List<String> lines = new ArrayList<>();
                            root.getAsJsonArray(key).forEach(el -> lines.add(el.getAsString()));
                            narrator.put(key, lines);
                        }
                    }
                }
            } catch (Exception ignored) {
                // fall back to empty phrases
            }
            if (narrator.isEmpty()) {
                narrator.put("death", List.of("\u0422\u044b \u0437\u0430\u043c\u0435\u0440\u0437 \u043d\u0430 \u043c\u043e\u0440\u043e\u0437\u0435..."));
                narrator.put("final", List.of("\u041a\u043e\u043d\u0435\u0446 \u043f\u0443\u0442\u0438."));
            }
        }
        return narrator;
    }
}
