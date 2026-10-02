package net.dawson.adorablehamsterpets.util;

import net.dawson.adorablehamsterpets.advancement.criterion.ModCriteria;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * Server-wide pending advancement credit for players offline when sunlight curing completes.
 */
public final class RedstoneFeverCureCreditState extends SavedData {

    /* ─────────────────────────────────────────────────────────────────────────────
     *        Constants
     * ─────────────────────────────────────────────────────────────────────────────*/

    private static final com.mojang.serialization.Codec<RedstoneFeverCureCreditState> CODEC =
            com.mojang.serialization.Codec.STRING.listOf().optionalFieldOf("Players", java.util.List.of())
                    .xmap(RedstoneFeverCureCreditState::fromPlayers,
                            state -> state.pendingPlayers.stream().map(UUID::toString).sorted().toList()).codec();
    private static final net.minecraft.world.level.saveddata.SavedDataType<RedstoneFeverCureCreditState> TYPE =
            new net.minecraft.world.level.saveddata.SavedDataType<>(
                    net.minecraft.resources.Identifier.fromNamespaceAndPath("adorablehamsterpets", "redstone_fever_cure_credit"),
                    RedstoneFeverCureCreditState::new, CODEC, DataFixTypes.SAVED_DATA_COMMAND_STORAGE);

    /* ──────────────────────────────────────────────────────────────────────────────
     *        Instance Fields
     * ─────────────────────────────────────────────────────────────────────────────*/

    private final Set<UUID> pendingPlayers = new HashSet<>();

    /* ─────────────────────────────────────────────────────────────────────────────
     *        Static Utilities
     * ─────────────────────────────────────────────────────────────────────────────*/

    public static void awardOrQueue(ServerLevel world, UUID playerUuid) {
        ServerPlayer player = world.getServer().getPlayerList().getPlayer(playerUuid);
        if (player != null) {
            // Online credit resolves immediately and never enters persistent queue
            ModCriteria.SUNSHINE_CURING.get().trigger(player);
            return;
        }
        RedstoneFeverCureCreditState state = get(world);
        if (state.pendingPlayers.add(playerUuid)) state.setDirty();
    }

    public static void consume(ServerPlayer player) {
        // Set removal makes reconnect consumption idempotent
        RedstoneFeverCureCreditState state = get(player.level());
        if (state.pendingPlayers.remove(player.getUUID())) {
            ModCriteria.SUNSHINE_CURING.get().trigger(player);
            state.setDirty();
        }
    }

    /* ────────────────────────────────────────────────────────────────────────────
     *        Overrides
     * ───────────────────────────────────────────────────────────────────────────────*/

    private static RedstoneFeverCureCreditState get(ServerLevel world) {
        return world.getServer().overworld().getDataStorage().computeIfAbsent(TYPE);
    }

    private static RedstoneFeverCureCreditState fromPlayers(java.util.List<String> players) {
        RedstoneFeverCureCreditState state = new RedstoneFeverCureCreditState();
        for (String player : players) {
            try {
                state.pendingPlayers.add(UUID.fromString(player));
            } catch (IllegalArgumentException ignored) {
                // Ignore malformed legacy entries without blocking remaining credits.
            }
        }
        return state;
    }
}
