package com.katanacombat.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;

/** Ножны на левом бедре: рукоять вперёд-вверх, конец назад-вниз. */
public class SheathRenderLayer extends RenderLayer<AvatarRenderState, PlayerModel> {
    public SheathRenderLayer(RenderLayerParent<AvatarRenderState, PlayerModel> parent) {
        super(parent);
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector collector, int light,
                       AvatarRenderState state, float yRot, float xRot) {
        ItemStackRenderState sheath = ((SheathStateHolder) state).katana$sheath();
        if (sheath.isEmpty() || state.isInvisible) return;

        poseStack.pushPose();
        // привязка к торсу: ножны наклоняются и приседают вместе с ним
        getParentModel().body.translateAndRotate(poseStack);
        poseStack.translate(5.4F / 16.0F, 10.5F / 16.0F, 0.0F); // +X — левая сторона игрока
        poseStack.mulPose(Axis.XP.rotationDegrees(65.0F));
        poseStack.mulPose(Axis.YP.rotationDegrees(90.0F));
        poseStack.scale(0.85F, 0.85F, 0.85F);
        sheath.submit(poseStack, collector, light, OverlayTexture.NO_OVERLAY, state.outlineColor);
        poseStack.popPose();
    }
}
