package com.katanacombat.client;

import com.katanacombat.KatanaCombat;
import com.katanacombat.item.KatanaItem;
import com.katanacombat.network.KatanaActionPayload;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.event.client.player.ClientPreAttackCallback;
import net.minecraft.client.KeyMapping;
import org.lwjgl.glfw.GLFW;

public final class KatanaKeybinds {
    public static void register() {
        KeyMapping.Category category = KeyMapping.Category.register(KatanaCombat.id("main"));
        KeyMapping toggle = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.katana_combat.toggle", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_R, category));
        KeyMapping special = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.katana_combat.special", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_V, category));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggle.consumeClick()) send(KatanaActionPayload.TOGGLE);
            while (special.consumeClick()) send(KatanaActionPayload.SPECIAL);
        });

        // только анимация и эффект; return false оставляет обычную атаку Minecraft как есть
        ClientPreAttackCallback.EVENT.register((client, player, clicks) -> {
            if (clicks > 0 && player.getMainHandItem().getItem() instanceof KatanaItem) {
                send(KatanaActionPayload.SLASH);
            }
            return false;
        });
    }

    private static void send(int action) {
        if (ClientPlayNetworking.canSend(KatanaActionPayload.TYPE)) {
            ClientPlayNetworking.send(new KatanaActionPayload(action));
        }
    }

    private KatanaKeybinds() {}
}
