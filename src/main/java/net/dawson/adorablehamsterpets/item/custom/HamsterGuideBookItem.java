package net.dawson.adorablehamsterpets.item.custom;

import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.dawson.adorablehamsterpets.integration.guidebook.GuidebookIntegration;

/** Keeps the saved item ID valid even when the optional book mod is absent. */
public final class HamsterGuideBookItem extends Item {
    public HamsterGuideBookItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (GuidebookIntegration.isAvailable()) {
            if (level.isClientSide()) GuidebookIntegration.open(player);
        } else if (!level.isClientSide()) {
            player.sendOverlayMessage(Component.translatable("message.adorablehamsterpets.guidebook_unavailable"));
        }
        return InteractionResult.SUCCESS;
    }
}
