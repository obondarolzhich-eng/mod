package com.healvisuals;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;

public final class Config {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("healvisuals.json");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    /** Сохранённые оригинальные настройки графики, пока включён FPS Boost. */
    public static JsonObject fpsBackup = new JsonObject();

    public static void save() {
        JsonObject root = new JsonObject();
        for (Feature f : Features.ALL) {
            JsonObject o = new JsonObject();
            o.addProperty("enabled", f.enabled);
            for (Setting s : f.settings) {
                switch (s.type) {
                    case BOOL -> o.addProperty(s.name, s.bool);
                    case NUM -> o.addProperty(s.name, s.value);
                    case MODE -> o.addProperty(s.name, s.index);
                }
            }
            root.add(f.name, o);
        }
        root.add("_fpsBackup", fpsBackup);
        try {
            Files.writeString(FILE, GSON.toJson(root));
        } catch (IOException ignored) {
        }
    }

    public static void load() {
        if (!Files.exists(FILE)) return;
        try {
            JsonObject root = JsonParser.parseString(Files.readString(FILE)).getAsJsonObject();
            for (Feature f : Features.ALL) {
                if (!root.has(f.name)) continue;
                JsonObject o = root.getAsJsonObject(f.name);
                if (o.has("enabled")) f.enabled = o.get("enabled").getAsBoolean();
                for (Setting s : f.settings) {
                    if (!o.has(s.name)) continue;
                    switch (s.type) {
                        case BOOL -> s.bool = o.get(s.name).getAsBoolean();
                        case NUM -> s.value = Math.max(s.min, Math.min(s.max, o.get(s.name).getAsDouble()));
                        case MODE -> s.index = Math.max(0, Math.min(s.options.length - 1, o.get(s.name).getAsInt()));
                    }
                }
            }
            if (root.has("_fpsBackup")) fpsBackup = root.getAsJsonObject("_fpsBackup");
        } catch (Exception ignored) {
        }
    }

    private Config() {}
}
