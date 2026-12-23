package com.katanacombat.network;

import com.katanacombat.KatanaCombat;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Клиент -> сервер: какое действие нажал игрок. */
public record KatanaActionPayload(int action) implements CustomPacketPayload {
    public static final int TOGGLE = 0;
    public static final int SLASH = 1;
    public static final int SPECIAL = 2;

    public static final Type<KatanaActionPayload> TYPE = new Type<>(KatanaCombat.id("action"));
    public static final StreamCodec<RegistryFriendlyByteBuf, KatanaActionPayload> CODEC =
            StreamCodec.composite(ByteBufCodecs.VAR_INT, KatanaActionPayload::action, KatanaActionPayload::new);

    @Override
    public Type<KatanaActionPayload> type() {
        return TYPE;
    }
}
