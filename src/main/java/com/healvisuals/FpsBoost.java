package com.healvisuals;

import com.google.gson.JsonObject;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.CloudRenderMode;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.option.SimpleOption;

/** Включает облегчённые настройки графики и возвращает старые при выключении. */
public final class FpsBoost {
    private static boolean applied;
    private static String lastSignature = "";

    public static void init() {
        applied = Config.fpsBackup.has("view");
    }

    public static void tick(MinecraftClient mc) {
        if (mc.options == null) return;
        boolean on = Features.FPS.enabled;
        if (on) {
            String sig = signature();
            if (!applied || !sig.equals(lastSignature)) {
                apply(mc);
                lastSignature = sig;
            }
        } else if (applied) {
            restore(mc);
        }
    }

    private static String signature() {
        StringBuilder sb = new StringBuilder();
        for (Setting s : Features.FPS.settings) sb.append(s.display()).append(';');
        return sb.toString();
    }

    /** Ставит значение enum-настройки по имени константы, не зная названия самого enum. */
    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void setEnum(SimpleOption opt, String name) {
        Object cur = opt.getValue();
        if (!(cur instanceof Enum)) return;
        for (Object c : ((Enum) cur).getDeclaringClass().getEnumConstants()) {
            if (((Enum) c).name().equals(name)) {
                opt.setValue(c);
                return;
            }
        }
    }

    private static void backup(GameOptions o) {
        JsonObject j = new JsonObject();
        j.addProperty("view", o.getViewDistance().getValue());
        j.addProperty("sim", o.getSimulationDistance().getValue());
        j.addProperty("entityDist", o.getEntityDistanceScaling().getValue());
        j.addProperty("shadows", o.getEntityShadows().getValue());
        j.addProperty("particles", o.getParticles().getValue().name());
        j.addProperty("clouds", o.getCloudRenderMode().getValue().name());
        j.addProperty("biome", o.getBiomeBlendRadius().getValue());
        j.addProperty("mip", o.getMipmapLevels().getValue());
        j.addProperty("ao", o.getAo().getValue());
        j.addProperty("vsync", o.getEnableVsync().getValue());
        j.addProperty("maxFps", o.getMaxFps().getValue());
        Config.fpsBackup = j;
        Config.save();
    }

    private static void apply(MinecraftClient mc) {
        GameOptions o = mc.options;
        if (!Config.fpsBackup.has("view")) backup(o);
        Feature f = Features.FPS;

        int view = f.getInt("Render distance");
        o.getViewDistance().setValue(view);
        o.getSimulationDistance().setValue(Math.min(view, Config.fpsBackup.get("sim").getAsInt()));
        if (f.getBool("No clouds")) o.getCloudRenderMode().setValue(CloudRenderMode.OFF);
        if (f.getBool("Minimal particles")) setEnum(o.getParticles(), "MINIMAL");
        if (f.getBool("No entity shadows")) o.getEntityShadows().setValue(false);
        if (f.getBool("Low quality tweaks")) {
            o.getBiomeBlendRadius().setValue(0);
            o.getMipmapLevels().setValue(0);
            o.getAo().setValue(false);
            o.getEntityDistanceScaling().setValue(0.75);
        }
        if (f.getBool("Unlimited FPS")) {
            o.getEnableVsync().setValue(false);
            o.getMaxFps().setValue(260);
        }
        applied = true;
    }

    private static void restore(MinecraftClient mc) {
        GameOptions o = mc.options;
        JsonObject j = Config.fpsBackup;
        if (j.has("view")) {
            o.getViewDistance().setValue(j.get("view").getAsInt());
            o.getSimulationDistance().setValue(j.get("sim").getAsInt());
            o.getEntityDistanceScaling().setValue(j.get("entityDist").getAsDouble());
            o.getEntityShadows().setValue(j.get("shadows").getAsBoolean());
            setEnum(o.getParticles(), j.get("particles").getAsString());
            o.getCloudRenderMode().setValue(CloudRenderMode.valueOf(j.get("clouds").getAsString()));
            o.getBiomeBlendRadius().setValue(j.get("biome").getAsInt());
            o.getMipmapLevels().setValue(j.get("mip").getAsInt());
            o.getAo().setValue(j.get("ao").getAsBoolean());
            o.getEnableVsync().setValue(j.get("vsync").getAsBoolean());
            o.getMaxFps().setValue(j.get("maxFps").getAsInt());
        }
        Config.fpsBackup = new JsonObject();
        Config.save();
        o.write();
        applied = false;
        lastSignature = "";
    }

    private FpsBoost() {}
}
