package net.dawson.adorablehamsterpets.util.fabric;

import net.dawson.adorablehamsterpets.platform.Platform;
import net.dawson.adorablehamsterpets.component.ModDataComponentTypes;
import net.dawson.adorablehamsterpets.integration.trinkets.fabric.TrinketsEquipmentAdapter;
import net.dawson.adorablehamsterpets.integration.trinkets.fabric.TrinketsLifecycleAdapter;
import net.dawson.adorablehamsterpets.util.AcornRingUtil;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public final class AcornRingUtilImpl {

    public static boolean isEquippedInOptionalSlot(Player player) {
        boolean trinketsAvailable = Platform.isModLoaded("trinkets_updated");
        boolean trinketsEquipped = trinketsAvailable
                && TrinketsEquipmentAdapter.isAcornRingEquipped(player);
        return trinketsEquipped;
    }

    public static void registerPlatformCallbacks() {
        if (Platform.isModLoaded("trinkets_updated")) {
            TrinketsLifecycleAdapter.registerCallbacks();
        }
    }

    public static boolean reconcilePlatform(
            ServerPlayer player,
            @Nullable AcornRingUtil.Location preferredLocation,
            Set<UUID> removedIdentities) {
        List<AcornRingUtil.EquippedRing> equippedRings = new ArrayList<>();

        if (Platform.isModLoaded("trinkets_updated")
                && !TrinketsLifecycleAdapter.collect(player, equippedRings)) {
            return false;
        }

        AcornRingUtil.reconcile(player, equippedRings, removedIdentities, preferredLocation);
        return true;
    }

    public static UUID getIdPlatform(ItemStack stack) {
        return stack.get(ModDataComponentTypes.ACORN_RING_IDENTITY.get());
    }

    public static void setIdPlatform(ItemStack stack, UUID id) {
        stack.set(ModDataComponentTypes.ACORN_RING_IDENTITY.get(), id);
    }

    public static String getLastLocationPlatform(ItemStack stack) {
        return stack.get(ModDataComponentTypes.ACORN_RING_LAST_LOCATION.get());
    }

    public static void setLastLocationPlatform(ItemStack stack, String serializedName) {
        if (serializedName.isEmpty()) {
            stack.remove(ModDataComponentTypes.ACORN_RING_LAST_LOCATION.get());
        } else {
            stack.set(ModDataComponentTypes.ACORN_RING_LAST_LOCATION.get(), serializedName);
        }
    }

    private AcornRingUtilImpl() {}
}
