package net.dawson.adorablehamsterpets.fabric.datagen;

import net.dawson.adorablehamsterpets.block.ModBlocks;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagsProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import java.util.concurrent.CompletableFuture;

public class ModBlockTagProvider extends FabricTagsProvider.BlockTagsProvider {
    private static final TagKey<Block> STORAGE_BLOCKS = TagKey.create(
            Registries.BLOCK, Identifier.fromNamespaceAndPath("c", "storage_blocks"));

    public ModBlockTagProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    @Override
    protected void addTags(HolderLookup.Provider registries) {
        for (TagKey<Block> tag : java.util.List.of(BlockTags.CROPS, BlockTags.MAINTAINS_FARMLAND)) {
            builder(tag).add(ModBlocks.CUCUMBER_CROP.get().builtInRegistryHolder().key())
                    .add(ModBlocks.GREEN_BEANS_CROP.get().builtInRegistryHolder().key());
        }
        for (TagKey<Block> tag : java.util.List.of(BlockTags.MINEABLE_WITH_AXE, STORAGE_BLOCKS)) {
            builder(tag).add(ModBlocks.ACORN_CRATE.get().builtInRegistryHolder().key())
                    .add(ModBlocks.CUCUMBER_CRATE.get().builtInRegistryHolder().key())
                    .add(ModBlocks.GREEN_BEANS_CRATE.get().builtInRegistryHolder().key())
                    .add(ModBlocks.HAMSTER_FOOD_MIX_CRATE.get().builtInRegistryHolder().key());
        }
    }
}
