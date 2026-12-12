package net.dawson.adorablehamsterpets.block;

import net.dawson.adorablehamsterpets.registry.DeferredRegister;
import net.dawson.adorablehamsterpets.registry.RegistrySupplier;
import net.dawson.adorablehamsterpets.AdorableHamsterPets;
import net.dawson.adorablehamsterpets.block.custom.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import java.util.function.Supplier;

public class ModBlocks {

    private static BlockBehaviour.Properties blockProperties(BlockBehaviour.Properties properties) {
        return properties.setId(DeferredRegister.activeKey(BuiltInRegistries.BLOCK));
    }

    // --- 1. Create a DeferredRegister for Blocks ---
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(AdorableHamsterPets.MOD_ID, BuiltInRegistries.BLOCK);

    // --- 2. Change Block fields to RegistrySuppliers ---
    public static final RegistrySupplier<Block> GREEN_BEANS_CROP = registerBlock("green_beans_crop",
              () -> new GreenBeansCropBlock(blockProperties(cropProperties())));

    public static final RegistrySupplier<Block> CUCUMBER_CROP = registerBlock("cucumber_crop",
              () -> new CucumberCropBlock(blockProperties(cropProperties())));

    public static final RegistrySupplier<Block> WILD_GREEN_BEAN_BUSH = registerBlock("wild_green_bean_bush",
            () -> new WildGreenBeanBushBlock(blockProperties(BlockBehaviour.Properties.ofFullCopy(Blocks.SWEET_BERRY_BUSH)
                    .noOcclusion()
                      .noCollision()
                    .randomTicks()
                    .sound(BlockSoundSets.SWEET_BERRY_BUSH))));

    public static final RegistrySupplier<Block> WILD_CUCUMBER_BUSH = registerBlock("wild_cucumber_bush",
            () -> new WildCucumberBushBlock(blockProperties(BlockBehaviour.Properties.ofFullCopy(Blocks.SWEET_BERRY_BUSH)
                    .noOcclusion()
                      .noCollision()
                    .randomTicks()
                    .sound(BlockSoundSets.SWEET_BERRY_BUSH))));

    public static final RegistrySupplier<Block> SUNFLOWER_BLOCK = registerBlock("sunflower_block",
            () -> new SunflowerBlock(blockProperties(BlockBehaviour.Properties.ofFullCopy(Blocks.SUNFLOWER)
                    .noOcclusion()
                    .lightLevel(state -> state.getValue(SunflowerBlock.LIT) ? 15 : 0))));

    public static final RegistrySupplier<Block> HAMSTER_BED = registerBlock("hamster_bed",
            () -> new HamsterBedBlock(blockProperties(BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).instrument(NoteBlockInstrument.BASS).strength(0.5F).sound(BlockSoundSets.WOOD).noOcclusion())));

    // --- Crates ---
    public static final RegistrySupplier<Block> ACORN_CRATE = registerBlock("acorn_crate",
            () -> new Block(blockProperties(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS).sound(BlockSoundSets.WOOD).strength(2.0F, 3.0F))));

    public static final RegistrySupplier<Block> CUCUMBER_CRATE = registerBlock("cucumber_crate",
            () -> new Block(blockProperties(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS).sound(BlockSoundSets.WOOD).strength(2.0F, 3.0F))));

    public static final RegistrySupplier<Block> GREEN_BEANS_CRATE = registerBlock("green_beans_crate",
            () -> new Block(blockProperties(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS).sound(BlockSoundSets.WOOD).strength(2.0F, 3.0F))));

    public static final RegistrySupplier<Block> HAMSTER_FOOD_MIX_CRATE = registerBlock("hamster_food_mix_crate",
            () -> new Block(blockProperties(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS).sound(BlockSoundSets.WOOD).strength(2.0F, 3.0F))));

    // --- 3. Private Helper Method for Block Registration ---
    private static RegistrySupplier<Block> registerBlock(String name, Supplier<Block> blockSupplier) {
        return BLOCKS.register(name, blockSupplier);
    }

    private static BlockBehaviour.Properties cropProperties() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.PLANT)
                .noCollision()
                .randomTicks()
                .instabreak()
                .sound(BlockSoundSets.CROP)
                .pushReaction(PushReaction.POPPED);
    }

    // --- 4. Main Registration Call ---
    public static void register() {
        BLOCKS.register();
    }
}
