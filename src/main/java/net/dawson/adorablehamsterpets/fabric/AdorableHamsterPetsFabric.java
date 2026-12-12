package net.dawson.adorablehamsterpets.fabric;

import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.dawson.adorablehamsterpets.AdorableHamsterPets;
import net.dawson.adorablehamsterpets.config.ConfigDataCache;
import net.dawson.adorablehamsterpets.config.Configs;
import net.dawson.adorablehamsterpets.entity.ModEntities;
import net.dawson.adorablehamsterpets.world.gen.ModEntitySpawns;
import net.fabricmc.api.ModInitializer;
import net.minecraft.world.entity.MobCategory;

public final class AdorableHamsterPetsFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        AdorableHamsterPets.initRegistries();
        AdorableHamsterPets.initAttributes();
        AdorableHamsterPets.initCommonSetup();
        if (net.dawson.adorablehamsterpets.integration.guidebook.GuidebookIntegration.isAvailable()) {
            net.dawson.adorablehamsterpets.integration.guidebook.ModonomiconIntegration.init();
        }
        AdorableHamsterPets.registerSpawnPlacements();
        BiomeModifications.addSpawn(
                ModEntitySpawns::shouldSpawnInBiome,
                MobCategory.CREATURE,
                ModEntities.HAMSTER.get(),
                Configs.AHP_WORLDGEN.spawnWeight.get(),
                1,
                Configs.AHP_WORLDGEN.maxGroupSize.get());
    }

    // Fabric calls either the client or server entrypoint after all main initializers have registered their content.
    public static void refreshConfigCache() {
        if (System.getProperty("fabric-api.datagen") == null) {
            ConfigDataCache.parseConfig();
        }
    }
}










