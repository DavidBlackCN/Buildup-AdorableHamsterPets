package net.dawson.adorablehamsterpets;

import net.fabricmc.api.EnvType;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityLevelChangeEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.dawson.adorablehamsterpets.accessor.PlayerEntityAccessor;
import net.dawson.adorablehamsterpets.advancement.criterion.ModCriteria;
import net.dawson.adorablehamsterpets.block.ModBlockEntities;
import net.dawson.adorablehamsterpets.block.ModBlocks;
import net.dawson.adorablehamsterpets.block.custom.HamsterBedBlock;
import net.dawson.adorablehamsterpets.command.ModCommands;
import net.dawson.adorablehamsterpets.component.ModDataComponentTypes;
import net.dawson.adorablehamsterpets.config.*;
import net.dawson.adorablehamsterpets.entity.ModEntities;
import net.dawson.adorablehamsterpets.effect.ModStatusEffects;
import net.dawson.adorablehamsterpets.entity.ShoulderLocation;
import net.dawson.adorablehamsterpets.entity.custom.HamsterEntity;
import net.dawson.adorablehamsterpets.entity.custom.genetics.HamsterPaletteManager;
import net.dawson.adorablehamsterpets.event.AHPCommonEvents;
import net.dawson.adorablehamsterpets.item.ModItemGroups;
import net.dawson.adorablehamsterpets.item.ModItems;
import net.dawson.adorablehamsterpets.networking.ModPackets;
import net.dawson.adorablehamsterpets.particles.ModParticles;
import net.dawson.adorablehamsterpets.screen.ModScreenHandlers;
import net.dawson.adorablehamsterpets.sound.ModSounds;
import net.dawson.adorablehamsterpets.util.HamsterBedUtil;
import net.dawson.adorablehamsterpets.util.HamsterNbtUtil;
import net.dawson.adorablehamsterpets.util.HamsterPlacementUtil;
import net.dawson.adorablehamsterpets.util.ModLootTableModifiers;
import net.dawson.adorablehamsterpets.world.ModSpawnPlacements;
import net.dawson.adorablehamsterpets.world.ModWorldGeneration;
import net.dawson.adorablehamsterpets.world.gen.ModEntitySpawns;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

public class AdorableHamsterPets {
	public static final String MOD_ID = "adorablehamsterpets";
	public static final org.slf4j.Logger LOGGER = org.slf4j.LoggerFactory.getLogger(MOD_ID);

	public static AhpRootConfig ROOT_CONFIG;
	public static AhpSupporterConfig SUPPORTER_CONFIG;
	public static AhpMainConfig MAIN_CONFIG;
	public static AhpWorldGenConfig WORLD_GEN_CONFIG;
	public static AhpUiConfig UI_CONFIG;
	public static AhpItemConfig ITEM_CONFIG;

	/**
	 * Initializes all DeferredRegister instances.
	 * This must be called during mod construction (e.g., the loader-specific entrypoint's constructor or onInitialize).
	 */
	public static void initRegistries() {
		ROOT_CONFIG = Configs.AHP_ROOT;
		SUPPORTER_CONFIG = Configs.AHP_SUPPORTER;
		MAIN_CONFIG = Configs.AHP_MAIN;
		WORLD_GEN_CONFIG = Configs.AHP_WORLDGEN;
		UI_CONFIG = Configs.AHP_UI;
		ITEM_CONFIG = Configs.AHP_ITEMS;
		ModEntities.register();
		ModDataComponentTypes.registerDataComponentTypes();
		ModSounds.register();
		ModBlocks.register();
		ModItems.register();
		ModItemGroups.register();
		ModScreenHandlers.register();
		ModCriteria.register();
		ModBlockEntities.register();
		ModParticles.register();
		ModStatusEffects.register();
	}

	/**
	 * Initializes common setup logic that needs to run after registries are populated.
	 * This is called from the Fabric initializer after registration.
	 */
	public static void initCommonSetup() {
		// Check if inside data generation environment. If so, skip runtime-only logic to prevent crashes
		if (System.getProperty("fabric-api.datagen") == null) {
			// --- Configuration Parsing ---
			ConfigDataCache.parseConfig();
			ModEntitySpawns.parseConfig();
			ModWorldGeneration.parseConfig();

			// --- Config-Dependent Systems ---
			HamsterPaletteManager.init();
			ModRegistries.registerCompostables();
			ModRegistries.registerDispenserBehaviors();
			ModRegistries.registerFuels();
            net.dawson.adorablehamsterpets.util.AcornRingUtil.init();
			ModLootTableModifiers.init();

			// --- Networking Registration ---
			// On the server, explicitly register the S2C payload types so it knows how to send them
			// On the client, the types are registered implicitly when the S2C receivers are registered
            if (FabricLoader.getInstance().getEnvironmentType() == EnvType.SERVER) {
				ModPackets.registerPayloads();
			}
			ModPackets.registerC2SPackets();

			// --- World Gen ---
			ModWorldGeneration.registerBiomeModifications();

			// --- Events ---
			AHPCommonEvents.init();
			ServerPlayerEvents.JOIN.register(AdorableHamsterPets::onPlayerJoin);
			ServerPlayerEvents.COPY_FROM.register(AdorableHamsterPets::onPlayerClone);
			ServerPlayerEvents.AFTER_RESPAWN.register(AdorableHamsterPets::onPlayerRespawn);
			ServerEntityLevelChangeEvents.AFTER_PLAYER_CHANGE_LEVEL.register(AdorableHamsterPets::onPlayerChangeDimension);
			CommandRegistrationCallback.EVENT.register(ModCommands::register);
		}
	}

