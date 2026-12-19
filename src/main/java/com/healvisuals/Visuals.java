package com.healvisuals;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public final class Visuals {
    private static final Random RNG = new Random();
    private static final List<double[]> RINGS = new ArrayList<>(); // x, y, z, age
    private static int tick;
    private static boolean wasOnGround = true;
    private static boolean nightVisionAdded;

    public static void tick(MinecraftClient mc) {
        tick++;
        ClientPlayerEntity p = mc.player;
        if (p == null || mc.world == null) {
            RINGS.clear();
            nightVisionAdded = false;
            return;
        }
        fullBright(p);
        jumpCircles(mc, p);
        trail(mc, p);
    }

    private static void fullBright(ClientPlayerEntity p) {
        if (Features.FULLBRIGHT.enabled) {
            StatusEffectInstance cur = p.getStatusEffect(StatusEffects.NIGHT_VISION);
            if (cur == null || cur.getDuration() < 600) {
                p.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, 1200, 0, false, false, false));
                nightVisionAdded = true;
            }
        } else if (nightVisionAdded) {
            p.removeStatusEffect(StatusEffects.NIGHT_VISION);
            nightVisionAdded = false;
        }
    }

    private static int color(Feature f, float extra) {
        float hue = f.getBool("Rainbow") ? (tick % 120) / 120f : (float) f.getNum("Hue");
        return MathHelper.hsvToRgb((hue + extra) % 1f, 0.75f, 1f);
    }

    private static void jumpCircles(MinecraftClient mc, ClientPlayerEntity p) {
        boolean onGround = p.isOnGround();
        if (Features.JUMP.enabled && wasOnGround && !onGround && p.getVelocity().y > 0.1) {
            RINGS.add(new double[]{p.getX(), p.getY(), p.getZ(), 0});
        }
        wasOnGround = onGround;

        double size = Features.JUMP.getNum("Size");
        Iterator<double[]> it = RINGS.iterator();
        while (it.hasNext()) {
            double[] r = it.next();
            int age = (int) r[3]++;
            if (age > 18) {
                it.remove();
                continue;
            }
            double radius = (0.25 + age * 0.11) * size;
            ParticleEffect fx = new DustParticleEffect(color(Features.JUMP, age * 0.01f), 1.0f);
            int n = 28;
            for (int i = 0; i < n; i++) {
                double a = Math.PI * 2 * i / n;
                mc.particleManager.addParticle(fx, r[0] + Math.cos(a) * radius, r[1] + 0.03, r[2] + Math.sin(a) * radius, 0, 0, 0);
            }
        }
    }

    private static void trail(MinecraftClient mc, ClientPlayerEntity p) {
        if (!Features.TRAIL.enabled) return;
        Vec3d v = p.getVelocity();
        if (v.x * v.x + v.z * v.z < 0.0004) return;
        int style = Features.TRAIL.getMode("Style");
        for (int i = 0; i < 2; i++) {
            double x = p.getX() + (RNG.nextDouble() - 0.5) * 0.4;
            double y = p.getY() + 0.1 + RNG.nextDouble() * 0.3;
            double z = p.getZ() + (RNG.nextDouble() - 0.5) * 0.4;
            ParticleEffect fx = switch (style) {
                case 1 -> ParticleTypes.END_ROD;
                case 2 -> ParticleTypes.FLAME;
                default -> new DustParticleEffect(color(Features.TRAIL, 0), 1.0f);
            };
            mc.particleManager.addParticle(fx, x, y, z, 0, 0.01, 0);
        }
    }

    public static void onAttack(MinecraftClient mc, Entity e) {
        if (!Features.HIT.enabled || !(e instanceof LivingEntity)) return;
        ParticleEffect fx = switch (Features.HIT.getMode("Style")) {
            case 0 -> ParticleTypes.CRIT;
            case 1 -> ParticleTypes.ENCHANTED_HIT;
            case 2 -> ParticleTypes.FLAME;
            case 3 -> ParticleTypes.HEART;
            default -> ParticleTypes.SOUL_FIRE_FLAME;
        };
        int n = Features.HIT.getInt("Amount");
        for (int i = 0; i < n; i++) {
            mc.particleManager.addParticle(fx,
                    e.getX() + (RNG.nextDouble() - 0.5) * e.getWidth(),
                    e.getY() + RNG.nextDouble() * e.getHeight(),
                    e.getZ() + (RNG.nextDouble() - 0.5) * e.getWidth(),
                    (RNG.nextDouble() - 0.5) * 0.4, RNG.nextDouble() * 0.3, (RNG.nextDouble() - 0.5) * 0.4);
        }
    }

    private Visuals() {}
}
