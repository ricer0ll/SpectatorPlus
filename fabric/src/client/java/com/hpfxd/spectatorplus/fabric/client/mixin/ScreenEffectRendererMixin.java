package com.hpfxd.spectatorplus.fabric.client.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ScreenEffectRenderer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ScreenEffectRenderer.class)
public class ScreenEffectRendererMixin {
    /**
     * Fire and underwater overlays are hidden for spectators. Check the camera entity instead of the local player, so
     * they show while spectating a player in another game mode. (The fire and water state itself is redirected to the
     * camera entity during extraction, see {@link LevelExtractorMixin}.)
     */
    @ModifyExpressionValue(method = "submit", at = @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;isSpectator:Z"))
    private boolean spectatorplus$modifyIsSpectator(boolean original) {
        final Entity camera = Minecraft.getInstance().getCameraEntity();
        return camera != null ? camera.isSpectator() : original;
    }
}
