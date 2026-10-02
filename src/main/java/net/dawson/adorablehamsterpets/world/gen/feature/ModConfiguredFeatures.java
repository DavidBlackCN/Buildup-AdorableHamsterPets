package net.dawson.adorablehamsterpets.world.gen.feature;

import net.dawson.adorablehamsterpets.AdorableHamsterPets;
import net.dawson.adorablehamsterpets.block.ModBlocks;
import net.dawson.adorablehamsterpets.block.custom.WildCucumberBushBlock;
import net.dawson.adorablehamsterpets.block.custom.WildGreenBeanBushBlock;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.SimpleBlockFeature;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;

public class ModConfiguredFeatures {
    public static final ResourceKey<Feature> CUSTOM_SUNFLOWER_PATCH_KEY = registerKey("custom_sunflower_patch");
    public static final ResourceKey<Feature> WILD_GREEN_BEAN_BUSH_KEY = registerKey("wild_green_bean_bush_patch");
    public static final ResourceKey<Feature> WILD_CUCUMBER_BUSH_KEY = registerKey("wild_cucumber_bush_patch");

    public static void bootstrap(BootstrapContext<Feature> context) {
        context.register(CUSTOM_SUNFLOWER_PATCH_KEY,
                new SimpleBlockFeature(BlockStateProvider.of(ModBlocks.SUNFLOWER_BLOCK.get())));
        context.register(WILD_GREEN_BEAN_BUSH_KEY,
                new SimpleBlockFeature(BlockStateProvider.of(ModBlocks.WILD_GREEN_BEAN_BUSH.get()
                        .defaultBlockState().setValue(WildGreenBeanBushBlock.SEEDED, true))));
        context.register(WILD_CUCUMBER_BUSH_KEY,
                new SimpleBlockFeature(BlockStateProvider.of(ModBlocks.WILD_CUCUMBER_BUSH.get()
                        .defaultBlockState().setValue(WildCucumberBushBlock.SEEDED, true))));
    }

    public static ResourceKey<Feature> registerKey(String name) {
        return ResourceKey.create(Registries.FEATURE, Identifier.fromNamespaceAndPath(AdorableHamsterPets.MOD_ID, name));
    }
}
