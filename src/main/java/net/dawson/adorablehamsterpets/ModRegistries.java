package net.dawson.adorablehamsterpets;

import com.mojang.serialization.MapCodec;
import net.dawson.adorablehamsterpets.networking.NetworkManager;
import net.fabricmc.fabric.api.item.v1.DefaultItemComponentEvents;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.Compostable;
import net.minecraft.world.item.component.CookingFuel;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;
import net.minecraft.world.level.storage.loot.providers.number.floats.ContextFloatProviders;
import net.dawson.adorablehamsterpets.advancement.criterion.ModCriteria;
import net.dawson.adorablehamsterpets.block.custom.WoodVariant;
import net.dawson.adorablehamsterpets.item.ModItems;
import net.dawson.adorablehamsterpets.networking.payload.SpawnBeddingParticlesPayload;
import net.dawson.adorablehamsterpets.sound.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.Registry;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.phys.Vec3;
import java.util.List;

/**
 * Handles miscellaneous registrations that need to occur at specific lifecycle events.
 */
public class ModRegistries {

    /**
     * Registers items with the vanilla composter.
     * This is called directly during the common setup phase.
     */
    public static void registerCompostables() {
        registerCompostable(ModItems.GREEN_BEANS.get(), 50);
        registerCompostable(ModItems.CUCUMBER.get(), 50);
        registerCompostable(ModItems.GREEN_BEAN_SEEDS.get(), 25);
        registerCompostable(ModItems.CUCUMBER_SEEDS.get(), 25);
        registerCompostable(ModItems.SUNFLOWER_SEEDS.get(), 25);
        registerCompostable(ModItems.SUNFLOWER_BLOCK_ITEM.get(), 65);
        registerCompostable(ModItems.HAMSTER_BEDDING.get(), 75);
        registerCompostable(ModItems.ACORN.get(), 50);
        registerCompostable(ModItems.ACORN_SHARD.get(), 40);
        registerCompostable(ModItems.ACORN_HAT.get(), 30);
    }

    private static void registerCompostable(Item item, int chancePercent) {
        var key = ResourceKey.create(Registries.CONTEXT_INT_PROVIDER,
                Identifier.fromNamespaceAndPath(AdorableHamsterPets.MOD_ID, "compostable/chance_" + chancePercent));
        DefaultItemComponentEvents.MODIFY.register(context ->
                context.modify(item, builder -> builder.set(DataComponents.COMPOSTABLE, new Compostable(key))));
    }

    public static final ResourceKey<List<DispenseBehavior>> HAMSTER_BEDDING_DISPENSE = ResourceKey.create(
            Registries.DISPENSE_BEHAVIOR, Identifier.fromNamespaceAndPath(AdorableHamsterPets.MOD_ID, "hamster_bedding"));

    public static void registerDispenserBehaviors() {
        Registry.register(BuiltInRegistries.DISPENSE_BEHAVIOR_TYPE, HAMSTER_BEDDING_DISPENSE.identifier(),
                BeddingDispenseBehavior.CODEC);
    }

    private static final class BeddingDispenseBehavior implements DispenseBehavior {
        static final MapCodec<BeddingDispenseBehavior> CODEC = MapCodec.unit(new BeddingDispenseBehavior());

        @Override
        public MapCodec<BeddingDispenseBehavior> codec() {
            return CODEC;
        }

        @Override
        public DispenseResult execute(BlockSource pointer, ItemStack stack) {
            ServerLevel world = pointer.level();
            Direction direction = pointer.state().getValue(DispenserBlock.FACING);
            BlockPos pos = pointer.pos();

            // Find players in range to send packet and trigger advancement
            List<ServerPlayer> nearbyPlayers = world.getPlayers(p -> p.distanceToSqr(Vec3.atCenterOf(pos)) < 64 * 64);

            // Send custom packet with the default OAK variant
            NetworkManager.sendToPlayers(nearbyPlayers, new SpawnBeddingParticlesPayload(pos, direction, WoodVariant.OAK));

            // Trigger advancement for each nearby player
            for (ServerPlayer player : nearbyPlayers) {
                ModCriteria.DISPENSED_HAMSTER_BEDDING.get().trigger(player);
            }

            // Play leaf sound on server
            SoundEvent rustleSound = ModSounds.getRandomSoundFrom(ModSounds.HAMSTER_BED_LEAVES_RUSTLE_SOUNDS, world.getRandom());
            if (rustleSound != null) {
                world.playSound(null, pos, rustleSound, SoundSource.BLOCKS, 0.15f, 1.2f);
            }

            stack.shrink(1);
            return DispenseResult.success(stack);
        }
    }

    /**
     * Registers burn times for items used as furnace fuel.
     * This is called directly during the common setup phase.
     */
    public static void registerFuels() {
        // 100 ticks = 0.5 items smelted (same as vanilla stick)
        DefaultItemComponentEvents.MODIFY.register(context -> context.modify(ModItems.ACORN.get(), builder ->
                builder.set(DataComponents.COOKING_FUEL, new CookingFuel(
                        ContextIntProviders.COOKING_TIME_DRY_PLANTS, ContextFloatProviders.COOKING_DEFAULT_SPEED_MULTIPLIER))));
    }
}
