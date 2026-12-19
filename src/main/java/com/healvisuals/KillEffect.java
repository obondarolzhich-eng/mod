package com.healvisuals;

import com.mojang.authlib.GameProfile;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.network.OtherClientPlayerEntity;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Vec3d;

/**
 * Эффект убийства игрока: тело поднимается над землёй, руки опущены, оно горит,
 * потом рассыпается пеплом, пепел падает на пол и исчезает.
 * Настоящий труп скрывается (удаляется на клиенте), вместо него показывается копия игрока.
 */
public final class KillEffect {
    private static final Random RNG = new Random();
    private static final EquipmentSlot[] SLOTS = {
            EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS,
            EquipmentSlot.FEET, EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND};
    private static final int LIFT_TICKS = 25;
    private static final int ASH_TICKS = 40;

    private static final List<Burn> BURNS = new ArrayList<>();
    private static final Set<UUID> HANDLED = new HashSet<>();
    private static ClientWorld world;
    private static UUID lastTarget;
    private static int tick, lastHitTick = -1000, nextId = 0x5E000000;

    private static final class Burn {
        GameProfile profile;
        UUID uuid;
        double x, y, z;
        float yaw;
        Map<EquipmentSlot, ItemStack> gear = new HashMap<>();
        int age = -2; // два тика ждём, пока уйдёт настоящее тело
        OtherClientPlayerEntity clone;
    }

    public static void onAttack(Entity e) {
        if (e instanceof PlayerEntity) {
            lastTarget = e.getUuid();
            lastHitTick = tick;
        }
    }

    public static void tick(MinecraftClient mc) {
        tick++;
        if (mc.world != world) {
            BURNS.clear();
            HANDLED.clear();
            world = mc.world;
        }
        if (mc.world == null) return;
        if (Features.KILL.enabled) scan(mc);

        Iterator<Burn> it = BURNS.iterator();
        while (it.hasNext()) {
            if (!step(mc, it.next())) it.remove();
        }
    }

    private static boolean isClone(Entity e) {
        for (Burn b : BURNS) if (b.clone == e) return true;
        return false;
    }

    private static void scan(MinecraftClient mc) {
        boolean onlyMine = Features.KILL.getBool("Only my kills");
        for (AbstractClientPlayerEntity p : new ArrayList<>(mc.world.getPlayers())) {
            if (p == mc.player || isClone(p)) continue;
            if (p.isDead()) {
                if (HANDLED.add(p.getUuid())) {
                    boolean mine = p.getUuid().equals(lastTarget) && tick - lastHitTick <= 100;
                    if (mine || !onlyMine) start(mc, p);
                }
            } else {
                HANDLED.remove(p.getUuid());
            }
        }
    }

    private static void start(MinecraftClient mc, AbstractClientPlayerEntity victim) {
        Burn b = new Burn();
        b.profile = victim.getGameProfile();
        b.uuid = victim.getUuid();
        b.x = victim.getX();
        b.y = victim.getY();
        b.z = victim.getZ();
        b.yaw = victim.getYaw();
        for (EquipmentSlot s : SLOTS) b.gear.put(s, victim.getEquippedStack(s).copy());
        mc.world.removeEntity(victim.getId(), Entity.RemovalReason.DISCARDED);
        BURNS.add(b);
    }

    /** Вызывается из миксина, когда сервер спавнит игрока с этим UUID (респаун). */
    public static void discardFor(UUID uuid) {
        if (world == null) return;
        Iterator<Burn> it = BURNS.iterator();
        while (it.hasNext()) {
            Burn b = it.next();
            if (b.uuid.equals(uuid)) {
                if (b.clone != null) world.removeEntity(b.clone.getId(), Entity.RemovalReason.DISCARDED);
                it.remove();
            }
        }
        HANDLED.remove(uuid);
    }

