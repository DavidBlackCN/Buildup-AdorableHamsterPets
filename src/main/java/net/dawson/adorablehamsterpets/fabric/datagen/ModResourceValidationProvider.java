package net.dawson.adorablehamsterpets.fabric.datagen;

import com.geckolib.loading.definition.animation.ActorAnimations;
import com.geckolib.loading.math.MathParser;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.loader.api.FabricLoader;
import net.dawson.adorablehamsterpets.command.ModCommands;
import net.minecraft.commands.Commands;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.resources.RegistryDataLoader;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PathPackResources;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.repository.ServerPacksSource;
import net.minecraft.server.packs.resources.MultiPackResourceManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.util.List;
import java.util.ArrayList;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

/** Uses the game's registry loader and GeckoLib's baker, rather than JSON syntax checks. */
public final class ModResourceValidationProvider implements DataProvider {
    private static final Logger LOGGER = LoggerFactory.getLogger(ModResourceValidationProvider.class);
    private final CompletableFuture<HolderLookup.Provider> registries;
    private final java.nio.file.Path generatedRoot;

    public ModResourceValidationProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        this.registries = registries;
        this.generatedRoot = output.getOutputFolder();
    }

    @Override
    public CompletableFuture<?> run(CachedOutput output) {
        return registries.thenAccept(lookup -> {
            validatePersistentFeatures();
            // 26.4 converts both the parse and suggestion trees at world load.
            new Commands(dispatcher -> ModCommands.register(dispatcher, Commands.createValidationContext(), Commands.CommandSelection.ALL));
            var repository = ServerPacksSource.createVanillaTrustedRepository();
            repository.reload();
            repository.setSelected(List.of("vanilla", "fabric"));
            var mod = FabricLoader.getInstance().getModContainer("adorablehamsterpets").orElseThrow();
            var packs = new ArrayList<>(repository.openAllSelected());
            var location = new PackLocationInfo("adorablehamsterpets-validation", Component.literal("AHP validation"), PackSource.BUILT_IN, Optional.empty());
            // Fabric datagen deliberately does not mount the mod's normal data pack.
            for (var root : mod.getRootPaths()) {
                if (Files.isDirectory(root.resolve("data"))) {
                    packs.add(new PathPackResources(location, root));
                }
            }
            // Earlier providers have finished; validate freshly generated recipes, not a
            // classpath snapshot copied by processResources before this datagen run.
            packs.add(new PathPackResources(location, this.generatedRoot));
            LOGGER.info("Validating data packs: {}", packs.stream().map(pack -> pack.location().id()).toList());
            try (var resources = new MultiPackResourceManager(PackType.SERVER_DATA, packs)) {
                if (!resources.getNamespaces().contains("adorablehamsterpets")) {
                    throw new IllegalStateException("Mod data pack missing from validation");
                }
                var keys = RegistryDataLoader.RELOADABLE_REGISTRIES.stream().map(RegistryDataLoader.RegistryData::key).toList();
                var context = lookup.listRegistries().filter(registry -> !keys.contains(registry.key())).toList();
                var loaded = RegistryDataLoader.load(resources, context, RegistryDataLoader.RELOADABLE_REGISTRIES, Runnable::run).join();
                long advancements = loaded.lookupOrThrow(Registries.ADVANCEMENT).listElements()
                        .filter(holder -> holder.key().identifier().getNamespace().equals("adorablehamsterpets")).count();
                if (advancements == 0) {
                    throw new IllegalStateException("No mod advancements were validated");
                }
                LOGGER.info("Validated {} reloadable registries including {} mod advancements", loaded.listRegistryKeys().count(), advancements);
                var guideRecipe = net.minecraft.resources.ResourceKey.create(Registries.RECIPE,
                        net.minecraft.resources.Identifier.fromNamespaceAndPath("adorablehamsterpets", "hamster_guide_book_from_crafting"));
                boolean guideEnabled = net.dawson.adorablehamsterpets.integration.guidebook.GuidebookIntegration.isAvailable();
                if (loaded.lookupOrThrow(Registries.RECIPE).get(guideRecipe).isPresent() != guideEnabled) {
                    throw new IllegalStateException("Guidebook recipe must follow optional Modonomicon availability");
                }
                if (guideEnabled) {
                    var combined = HolderLookup.Provider.create(java.util.stream.Stream.concat(context.stream(), loaded.listRegistries()));
                    net.dawson.adorablehamsterpets.integration.guidebook.ModonomiconBookValidation.validate(resources, combined);
                }
            }
            int animationCount = 0;
            var animations = mod.findPath("assets/adorablehamsterpets/geckolib/animations").orElseThrow();
            try (var files = Files.list(animations)) {
                for (var file : files.filter(path -> path.toString().endsWith(".json")).toList()) {
                    try (var reader = Files.newBufferedReader(file)) {
                        var definitions = ActorAnimations.GSON.fromJson(reader, ActorAnimations.class);
                        var parser = MathParser.create();
                        for (var entry : definitions.animations().entrySet()) {
                            // Bake individually: the aggregate baker logs and drops failed animations.
                            entry.getValue().bake(entry.getKey(), parser);
                            animationCount++;
                        }
                    }
                }
            } catch (IOException e) {
                throw new IllegalStateException("Cannot validate animation resources", e);
            }
            LOGGER.info("Validated {} GeckoLib animations", animationCount);
        });
    }

    private static void validatePersistentFeatures() {
        // Datagen runs in the client environment; force transformation of new render targets.
        try {
            Class.forName("net.minecraft.client.player.FirstPersonHandsAndItems");
            Class.forName("net.minecraft.client.renderer.entity.state.ArmedEntityRenderState");
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException("Missing target-version render state", e);
        }
        var owner = java.util.UUID.randomUUID();
        var other = java.util.UUID.randomUUID();
        var flute = new net.dawson.adorablehamsterpets.flute.FluteProgressState();
        flute.recordSuccessfulMount();
        flute.recordFeverPerformer(owner);
        if (!flute.qualifyReward(owner) || flute.qualifyReward(other)) throw new IllegalStateException("Reward qualification");
        var tag = new net.minecraft.nbt.CompoundTag();
        flute.writeNbt(tag);
        var restored = new net.dawson.adorablehamsterpets.flute.FluteProgressState();
        restored.readNbt(tag);
        if (!flute.createTransferData().equals(restored.createTransferData())) throw new IllegalStateException("Flute NBT round trip");
        var codec = net.dawson.adorablehamsterpets.flute.FluteProgressState.TransferData.CODEC;
        var encoded = codec.encodeStart(net.minecraft.nbt.NbtOps.INSTANCE, flute.createTransferData()).getOrThrow();
        if (!codec.parse(net.minecraft.nbt.NbtOps.INSTANCE, encoded).getOrThrow().equals(flute.createTransferData())) throw new IllegalStateException("Flute item codec round trip");
        if (restored.consumeReward(other) || !restored.consumeReward(owner) || restored.consumeReward(owner)) throw new IllegalStateException("Reward must be owner-bound and consumed once");
        restored.writeNbt(tag);
        flute.readNbt(tag);
        if (flute.consumeReward(owner)) throw new IllegalStateException("Consumed reward restored");
        var fever = new net.dawson.adorablehamsterpets.entity.custom.RedstoneFeverState();
        fever.setFevered(true);
        fever.setScarVariant(2);
        fever.setSunlightTicks(345);
        fever.setFirstLeadRescuerUuid(owner);
        fever.setFirstSunlightTargetUuid(other);
        fever.writeNbt(tag);
        var restoredFever = new net.dawson.adorablehamsterpets.entity.custom.RedstoneFeverState();
        restoredFever.readNbt(tag);
        if (!fever.createTransferData().equals(restoredFever.createTransferData())) throw new IllegalStateException("Fever NBT round trip");
        restoredFever.readNbt(new net.minecraft.nbt.CompoundTag());
        if (restoredFever.isFevered()) throw new IllegalStateException("Legacy hamster must default to healthy");
        var ringLocation = net.dawson.adorablehamsterpets.util.AcornRingUtil.Location.TRINKETS_HAND_RING;
        var ringCandidate = new net.dawson.adorablehamsterpets.util.AcornRingUtil.RingCandidate(owner, ringLocation, ringLocation);
        var resolution = net.dawson.adorablehamsterpets.util.AcornRingUtil.resolveAll(List.of(ringCandidate), null);
        if (resolution.size() != 1 || resolution.getFirst().assignIdentity() || !resolution.getFirst().staleLocations().isEmpty()) throw new IllegalStateException("Identified ring must retain identity");
        var legacy = new net.dawson.adorablehamsterpets.util.AcornRingUtil.RingCandidate(null, ringLocation, null);
        var migrated = net.dawson.adorablehamsterpets.util.AcornRingUtil.resolveAll(List.of(legacy), null).getFirst();
        if (!migrated.assignIdentity() || migrated.recoverLegacyExtras()) throw new IllegalStateException("Legacy single ring migration");
        LOGGER.info("Validated fever/flute persistence, one-time rewards and ring identity migration");
    }

    @Override
    public String getName() {
        return "Runtime resource validation";
    }
}
