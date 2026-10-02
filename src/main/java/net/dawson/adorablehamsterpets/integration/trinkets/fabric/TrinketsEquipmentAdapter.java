package net.dawson.adorablehamsterpets.integration.trinkets.fabric;

import eu.pb4.trinkets.api.TrinketsApi;
import net.dawson.adorablehamsterpets.item.ModItems;
import net.minecraft.world.entity.player.Player;

/** Loaded only when Trinkets Updated is installed. Cosmetic slots grant no effects. */
public final class TrinketsEquipmentAdapter {
    public static boolean isAcornRingEquipped(Player player) {
        return TrinketsApi.getAttachment(player).equipped(ModItems.ACORN_RING.get(), false).stream()
                .anyMatch(slot -> "hand".equals(slot.slotType().group())
                        && "ring".equals(slot.slotType().name()) && slot.canApplyEffects());
    }
    private TrinketsEquipmentAdapter() {}
}