    private static boolean step(MinecraftClient mc, Burn b) {
        b.age++;
        if (b.age < 0) return true;
        int total = Math.max(20, (int) (Features.KILL.getNum("Burn time") * 20));

        if (b.age == 0) {
            if (!spawnClone(mc, b)) return false;
            mc.getSoundManager().play(PositionedSoundInstance.master(SoundEvents.ITEM_FIRECHARGE_USE, 1.0f, 0.7f));
        }

        if (b.age < total) {
            double t = Math.min(1.0, b.age / (double) LIFT_TICKS);
            double lift = 0.9 * (1 - (1 - t) * (1 - t));
            double bob = b.age > LIFT_TICKS ? Math.sin(b.age * 0.35) * 0.04 : 0;
            OtherClientPlayerEntity c = b.clone;
            c.setPosition(b.x, b.y + lift + bob, b.z);
            c.setVelocity(Vec3d.ZERO);
            c.setFireTicks(30);

            float prog = (float) b.age / total;
            int flames = 2 + (int) (prog * 6);
            for (int i = 0; i < flames; i++) {
                particle(mc, ParticleTypes.FLAME, b.x, b.y + lift, b.z, 0.5, 1.8, 0.5, 0, 0.03, 0);
            }
            if (b.age % 2 == 0) particle(mc, ParticleTypes.SMOKE, b.x, b.y + lift, b.z, 0.5, 1.8, 0.5, 0, 0.04, 0);
            if (prog > 0.45f) {
                for (int i = 0; i < 2; i++) {
                    particle(mc, ParticleTypes.ASH, b.x, b.y + lift, b.z, 0.5, 1.8, 0.5, 0, 0, 0);
                }
                particle(mc, ParticleTypes.LARGE_SMOKE, b.x, b.y + lift, b.z, 0.4, 1.8, 0.4, 0, 0.05, 0);
            }
            return true;
        }

        if (b.age == total) {
            // Тело окончательно сгорает и рассыпается пеплом
            mc.world.removeEntity(b.clone.getId(), Entity.RemovalReason.DISCARDED);
            double base = b.y + 0.9;
            for (int i = 0; i < 90; i++) particle(mc, ParticleTypes.ASH, b.x, base, b.z, 0.7, 1.9, 0.7, 0, 0, 0);
            for (int i = 0; i < 25; i++) particle(mc, ParticleTypes.LARGE_SMOKE, b.x, base, b.z, 0.6, 1.8, 0.6, 0, 0.03, 0);
            for (int i = 0; i < 20; i++) particle(mc, ParticleTypes.FLAME, b.x, base, b.z, 0.5, 1.6, 0.5, 0, 0.02, 0);
            mc.getSoundManager().play(PositionedSoundInstance.master(SoundEvents.BLOCK_FIRE_EXTINGUISH, 1.0f, 0.8f));
            return true;
        }

        // Пепел падает на пол и пропадает
        int ashAge = b.age - total;
        if (ashAge > ASH_TICKS) return false;
        double base = b.y + 0.9;
        int amount = ashAge < 20 ? 10 : 4;
        for (int i = 0; i < amount; i++) {
            particle(mc, ParticleTypes.ASH, b.x, base, b.z, 0.9, 1.9, 0.9, 0, -0.02, 0);
        }
        return true;
    }

    private static boolean spawnClone(MinecraftClient mc, Burn b) {
        try {
            OtherClientPlayerEntity c = new OtherClientPlayerEntity(mc.world, b.profile);
            c.setId(nextId++);
            c.refreshPositionAndAngles(b.x, b.y, b.z, b.yaw, 0f);
            c.setHeadYaw(b.yaw);
            c.setBodyYaw(b.yaw);
            c.setNoGravity(true);
            c.setHealth(20f);
            for (Map.Entry<EquipmentSlot, ItemStack> e : b.gear.entrySet()) c.equipStack(e.getKey(), e.getValue());
            mc.world.addEntity(c);
            b.clone = c;
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

    private static void particle(MinecraftClient mc, ParticleEffect fx, double x, double y, double z,
                                 double spreadXZ, double spreadY, double spreadZ, double vx, double vy, double vz) {
        mc.particleManager.addParticle(fx,
                x + (RNG.nextDouble() - 0.5) * spreadXZ * 2,
                y + RNG.nextDouble() * spreadY,
                z + (RNG.nextDouble() - 0.5) * spreadZ * 2,
                vx, vy, vz);
    }

    private KillEffect() {}
}
