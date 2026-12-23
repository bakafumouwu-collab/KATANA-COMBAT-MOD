package com.katanacombat.client;

import com.katanacombat.KatanaCombat;
import com.katanacombat.entity.FallenSamuraiEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import software.bernie.geckolib.model.DefaultedEntityGeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.base.GeoRenderState;

public class FallenSamuraiRenderer<R extends LivingEntityRenderState & GeoRenderState>
        extends GeoEntityRenderer<FallenSamuraiEntity, R> {
    public FallenSamuraiRenderer(EntityRendererProvider.Context context) {
        super(context, new DefaultedEntityGeoModel<>(KatanaCombat.id("fallen_samurai")));
        this.shadowRadius = 0.6F;
    }
}
