package com.katanacombat.client;

import com.katanacombat.ModForges;
import com.katanacombat.item.KatanaItem;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.MenuScreens;

public final class KatanaCombatClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        KatanaKeybinds.register();
        MenuScreens.register(ModForges.MENU, ForgeScreen::new);
        KatanaItem.localSprinting = () -> {
            var player = Minecraft.getInstance().player;
            return player != null && player.isSprinting();
        };
    }
}
