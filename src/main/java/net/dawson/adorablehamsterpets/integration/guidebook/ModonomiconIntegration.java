package net.dawson.adorablehamsterpets.integration.guidebook;

import com.klikli_dev.modonomicon.registry.DynamicTextMacroRegistry;
import net.dawson.adorablehamsterpets.config.ConfigDataCache;
import net.dawson.adorablehamsterpets.config.Configs;
import net.dawson.adorablehamsterpets.entity.custom.genetics.HamsterPaletteManager;
import java.util.HashMap;
import java.util.Map;
import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

public final class ModonomiconIntegration {
    private ModonomiconIntegration() {}

    public static void init() {
        DynamicTextMacroRegistry.register(GuidebookIntegration.BOOK_ID, ModonomiconIntegration::macros);
    }

    public static Map<String, String> macros() {
        Map<String, String> values = new HashMap<>();
        values.put("BASE_PALETTES", String.valueOf(HamsterPaletteManager.PALETTE_REGISTRY.size()));
        long wildPalettes = HamsterPaletteManager.PALETTE_REGISTRY.values().stream()
                .filter(p -> ConfigDataCache.getAllowedWildOverlayZones().contains(p.zone())).count();
        values.put("WILD_OVERLAYS", String.valueOf(wildPalettes * (HamsterPaletteManager.OVERLAY_PATTERN_NAMES.size() - 1)));
        values.put("TOTAL_WILD_VARIANTS", String.valueOf(HamsterPaletteManager.calculateTotalWildVariants()));
        values.put("TOTAL_WILD_PLUS_BREEDING_SAMPLE_VARIANTS", String.valueOf(HamsterPaletteManager.calculateTotalWildVariants() * 3L));
        values.put("TOTAL_POSSIBLE_VARIANTS", String.valueOf(HamsterPaletteManager.calculateTotalPossibleVariants()));
        values.put("LURE_ITEM", itemName(Configs.AHP_ITEMS.lureItems));
        values.put("PACIFIST_ITEM", itemName(Configs.AHP_MAIN.becomePacifistItems));
        values.put("NEUTRAL_ITEM", itemName(Configs.AHP_MAIN.becomeNeutralItems));
        values.put("MENACE_ITEM", itemName(Configs.AHP_MAIN.becomeMenaceItems));
        values.put("RESURRECTION_TRIBUTE", itemName(Configs.AHP_MAIN.resurrectionTributes));
        values.put("KEY_SNEAK", "key.sneak");
        values.put("KEY_THROW", "key.adorablehamsterpets.throw_hamster");
        return values;
    }

    // Macro suppliers run on the server. Preserve translation keys for each client's language,
    // and avoid ConfigDataCache's client-only item-name helper.
    private static String itemName(List<String> configuredItems) {
        if (configuredItems.isEmpty()) return "block.minecraft.air";
        String value = configuredItems.getFirst();
        boolean tag = value.startsWith("#");
        var id = Identifier.tryParse(tag ? value.substring(1) : value);
        if (id == null) return value;
        if (tag) {
            for (var holder : BuiltInRegistries.ITEM.getTagOrEmpty(TagKey.<Item>create(Registries.ITEM, id))) {
                return holder.value().getDescriptionId();
            }
            return value;
        }
        if (!BuiltInRegistries.ITEM.containsKey(id)) return value;
        return BuiltInRegistries.ITEM.getValue(id).getDescriptionId();
    }
}
