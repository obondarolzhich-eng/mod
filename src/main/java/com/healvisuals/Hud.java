package com.healvisuals;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.util.Identifier;

public final class Hud {
    public static void register() {
        HudElementRegistry.attachElementAfter(VanillaHudElements.CHAT,
                Identifier.of(HealVisuals.ID, "overlay"), Hud::render);
    }

    private static void render(DrawContext ctx, RenderTickCounter tickCounter) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.options.hudHidden) return;
        if (Features.KEYS.enabled) keystrokes(ctx, mc);
        if (Features.POTS.enabled) potions(ctx, mc);
    }

    private static void keystrokes(DrawContext ctx, MinecraftClient mc) {
        int x = Features.KEYS.getInt("X"), y = Features.KEYS.getInt("Y");
        key(ctx, mc, "W", x + 20, y, 18, mc.options.forwardKey.isPressed());
        key(ctx, mc, "A", x, y + 20, 18, mc.options.leftKey.isPressed());
        key(ctx, mc, "S", x + 20, y + 20, 18, mc.options.backKey.isPressed());
        key(ctx, mc, "D", x + 40, y + 20, 18, mc.options.rightKey.isPressed());
        key(ctx, mc, "SPACE", x, y + 40, 58, mc.options.jumpKey.isPressed());
    }

    private static void key(DrawContext ctx, MinecraftClient mc, String label, int x, int y, int w, boolean down) {
        int h = w > 20 ? 14 : 18;
        ctx.fill(x, y, x + w, y + h, down ? 0xCCFFFFFF : 0x88000000);
        int tw = mc.textRenderer.getWidth(label);
        ctx.drawText(mc.textRenderer, label, x + (w - tw) / 2, y + (h - 8) / 2, down ? 0xFF000000 : 0xFFFFFFFF, false);
    }

    private static void potions(DrawContext ctx, MinecraftClient mc) {
        int x = Features.POTS.getInt("X");
        int y = Features.POTS.getInt("Y");
        List<StatusEffectInstance> list = new ArrayList<>(mc.player.getStatusEffects());
        for (StatusEffectInstance e : list) {
            if (Features.FULLBRIGHT.enabled && e.getEffectType().equals(StatusEffects.NIGHT_VISION)) continue;
            String name = e.getEffectType().value().getName().getString() + " " + (e.getAmplifier() + 1);
            String time;
            if (e.isInfinite()) {
                time = "inf";
            } else {
                int sec = e.getDuration() / 20;
                time = (sec / 60) + ":" + String.format("%02d", sec % 60);
            }
            ctx.drawText(mc.textRenderer, name + "  " + time, x, y, 0xFFFFFFFF, true);
            y += 11;
        }
    }

    private Hud() {}
}
