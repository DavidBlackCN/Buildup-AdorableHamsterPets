package net.dawson.adorablehamsterpets.fabric.datagen;

import net.dawson.adorablehamsterpets.block.ModBlocks;
import net.dawson.adorablehamsterpets.block.custom.CucumberCropBlock;
import net.dawson.adorablehamsterpets.block.custom.GreenBeansCropBlock;
import net.dawson.adorablehamsterpets.item.ModItems;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricBlockLootSubProvider;
import net.minecraft.advancements.predicates.StatePropertiesPredicate;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.entries.UniformContainerBase;
import net.minecraft.world.level.storage.loot.functions.ApplyBonusCount;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.predicates.ExplosionCondition;
import net.minecraft.world.level.storage.loot.predicates.MatchBlock;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;
import java.util.concurrent.CompletableFuture;

public class ModLootTableProvider extends FabricBlockLootSubProvider {
    public ModLootTableProvider(FabricPackOutput dataOutput, CompletableFuture<HolderLookup.Provider> registryLookup) {
        super(dataOutput, registryLookup);
    }

    @Override
    public void generate() {

        // Keep existing crop loot tables
        LootItemCondition.Builder builder3 = MatchBlock.blockMatches(this.blocks, ModBlocks.GREEN_BEANS_CROP.get(), StatePropertiesPredicate.Builder.properties().hasProperty(GreenBeansCropBlock.AGE, GreenBeansCropBlock.MAX_AGE));
        this.add(ModBlocks.GREEN_BEANS_CROP.get(), this.createCropDrops(ModBlocks.GREEN_BEANS_CROP.get(), ModItems.GREEN_BEANS.get(), ModItems.GREEN_BEAN_SEEDS.get(), builder3));

        LootItemCondition.Builder builder4 = MatchBlock.blockMatches(this.blocks, ModBlocks.CUCUMBER_CROP.get(), StatePropertiesPredicate.Builder.properties().hasProperty(CucumberCropBlock.AGE, CucumberCropBlock.MAX_AGE));
        this.add(ModBlocks.CUCUMBER_CROP.get(), this.createCropDrops(ModBlocks.CUCUMBER_CROP.get(), ModItems.CUCUMBER.get(), ModItems.CUCUMBER_SEEDS.get(), builder4));

        // Upstream 45bea0c3: storage crates drop themselves.
        this.dropSelf(ModBlocks.ACORN_CRATE.get());
        this.dropSelf(ModBlocks.CUCUMBER_CRATE.get());
        this.dropSelf(ModBlocks.GREEN_BEANS_CRATE.get());
        this.dropSelf(ModBlocks.HAMSTER_FOOD_MIX_CRATE.get());

        // --- Custom Sunflower Loot Table ---
        // Only drop the item when the LOWER half is broken
        LootItemCondition.Builder conditionBuilder = MatchBlock.blockMatches(this.blocks, ModBlocks.SUNFLOWER_BLOCK.get(), StatePropertiesPredicate.Builder.properties().hasProperty(BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.LOWER));

        // Define the drop (sunflower item)
        Item sunflowerItemToDrop = ModBlocks.SUNFLOWER_BLOCK.get().asItem();

        this.add(ModBlocks.SUNFLOWER_BLOCK.get(), LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ContextIntProviders.exactly(1)) // Always try to roll once
                        .when(conditionBuilder) // Apply the condition (only drop if lower half)
                        .add(this.applyExplosionDecay(ModBlocks.SUNFLOWER_BLOCK.get(), LootItem.lootTableItem(sunflowerItemToDrop))) // Add the item entry
                        .when(ExplosionCondition.survivesExplosion()) // Standard condition for blocks
                )
        );

        // Drop 1-2 seeds when broken
        add(ModBlocks.WILD_GREEN_BEAN_BUSH.get(), LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ContextIntProviders.exactly(1)) // Always try to roll once
                        .add(LootItem.lootTableItem(ModItems.GREEN_BEAN_SEEDS.get())
                                .apply(SetItemCountFunction.setCount(ContextIntProviders.between(1, 2)))) // Drop 1 to 2 seeds
                        .when(ExplosionCondition.survivesExplosion()) // Only drop if not destroyed by explosion
                )
        );

    }


    // Keep your existing multipleOreDrops helper method if needed elsewhere
    public LootTable.Builder multipleOreDrops(Block drop, Item item, int minDrops, int maxDrops) {
        var impl = this.enchantments;
        return this.createSilkTouchDispatchTable(drop, this.applyExplosionDecay(drop, ((UniformContainerBase.Builder<?>)
                LootItem.lootTableItem(item).apply(SetItemCountFunction.setCount(ContextIntProviders.between(minDrops, maxDrops))))
                .apply(ApplyBonusCount.addOreBonusCount(impl.getOrThrow(Enchantments.FORTUNE)))));
    }
}
