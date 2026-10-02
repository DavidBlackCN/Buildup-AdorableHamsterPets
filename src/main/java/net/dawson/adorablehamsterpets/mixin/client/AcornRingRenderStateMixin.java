package net.dawson.adorablehamsterpets.mixin.client;

import net.dawson.adorablehamsterpets.item.ModItems;
import net.minecraft.client.renderer.entity.state.ArmedEntityRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ArmedEntityRenderState.class)
public abstract class AcornRingRenderStateMixin {
    @Inject(method = "extractArmedEntityRenderState", at = @At("RETURN"))
    private static void adorablehamsterpets$hideWornRing(LivingEntity entity, ArmedEntityRenderState state, ItemModelResolver resolver, float partialTicks, CallbackInfo ci) {
        if (entity instanceof Player && entity.getOffhandItem().is(ModItems.ACORN_RING.get())) {
            (state.mainArm == HumanoidArm.RIGHT ? state.leftHandItemState : state.rightHandItemState).clear();
        }
    }
}
