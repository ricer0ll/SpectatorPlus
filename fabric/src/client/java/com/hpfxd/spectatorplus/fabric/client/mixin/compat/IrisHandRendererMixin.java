package com.hpfxd.spectatorplus.fabric.client.mixin.compat;

import com.hpfxd.spectatorplus.fabric.client.render.SpectatedHands;
import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

/**
 * With a shader pack active, Iris skips vanilla's first-person hand rendering and draws hands itself in
 * {@code HandRenderer}, which mirrors vanilla: it refuses to render while the local player is in spectator mode, and
 * renders the local player's {@link PlayerRenderState}. Apply the same two overrides as
 * {@link com.hpfxd.spectatorplus.fabric.client.mixin.GameRendererMixin}.
 * <p>
 * Injectors use {@code require = 0} so that a change to Iris internals only disables spectated hands with shaders,
 * rather than crashing the game.
 */
@Pseudo
@Mixin(targets = "net.irisshaders.iris.pathways.HandRenderer", remap = false)
public abstract class IrisHandRendererMixin {
    @Definition(id = "getPlayerMode", method = "Lnet/minecraft/client/multiplayer/MultiPlayerGameMode;getPlayerMode()Lnet/minecraft/world/level/GameType;")
    @Definition(id = "SPECTATOR", field = "Lnet/minecraft/world/level/GameType;SPECTATOR:Lnet/minecraft/world/level/GameType;")
    @Expression("?.getPlayerMode() != SPECTATOR")
    @ModifyExpressionValue(method = "canRender", at = @At("MIXINEXTRAS:EXPRESSION"), require = 0)
    private boolean spectatorplus$allowHandsWhileSpectating(boolean original) {
        return original || spectatorplus$getSpectatedState() != null;
    }

    @ModifyExpressionValue(
            method = {"renderSolid", "renderTranslucent"},
            at = @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/state/level/LevelRenderState;playerRenderState:Lnet/minecraft/client/renderer/state/level/PlayerRenderState;"),
            require = 0
    )
    private PlayerRenderState spectatorplus$useSpectatedState(PlayerRenderState original) {
        final PlayerRenderState spectated = original.getData(SpectatedHands.SPECTATED_PLAYER_STATE);
        return spectated != null ? spectated : original;
    }

    @Unique
    private static PlayerRenderState spectatorplus$getSpectatedState() {
        return Minecraft.getInstance().gameRenderer.gameRenderState().levelRenderState.playerRenderState.getData(SpectatedHands.SPECTATED_PLAYER_STATE);
    }
}
