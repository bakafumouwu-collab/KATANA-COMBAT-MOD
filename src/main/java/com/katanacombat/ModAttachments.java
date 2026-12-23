package com.katanacombat;

import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.world.item.ItemStack;

public final class ModAttachments {
    /** Что висит у игрока на поясе. Видно всем клиентам, в мир не сохраняется. */
    public static final AttachmentType<ItemStack> WORN = AttachmentRegistry.create(
            KatanaCombat.id("worn"),
            builder -> builder.syncWith(ItemStack.OPTIONAL_STREAM_CODEC, AttachmentSyncPredicate.all()));

    public static void register() {}

    private ModAttachments() {}
}
