package com.katanacombat.mixin.client;

import com.katanacombat.client.SheathStateHolder;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(AvatarRenderState.class)
public class AvatarRenderStateMixin implements SheathStateHolder {
    @Unique
    private final ItemStackRenderState katana$sheathState = new ItemStackRenderState();

    @Override
    public ItemStackRenderState katana$sheath() {
        return katana$sheathState;
    }
}
