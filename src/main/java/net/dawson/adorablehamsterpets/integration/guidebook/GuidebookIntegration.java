package net.dawson.adorablehamsterpets.integration.guidebook;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import java.util.function.Consumer;

/** Dependency-free boundary: optional API classes are loaded only behind this gate. */
public final class GuidebookIntegration {
    public static final Identifier BOOK_ID = Identifier.fromNamespaceAndPath("adorablehamsterpets", "hamster_tips_guide_book");
    private static Consumer<Player> opener = player -> {};

    private GuidebookIntegration() {}

    public static boolean isAvailable() {
        return FabricLoader.getInstance().isModLoaded("modonomicon");
    }

    public static void setOpener(Consumer<Player> clientOpener) {
        opener = clientOpener;
    }

    public static void open(Player player) {
        opener.accept(player);
    }
}
