package com.hpfxd.spectatorplus.fabric.client.compat;

import net.fabricmc.loader.api.FabricLoader;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Only applies mixins in the {@code compat} package when the mod they target is loaded, so that their target classes
 * are never looked up otherwise.
 */
public class CompatMixinPlugin implements IMixinConfigPlugin {
    private static final String COMPAT_PACKAGE = "com.hpfxd.spectatorplus.fabric.client.mixin.compat.";

    private static final Map<String, String> REQUIRED_MODS = Map.of(
            COMPAT_PACKAGE + "IrisHandRendererMixin", "iris"
    );

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        final String requiredMod = REQUIRED_MODS.get(mixinClassName);
        return requiredMod == null || FabricLoader.getInstance().isModLoaded(requiredMod);
    }

    @Override
    public void onLoad(String mixinPackage) {
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
    }

    @Override
    public List<String> getMixins() {
        return null;
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }
}
