package com.katanacombat.mixin.client;

import com.katanacombat.ModAttachments;
import com.katanacombat.client.SheathStateHolder;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AvatarRenderer.class)
public class AvatarRendererMixin {
    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/Avatar;Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;F)V",
            at = @At("TAIL"))
    private void katana$extractSheath(Avatar avatar, AvatarRenderState state, float partialTick, CallbackInfo ci) {
        ItemStack worn = avatar.getAttachedOrElse(ModAttachments.WORN, ItemStack.EMPTY);
        // пустой стек очищает состояние: объект state переиспользуется между кадрами
        Minecraft.getInstance().getItemModelResolver().updateForLiving(
                ((SheathStateHolder) state).katana$sheath(), worn, ItemDisplayContext.NONE, avatar);
    }
}
