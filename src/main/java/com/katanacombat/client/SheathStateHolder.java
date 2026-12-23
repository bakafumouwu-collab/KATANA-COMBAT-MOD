package com.katanacombat.client;

import net.minecraft.client.renderer.item.ItemStackRenderState;

/** Добавляется миксином в AvatarRenderState. */
public interface SheathStateHolder {
    ItemStackRenderState katana$sheath();
}
