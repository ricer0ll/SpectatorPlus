package com.hpfxd.spectatorplus.fabric.client.mixin;

import com.hpfxd.spectatorplus.fabric.client.sync.ClientSyncController;
import com.hpfxd.spectatorplus.fabric.client.util.SpecUtil;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.contextualbar.ExperienceBar;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ExperienceBar.class)
public abstract class ExperienceBarMixin {
    @Shadow @Final private Minecraft minecraft;

    @ModifyExpressionValue(method = "extractBackground", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;getXpNeededForNextLevel()I"))
    private int spectatorplus$showSyncedExperienceBar(int original) {
        return this.spectatorplus$hasSyncedExperience() ? ClientSyncController.syncData.experienceNeededForNextLevel : original;
    }

    @ModifyExpressionValue(method = "extractBackground", at = @At(value = "FIELD", target = "Lnet/minecraft/client/player/LocalPlayer;experienceProgress:F"))
    private float spectatorplus$showSyncedExperienceProgress(float original) {
        return this.spectatorplus$hasSyncedExperience() ? ClientSyncController.syncData.experienceProgress : original;
    }

    @Unique
    private boolean spectatorplus$hasSyncedExperience() {
        return ClientSyncController.syncData != null && ClientSyncController.syncData.experienceLevel != -1 && SpecUtil.getCameraPlayer(this.minecraft) != null;
    }
}
