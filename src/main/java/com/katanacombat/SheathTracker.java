package com.katanacombat;

import com.katanacombat.item.KatanaItem;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

/**
 * Сервер решает, что висит на поясе (чужой инвентарь клиент не видит):
 * катана в руке обнажена — пустые ножны; катана на панели быстрого доступа — катана в ножнах;
 * катана в ножнах в руке — на поясе ничего, она уже в руке.
 */
public final class SheathTracker {
    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(server ->
                server.getPlayerList().getPlayers().forEach(SheathTracker::update));
    }

    private static void update(ServerPlayer player) {
        Inventory inventory = player.getInventory();
        ItemStack main = player.getMainHandItem();

        // убранная из руки катана автоматически оказывается в ножнах
        for (int i = 0; i <= Inventory.SLOT_OFFHAND; i++) {
            ItemStack stack = inventory.getItem(i);
            if (stack != main && stack.getItem() instanceof KatanaItem) stack.remove(ModComponents.DRAWN);
        }

        ItemStack worn = ItemStack.EMPTY;
        if (!player.isSpectator() && player.isAlive()) {
            if (main.getItem() instanceof KatanaItem) {
                if (main.has(ModComponents.DRAWN)) worn = appearance(main, "_scabbard");
            } else {
                for (int i = 0; i < Inventory.getSelectionSize(); i++) {
                    ItemStack stack = inventory.getItem(i);
                    if (stack.getItem() instanceof KatanaItem) {
                        worn = appearance(stack, "_worn");
                        break;
                    }
                }
            }
        }

        ItemStack current = player.getAttachedOrElse(ModAttachments.WORN, ItemStack.EMPTY);
        if (!ItemStack.matches(current, worn)) player.setAttached(ModAttachments.WORN, worn);
    }

    /** Отдельный стек только для показа: модель ножен нужной катаны. */
    private static ItemStack appearance(ItemStack katana, String suffix) {
        KatanaItem item = (KatanaItem) katana.getItem();
        ItemStack copy = new ItemStack(item);
        copy.set(DataComponents.ITEM_MODEL, KatanaCombat.id(item.type.id + suffix));
        if (katana.isEnchanted()) copy.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true);
        return copy;
    }

    private SheathTracker() {}
}
