package net.dawson.adorablehamsterpets.mixin.client;

import net.dawson.adorablehamsterpets.item.ModItems;
import net.minecraft.client.player.FirstPersonHandsAndItems;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.state.level.FirstPersonHandsAndItemsRenderState;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FirstPersonHandsAndItems.class)
public abstract class AcornRingFirstPersonMixin {
    @Inject(method = "extractRenderState", at = @At("RETURN"))
    private void adorablehamsterpets$hideWornRing(LocalPlayer player, float partialTicks, FirstPersonHandsAndItemsRenderState state, CallbackInfo ci) {
        if (state.offHandItem.is(ModItems.ACORN_RING.get())) {
            state.offHandItem = ItemStack.EMPTY;
            state.offHandRenderState.clear();
        }
    }
}
