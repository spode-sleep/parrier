package org.lilbrocodes.parrier.networking;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class ParryPayload {
    private final boolean bl;

    public ParryPayload(boolean bl) {
        this.bl = bl;
    }

    public static void encode(ParryPayload msg, FriendlyByteBuf buf) {
        buf.writeBoolean(msg.bl);
    }

    public static ParryPayload decode(FriendlyByteBuf buf) {
        return new ParryPayload(buf.readBoolean());
    }

    public static void handle(ParryPayload msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer player = ctx.get().getSender();
            if (player != null) {
                new ParryReceiver().handle(player);
            }
        });
        ctx.get().setPacketHandled(true);
    }
}
