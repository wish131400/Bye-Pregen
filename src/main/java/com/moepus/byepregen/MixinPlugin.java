package com.moepus.byepregen;

import java.util.Collections;
import java.util.List;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;
import org.spongepowered.asm.service.MixinService;
import java.util.Set;

public final class MixinPlugin implements IMixinConfigPlugin {
    private static final String FASTNOISE_COMPAT_MIXIN =
            "com.moepus.byepregen.mixin.compat.FastNoiseFastChunkSectionMixin";
    private static final String FASTNOISE_BIOME_COMPAT_MIXIN =
            "com.moepus.byepregen.mixin.compat.FastNoiseFastBiomeGenMixin";
    private static final String PLACED_FEATURE_MIXIN =
            "com.moepus.byepregen.mixin.PlacedFeatureMixin";
    private static final String PLACEMENT_MODIFIER_MIXIN =
            "com.moepus.byepregen.mixin.PlacementModifierMixin";
    private static final String PLACEMENT_MIXIN_PREFIX =
            "com.moepus.byepregen.mixin.placement.";
    private static final String GC_FREE_MIXIN_PREFIX =
            "com.moepus.byepregen.mixin.gcfree.";
    private static final String PALETTED_CONTAINER_NO_LITHIUM =
            "com.moepus.byepregen.mixin.PalettedContainerNoLithiumMixin";

    @Override
    public void onLoad(String mixinPackage) {
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        boolean gcFreeSaveEnabled = ConfigParser.getConfig().enableGcFreeWorldgenSave;
        boolean placedFeatureEnabled = ConfigParser.getConfig().enablePlacedFeatureMixin;
        if (mixinClassName.equals(PLACED_FEATURE_MIXIN)
                || mixinClassName.equals(PLACEMENT_MODIFIER_MIXIN)
                || mixinClassName.startsWith(PLACEMENT_MIXIN_PREFIX)) {
            return placedFeatureEnabled;
        }

        return switch (mixinClassName) {
            case FASTNOISE_COMPAT_MIXIN ->
                    hasClass("org.codeberg.zenxarch.fastnoise.noise.FastChunkSection");
            case FASTNOISE_BIOME_COMPAT_MIXIN ->
                    hasClass("org.codeberg.zenxarch.fastnoise.noise.FastBiomeGen");
            case PALETTED_CONTAINER_NO_LITHIUM ->
                    !doModExist("lithium");
            default ->
                    !mixinClassName.startsWith(GC_FREE_MIXIN_PREFIX) || gcFreeSaveEnabled;
        };
    }

    private boolean doModExist(String modId) {
        try {
            Class<?> modListClass = Class.forName("net.minecraftforge.fml.ModList");
            Object modList = modListClass.getMethod("get").invoke(null);
            return (Boolean) modListClass.getMethod("isLoaded", String.class).invoke(modList, modId);
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            return false;
        }
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
    }

    @Override
    public List<String> getMixins() {
        return Collections.emptyList();
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }

    public static boolean hasClass(String className) {
        try {
            MixinService.getService().getBytecodeProvider().getClassNode(className);
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }
}
