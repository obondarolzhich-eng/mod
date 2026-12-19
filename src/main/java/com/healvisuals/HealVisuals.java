package com.healvisuals;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.ActionResult;
import org.lwjgl.glfw.GLFW;

public class HealVisuals implements ClientModInitializer {
    public static final String ID = "healvisuals";
    private boolean menuKeyWasDown;

    @Override
    public void onInitializeClient() {
        Config.load();
        FpsBoost.init();
        Hud.register();

        ClientTickEvents.END_CLIENT_TICK.register(this::tick);
        ClientLifecycleEvents.CLIENT_STOPPING.register(mc -> Config.save());

        AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (world.isClient()) {
                MinecraftClient mc = MinecraftClient.getInstance();
                Visuals.onAttack(mc, entity);
                KillEffect.onAttack(entity);
            }
            return ActionResult.PASS;
        });
    }

    private void tick(MinecraftClient mc) {
        // Правый Shift: открыть/закрыть меню (одиночная игра и сервер)
        long handle = mc.getWindow().getHandle();
        boolean down = GLFW.glfwGetKey(handle, GLFW.GLFW_KEY_RIGHT_SHIFT) == GLFW.GLFW_PRESS;
        if (down && !menuKeyWasDown) {
            if (mc.currentScreen instanceof MenuScreen) {
                mc.setScreen(null);
            } else if (mc.currentScreen == null && mc.player != null) {
                mc.setScreen(new MenuScreen());
            }
        }
        menuKeyWasDown = down;

        Visuals.tick(mc);
        KillEffect.tick(mc);
        FpsBoost.tick(mc);
    }
}
