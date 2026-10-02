package net.dawson.adorablehamsterpets.entity.client;

import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.renderer.base.RenderPassInfo;
import com.geckolib.renderer.layer.builtin.AutoGlowingGeoLayer;
import net.dawson.adorablehamsterpets.entity.custom.HamsterEntity;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;

/** Fullbright eye mask; captures entity state before deferred rendering. */
public final class RedstoneFeverEyesRenderLayer
        extends AutoGlowingGeoLayer<HamsterEntity, Void, LivingEntityRenderState> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(
            "adorablehamsterpets", "textures/entity/hamster/appearance/conditions/redstone_fever/eyes.png");
    private static final DataTicket<Boolean> VISIBLE = DataTicket.create(
            "adorablehamsterpets:fever_eyes_visible", Boolean.class);

    public RedstoneFeverEyesRenderLayer(HamsterRenderer renderer) {
        super(renderer);
    }

    @Override
    public void addRenderData(HamsterEntity entity, Void relatedObject,
                              LivingEntityRenderState state, float partialTick) {
        state.addGeckolibData(VISIBLE, entity.hasRedstoneFever() && !entity.isInvisible());
    }

    @Override
    protected Identifier getTextureResource(LivingEntityRenderState state) {
        return TEXTURE;
    }

    @Override
    public void submitRenderTask(RenderPassInfo<LivingEntityRenderState> pass, SubmitNodeCollector collector) {
        if (pass.getOrDefaultGeckolibData(VISIBLE, false)) {
            super.submitRenderTask(pass, collector);
        }
    }
}