	/**
	 * Initializes entity attributes. This must be called after registries are initialized
	 * but before the main setup event, typically during mod construction.
	 */
	public static void initAttributes() {
		FabricDefaultAttributeRegistry.register(ModEntities.HAMSTER.get(), HamsterEntity.createHamsterAttributes());
	}

	/**
	 * Registers entity spawn placements.
	 * This is called during Fabric initialization after entity registration.
	 */
	public static void registerSpawnPlacements() {
		ModSpawnPlacements.register(ModEntities.HAMSTER, SpawnPlacementTypes.ON_GROUND,
				Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
				ModEntitySpawns::isValidHamsterNaturalSpawn);
	}

	/** Synchronizes shoulder data and preserves guidebook history on join. */
	private static void onPlayerJoin(ServerPlayer player) {
        net.dawson.adorablehamsterpets.util.AcornRingUtil.defer(player, null);
        net.dawson.adorablehamsterpets.util.RedstoneFeverCureCreditState.consume(player);


		// Sync initial shoulder data
		((PlayerEntityAccessor) player).adorablehamsterpets$syncHamsterState();


		// Initialize guidebook tracking state based on current inventory
		// NOTE: Auto-delivered books are intentionally silent
		PlayerEntityAccessor accessor = (PlayerEntityAccessor) player;
		accessor.ahp$initGuideBookTracking(accessor.ahp$computeHasGuideBook(player));
	}

	/**
	 * An event handler called when a player changes dimensions.
	 * Forces a resync of shoulder data (only necessary on 1.20.1).
	 */
	private static void onPlayerChangeDimension(ServerPlayer player, ServerLevel oldWorld, ServerLevel newWorld) {
		((PlayerEntityAccessor) player).adorablehamsterpets$syncHamsterState();
	}

	/**
	 * An event handler called when a player respawns.
	 * Used to ensure client-side shoulder data correctly synchronizes.
	 */
	private static void onPlayerRespawn(ServerPlayer oldPlayer, ServerPlayer newPlayer, boolean alive) {
		((PlayerEntityAccessor) newPlayer).adorablehamsterpets$syncHamsterState();
	}

