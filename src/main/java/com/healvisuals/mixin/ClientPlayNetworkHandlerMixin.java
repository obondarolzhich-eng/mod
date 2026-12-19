package com.healvisuals.mixin;

import com.healvisuals.KillEffect;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.network.packet.s2c.play.EntitySpawnS2CPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Если игрок возрождается, пока на его месте горит копия, копия убирается (иначе UUID совпадёт). */
@Mixin(ClientPlayNetworkHandler.class)
public class ClientPlayNetworkHandlerMixin {
    @Inject(method = "onEntitySpawn", at = @At("HEAD"), require = 0)
    private void healvisuals$onSpawn(EntitySpawnS2CPacket packet, CallbackInfo ci) {
        if (MinecraftClient.getInstance().isOnThread()) {
            KillEffect.discardFor(packet.getUuid());
        }
    }
}
