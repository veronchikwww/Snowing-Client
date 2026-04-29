package com.snow.snowing.mixin;

import com.snow.snowing.client.module.impl.KillAura;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.entity.Entity;
import net.minecraft.world.BlockView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = Camera.class, priority = 10000)
public abstract class CameraMixin {

    @Shadow private float yaw;
    @Shadow private float pitch;

    @Inject(method = "update", at = @At("TAIL"))
    private void onCameraUpdate(BlockView area, Entity focusedEntity, boolean thirdPerson,
                                 boolean inverseView, float tickDelta, CallbackInfo ci) {
        // Только от первого лица
        if (!thirdPerson && MinecraftClient.getInstance().player != null) {
            if (KillAura.isSilentActive()) {
                // Подменяем камеру на реальные ротации игрока
                this.yaw = KillAura.getRealYaw();
                this.pitch = KillAura.getRealPitch();
            }
        }
    }
}
