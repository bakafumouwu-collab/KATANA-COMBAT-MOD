package com.katanacombat;

import com.mojang.serialization.Codec;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.codec.ByteBufCodecs;

public final class ModComponents {
    /** Есть на предмете — катана обнажена, нет — в ножнах. */
    public static final DataComponentType<Boolean> DRAWN = Registry.register(
            BuiltInRegistries.DATA_COMPONENT_TYPE,
            KatanaCombat.id("drawn"),
            DataComponentType.<Boolean>builder()
                    .persistent(Codec.BOOL)
                    .networkSynchronized(ByteBufCodecs.BOOL)
                    .build());

    /** Уровень улучшения 1–4. */
    public static final DataComponentType<Integer> LEVEL = Registry.register(
            BuiltInRegistries.DATA_COMPONENT_TYPE,
            KatanaCombat.id("level"),
            DataComponentType.<Integer>builder()
                    .persistent(Codec.INT)
                    .networkSynchronized(ByteBufCodecs.VAR_INT)
                    .build());

    public static void register() {}

    private ModComponents() {}
}
