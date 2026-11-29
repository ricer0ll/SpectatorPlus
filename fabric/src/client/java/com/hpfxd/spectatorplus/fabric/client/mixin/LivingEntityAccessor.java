package com.hpfxd.spectatorplus.fabric.client.mixin;

import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(LivingEntity.class)
public interface LivingEntityAccessor {
    @Accessor("attackStrengthTicker")
    int getAttackStrengthTicker();

    @Accessor("attackStrengthTicker")
    void setAttackStrengthTicker(int ticks);

    @Accessor("itemSwapTicker")
    int getItemSwapTicker();

    @Accessor("itemSwapTicker")
    void setItemSwapTicker(int ticks);
}
