package org.lilbrocodes.parrier.networking;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.lilbrocodes.parrier.Parrier;

public record ParryPayload(boolean bl) implements CustomPacketPayload {
    public static final Type<ParryPayload> TYPE = new Type<>(Parrier.PARRY_C2S_ID);

    public static final StreamCodec<RegistryFriendlyByteBuf, ParryPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.BOOL, ParryPayload::bl,
            ParryPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(ParryPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player) {
                new ParryReceiver().handle(player);
            }
        });
    }
}
