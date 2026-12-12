package net.dawson.adorablehamsterpets.fabric.client;

import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.dawson.adorablehamsterpets.registry.RegistrySupplier;
import net.dawson.adorablehamsterpets.AdorableHamsterPetsClient;
import net.dawson.adorablehamsterpets.client.option.ModKeyBindings;
import net.dawson.adorablehamsterpets.client.particle.HamsterBeddingParticle;
import net.dawson.adorablehamsterpets.client.particle.PixieDustParticle;
import net.dawson.adorablehamsterpets.client.particle.PixieDustParticleTheme;
import net.dawson.adorablehamsterpets.client.render.BlockJiggleRenderer;
import net.dawson.adorablehamsterpets.entity.ModEntities;
import net.dawson.adorablehamsterpets.entity.client.HamsterRenderer;
import net.dawson.adorablehamsterpets.entity.client.renderer.HamsterBlockHiderRenderer;
import net.dawson.adorablehamsterpets.entity.client.renderer.HamsterProjectileRenderer;
import net.dawson.adorablehamsterpets.entity.client.renderer.HamsterTreeSearcherRenderer;
import net.dawson.adorablehamsterpets.particles.ModParticles;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.particle.v1.ParticleProviderRegistry;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.SimpleParticleType;

public final class AdorableHamsterPetsFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        if (net.dawson.adorablehamsterpets.integration.guidebook.GuidebookIntegration.isAvailable()) {
            net.dawson.adorablehamsterpets.integration.guidebook.ModonomiconClientIntegration.init();
        }
        AdorableHamsterPetsClient.init();
        AdorableHamsterPetsClient.initScreenHandlers();
        EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntities.HAMSTER.get(), HamsterRenderer::new);
        EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntities.HAMSTER_TREE_SEARCHER.get(), HamsterTreeSearcherRenderer::new);
        EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntities.HAMSTER_BLOCK_HIDER.get(), HamsterBlockHiderRenderer::new);
        EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntities.HAMSTER_PROJECTILE.get(), HamsterProjectileRenderer::new);
        AdorableHamsterPetsClient.initBlockEntityRenderers();

        // --- Register keybindings for Fabric ---
        ModKeyBindings.init();
        KeyMappingHelper.registerKeyMapping(ModKeyBindings.THROW_HAMSTER_KEY);
        KeyMappingHelper.registerKeyMapping(ModKeyBindings.TOGGLE_SUPPORTER_CROWN_KEY);
        KeyMappingHelper.registerKeyMapping(ModKeyBindings.DISMOUNT_HAMSTER_KEY);
        KeyMappingHelper.registerKeyMapping(ModKeyBindings.PET_HAMSTER_KEY);
        KeyMappingHelper.registerKeyMapping(ModKeyBindings.FORCE_MOUNT_HAMSTER_KEY);
        KeyMappingHelper.registerKeyMapping(ModKeyBindings.RIDE_HAMSTER_KEY);
        KeyMappingHelper.registerKeyMapping(ModKeyBindings.GENETICS_VISUALIZER_VAR_UP_KEY);
        KeyMappingHelper.registerKeyMapping(ModKeyBindings.GENETICS_VISUALIZER_VAR_DOWN_KEY);
        KeyMappingHelper.registerKeyMapping(ModKeyBindings.GENETICS_VISUALIZER_MUT_UP_KEY);
        KeyMappingHelper.registerKeyMapping(ModKeyBindings.GENETICS_VISUALIZER_MUT_DOWN_KEY);
        KeyMappingHelper.registerKeyMapping(ModKeyBindings.TOGGLE_PERFORMANCE_MODE_KEY);

        ParticleProviderRegistry.getInstance().register(ModParticles.ACORN_FLUTE_NOTE.get(),
                net.dawson.adorablehamsterpets.client.particle.AcornFluteNoteParticle.Factory::new);
        // --- Register Particle Provider ---
        for (RegistrySupplier<SimpleParticleType> particleSupplier : ModParticles.BEDDING_PARTICLES.values()) {
            ParticleProviderRegistry.getInstance().register(particleSupplier.get(), HamsterBeddingParticle.Factory::new);
        }

        for (PixieDustParticleTheme theme : PixieDustParticleTheme.values()) {
            RegistrySupplier<SimpleParticleType> supplier = ModParticles.PIXIE_DUST.get(theme);
            ParticleProviderRegistry.getInstance().register(supplier.get(), provider -> new PixieDustParticle.Factory(provider, theme));
        }

        // --- Register Block Jiggle Renderer ---
        LevelRenderEvents.COLLECT_SUBMITS.register(context -> {
            Minecraft client = Minecraft.getInstance();

            BlockJiggleRenderer.render(
                    client,
                    context.poseStack(),
                    context.submitNodeCollector(),
                    context.levelState().cameraRenderState.pos,
                    client.getDeltaTracker().getGameTimeDeltaPartialTick(client.isPaused())
            );
        });
    }
}
