package com.hpfxd.spectatorplus.fabric.client.mixin;

import com.hpfxd.spectatorplus.fabric.client.render.SpectatedHands;
import com.hpfxd.spectatorplus.fabric.client.util.SpecUtil;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.entity.Entity;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
public abstract class CameraMixin {
    @Shadow private @Nullable Entity entity;

    /**
     * View bobbing reads the camera entity's walk distance, but remote players never accumulate one, so spectated
     * players would bob in place. Substitute the values we track from their movement instead.
     */
    @Inject(method = "extractRenderState", at = @At("RETURN"))
    private void spectatorplus$spectatedViewBobbing(CameraRenderState cameraState, DeltaTracker deltaTracker, CallbackInfo ci) {
        if (this.entity != null && this.entity == SpecUtil.getCameraPlayer(Minecraft.getInstance())) {
            cameraState.entityRenderState.backwardsInterpolatedWalkDistance = SpectatedHands.getBackwardsInterpolatedWalkDistance(cameraState.cameraEntityPartialTicks);
            cameraState.entityRenderState.bob = SpectatedHands.getInterpolatedBob(cameraState.cameraEntityPartialTicks);
        }
    }
}