	/**
	 * An event handler called when a player entity is cloned upon respawn after death.
	 * <p>
	 * NOTE: This event does not fire for dimension travel.
	 * <p>
	 *
	 * @param oldPlayer The player entity instance before death.
	 * @param newPlayer The new player entity instance created upon respawn.
	 * @param wasDeath_UNRELIABLE A boolean flag that is not reliable on all platforms and is ignored.
	 */
	private static void onPlayerClone(ServerPlayer oldPlayer, ServerPlayer newPlayer, boolean wasDeath_UNRELIABLE) {
		PlayerEntityAccessor oldPlayerAccessor = (PlayerEntityAccessor) oldPlayer;
		PlayerEntityAccessor newPlayerAccessor = (PlayerEntityAccessor) newPlayer;

		// --- 1. Transfer Transient & Tracking Data ---
		newPlayerAccessor.ahp$getInTransitHamsters().addAll(oldPlayerAccessor.ahp$getInTransitHamsters());
		newPlayerAccessor.ahp$setTransitTimer(oldPlayerAccessor.ahp$getTransitTimer());
		newPlayerAccessor.ahp$setSupporterCrownTheme(oldPlayerAccessor.ahp$getSupporterCrownTheme());

		// --- 2. Handle "Keep on Shoulder" Scenario ---
		if (Configs.AHP_MAIN.keepHamstersOnShoulderOnDeath) {
			newPlayerAccessor.adorablehamsterpets$getMountOrderQueue().addAll(oldPlayerAccessor.adorablehamsterpets$getMountOrderQueue());
			for (ShoulderLocation location : ShoulderLocation.values()) {
				CompoundTag shoulderNbt = oldPlayerAccessor.getShoulderHamster(location);
				if (!shoulderNbt.isEmpty()) {
					newPlayerAccessor.setShoulderHamster(location, shoulderNbt);
					AdorableHamsterPets.LOGGER.debug("Player {} respawned with 'Keep on Shoulder' enabled. Transferring {} hamster to new entity.", newPlayer.getName().getString(), location);
				}
			}
			return;
		}

		// --- 3. Handle Spawning at Death Location (Default) ---
		ServerLevel world = oldPlayer.level();
		BlockPos deathPos = oldPlayer.blockPosition();
		boolean isVoidDeath = deathPos.getY() < world.getMinY();
		Set<BlockPos> occupiedSpawnPositions = new HashSet<>();

		for (ShoulderLocation location : ShoulderLocation.values()) {
			CompoundTag shoulderNbt = oldPlayerAccessor.getShoulderHamster(location);
			if (shoulderNbt.isEmpty()) continue;

			// Modify NBT to set the knocked-out state before spawning
			CompoundTag modifiedNbt = HamsterNbtUtil.setKnockedOutInNbt(shoulderNbt);
			HamsterEntity hamster = HamsterNbtUtil.createFromNbt(world, oldPlayer, modifiedNbt);
			if (hamster == null) continue;

			BlockPos finalSpawnPos = null;
			ServerLevel targetWorld = world;
			boolean positionAlreadySet = false;

			// Attempt to find a local safe spot first
			Optional<BlockPos> safePosOpt = HamsterPlacementUtil.findSafeSpawnPosition(deathPos, targetWorld, 5, occupiedSpawnPositions, hamster);

			if (safePosOpt.isPresent()) {
				finalSpawnPos = safePosOpt.get();
			} else if (isVoidDeath) {
				// --- VOID RESCUE PROTOCOL ---
				AdorableHamsterPets.LOGGER.info("Player died in the void. Initiating Void Rescue Protocol for hamster on {}.", location);

				// 1. Try Linked Bed
				if (hamster.getLinkedBedPos().isPresent()) {
					GlobalPos linkedBed = hamster.getLinkedBedPos().get();
					ServerLevel bedWorld = oldPlayer.level().getServer().getLevel(linkedBed.dimension());
					if (bedWorld != null) {
						BlockPos bedPos = linkedBed.pos();
						BlockState bedState = bedWorld.getBlockState(bedPos);

						// Verify bed is valid and unoccupied before sending them
						if (bedState.getBlock() instanceof HamsterBedBlock && !bedState.getValue(HamsterBedBlock.OCCUPIED)) {
							targetWorld = bedWorld;
							finalSpawnPos = bedPos; // Satisfy fallback check
							HamsterBedUtil.forceTeleportAndSleepInBed(hamster, bedWorld, bedPos, bedState);
							positionAlreadySet = true;
						}
					}
				}

				// 2. Try Player's Respawn Point
				if (finalSpawnPos == null) {
					ServerPlayer.RespawnConfig respawnConfig = newPlayer.getRespawnConfig();
					ServerLevel spawnWorld = respawnConfig == null
							? oldPlayer.level().getServer().overworld()
							: oldPlayer.level().getServer().getLevel(respawnConfig.respawnData().dimension());
					if (spawnWorld != null) {
						targetWorld = spawnWorld;
						finalSpawnPos = respawnConfig == null
								? targetWorld.getRespawnData().pos()
								: respawnConfig.respawnData().pos();
						// Find safe spot around the respawn point so they don't spawn inside a block
						finalSpawnPos = HamsterPlacementUtil.findSafeSpawnPosition(finalSpawnPos, targetWorld, 5, occupiedSpawnPositions, hamster).orElse(finalSpawnPos);
					}
				}
			}

			// Ultimate fallback
			if (finalSpawnPos == null) {
				finalSpawnPos = deathPos;
			}

			occupiedSpawnPositions.add(finalSpawnPos);

			// Set initial position if not already handled by the bed rescue
			if (!positionAlreadySet) {
				hamster.setPos(finalSpawnPos.getX() + 0.5, finalSpawnPos.getY(), finalSpawnPos.getZ() + 0.5);
			}

			// Spawn the entity in the correct world
			targetWorld.addFreshEntityWithPassengers(hamster);

			// Randomize the Yaw so they don't all face the exact same direction
			float randomYaw = targetWorld.getRandom().nextFloat() * 360.0F;
			hamster.setYBodyRot(randomYaw);
			hamster.setYHeadRot(randomYaw);

			AdorableHamsterPets.LOGGER.debug("Player {} died. Spawning {} hamster at {} in target world {}.", oldPlayer.getName().getString(), location, finalSpawnPos, targetWorld.dimension().identifier());
		}
		// By not transferring any data to newPlayer, they will respawn with empty shoulders.
	}

}
