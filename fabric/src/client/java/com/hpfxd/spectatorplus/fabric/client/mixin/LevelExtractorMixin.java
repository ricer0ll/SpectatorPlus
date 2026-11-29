package com.hpfxd.spectatorplus.fabric.client.mixin;

import com.hpfxd.spectatorplus.fabric.client.render.SpectatedHands;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.extract.LevelExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.material.Fluid;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelExtractor.class)
public abstract class LevelExtractorMixin {
    @Inject(method = "extractPlayerState", at = @At("RETURN"))
    private void spectatorplus$extractSpectatedHands(Camera camera, DeltaTracker deltaTracker, float worldPartialTicks, PlayerRenderState state, CallbackInfo ci) {
        SpectatedHands.extract(Minecraft.getInstance(), deltaTracker, state);
    }

    // Screen overlays (underwater, on fire) should reflect the camera entity, not the local player

    @WrapOperation(method = "extractPlayerState", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;isEyeInFluid(Lnet/minecraft/tags/TagKey;)Z"))
    private boolean spectatorplus$cameraIsEyeInFluid(LocalPlayer player, TagKey<Fluid> fluid, Operation<Boolean> original) {
        final Entity camera = Minecraft.getInstance().getCameraEntity();
        return camera != null ? camera.isEyeInFluid(fluid) : original.call(player, fluid);
    }

    @WrapOperation(method = "extractPlayerState", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;isOnFire()Z"))
    private boolean spectatorplus$cameraIsOnFire(LocalPlayer player, Operation<Boolean> original) {
        final Entity camera = Minecraft.getInstance().getCameraEntity();
        return camera != null ? camera.isOnFire() : original.call(player);
    }
}
