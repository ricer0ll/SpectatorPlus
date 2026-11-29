package com.hpfxd.spectatorplus.fabric.client.mixin;

import com.hpfxd.spectatorplus.fabric.client.render.SpectatedHands;
import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.FirstPersonHandsAndItemsRenderer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.FirstPersonHandsAndItemsRenderState;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {
    @Shadow @Final private Minecraft minecraft;

    @Inject(method = "tick()V", at = @At("HEAD"))
    private void spectatorplus$tick(CallbackInfo ci) {
        SpectatedHands.tick(this.minecraft);
    }

    /**
     * Vanilla skips first-person hand rendering entirely while the local player is in spectator mode. Allow it when we
     * have extracted hands for the spectated player.
     */
    @Definition(id = "getPlayerMode", method = "Lnet/minecraft/client/multiplayer/MultiPlayerGameMode;getPlayerMode()Lnet/minecraft/world/level/GameType;")
    @Definition(id = "SPECTATOR", field = "Lnet/minecraft/world/level/GameType;SPECTATOR:Lnet/minecraft/world/level/GameType;")
    @Expression("?.getPlayerMode() != SPECTATOR")
    @ModifyExpressionValue(method = "renderItemInHand", at = @At("MIXINEXTRAS:EXPRESSION"))
    private boolean spectatorplus$allowHandsWhileSpectating(boolean original, @Local(argsOnly = true) PlayerRenderState playerState) {
        return original || playerState.getData(SpectatedHands.SPECTATED_PLAYER_STATE) != null;
    }

    /**
     * Render the spectated player's hands and items instead of the local player's.
     */
    @WrapOperation(method = "renderItemInHand", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/FirstPersonHandsAndItemsRenderer;submitHandsWithItems(FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/PlayerRenderState;Lnet/minecraft/client/renderer/state/level/FirstPersonHandsAndItemsRenderState;)V"))
    private void spectatorplus$submitSpectatedHands(FirstPersonHandsAndItemsRenderer renderer, float partialTicks, PoseStack poseStack, SubmitNodeCollector collector,
                                                    PlayerRenderState playerState, FirstPersonHandsAndItemsRenderState handsState, Operation<Void> original) {
        final PlayerRenderState spectatedState = playerState.getData(SpectatedHands.SPECTATED_PLAYER_STATE);
        if (spectatedState != null) {
            original.call(renderer, partialTicks, poseStack, collector, spectatedState, spectatedState.firstPersonHandsAndItems);
        } else {
            original.call(renderer, partialTicks, poseStack, collector, playerState, handsState);
        }
    }
}
