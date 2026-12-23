package com.katanacombat.client;

import com.katanacombat.ModEntities;
import com.katanacombat.ModForges;
import com.katanacombat.item.KatanaItem;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.MenuScreens;

public final class KatanaCombatClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        KatanaKeybinds.register();
        EntityRendererRegistry.register(ModEntities.FALLEN_SAMURAI, context -> new FallenSamuraiRenderer<>(context));
        LivingEntityFeatureRendererRegistrationCallback.EVENT.register((type, renderer, helper, context) -> {
            if (renderer instanceof AvatarRenderer<?> avatarRenderer) {
                helper.register(new SheathRenderLayer(avatarRenderer));
            }
        });
        MenuScreens.register(ModForges.MENU, ForgeScreen::new);
        KatanaItem.localSprinting = () -> {
            var player = Minecraft.getInstance().player;
            return player != null && player.isSprinting();
        };
    }
}
