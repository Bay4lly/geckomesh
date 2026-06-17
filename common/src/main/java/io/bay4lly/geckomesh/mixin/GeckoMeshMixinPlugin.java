package io.bay4lly.geckomesh.mixin;

import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.util.List;
import java.util.Set;

public class GeckoMeshMixinPlugin implements IMixinConfigPlugin {
    private static final boolean HAS_GECKOLIB;

    static {
        boolean hasGeckoLib = false;
        try {
            Class.forName("software.bernie.geckolib.GeckoLib", false, GeckoMeshMixinPlugin.class.getClassLoader());
            hasGeckoLib = true;
        } catch (ClassNotFoundException e) {
            // GeckoLib is not loaded
        }
        HAS_GECKOLIB = hasGeckoLib;
    }

    @Override
    public void onLoad(String mixinPackage) {
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        return HAS_GECKOLIB;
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
