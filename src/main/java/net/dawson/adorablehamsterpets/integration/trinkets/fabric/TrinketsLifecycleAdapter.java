package net.dawson.adorablehamsterpets.integration.trinkets.fabric;

import eu.pb4.trinkets.api.TrinketsApi;
import eu.pb4.trinkets.api.TrinketSlotAccess;
import eu.pb4.trinkets.api.event.TrinketDropCallback;
import eu.pb4.trinkets.api.event.TrinketEquipCallback;
import eu.pb4.trinkets.api.event.TrinketUnequipCallback;
import net.dawson.adorablehamsterpets.item.ModItems;
import net.dawson.adorablehamsterpets.util.AcornRingUtil;
import net.minecraft.server.level.ServerPlayer;
import java.util.List;

public final class TrinketsLifecycleAdapter {
    public static boolean collect(ServerPlayer player, List<AcornRingUtil.EquippedRing> rings) {
        for (var slot : TrinketsApi.getAttachment(player).equipped(ModItems.ACORN_RING.get(), false)) {
            if (supported(slot)) rings.add(new AcornRingUtil.EquippedRing(
                    AcornRingUtil.Location.TRINKETS_HAND_RING, slot.get(), slot::set));
        }
        return true;
    }

    public static void registerCallbacks() {
        TrinketEquipCallback.EVENT.register((stack, slot, entity) -> {
            if (supported(slot) && entity instanceof ServerPlayer player && stack.is(ModItems.ACORN_RING.get()))
                AcornRingUtil.reconcileImmediately(player, AcornRingUtil.Location.TRINKETS_HAND_RING, stack);
        });
        TrinketUnequipCallback.EVENT.register((stack, slot, entity) -> {
            if (supported(slot) && entity instanceof ServerPlayer player && stack.is(ModItems.ACORN_RING.get()))
                AcornRingUtil.defer(player, stack);
        });
        TrinketDropCallback.EVENT.register((rule, stack, slot, entity) -> {
            if (supported(slot) && entity instanceof ServerPlayer player && stack.is(ModItems.ACORN_RING.get()))
                AcornRingUtil.defer(player, stack);
            return rule;
        });
    }

    private static boolean supported(TrinketSlotAccess slot) {
        return !slot.cosmetic() && AcornRingUtil.isSupportedTrinketsSlot(slot.slotType().group(), slot.slotType().name());
    }
    private TrinketsLifecycleAdapter() {}
}
