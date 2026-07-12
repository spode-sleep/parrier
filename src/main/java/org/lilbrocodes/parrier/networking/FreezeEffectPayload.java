package org.lilbrocodes.parrier.networking;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;
import org.lilbrocodes.parrier.client.ParrierClient;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

public class FreezeEffectPayload {
    private final Map<String, Boolean> state;

    public FreezeEffectPayload(Map<String, Boolean> state) {
        this.state = state;
    }

    public Map<String, Boolean> state() {
        return state;
    }

    public static void encode(FreezeEffectPayload msg, FriendlyByteBuf buf) {
        buf.writeVarInt(msg.state.size());

        for (Map.Entry<String, Boolean> entry : msg.state.entrySet()) {
            buf.writeUtf(entry.getKey());
            buf.writeBoolean(entry.getValue());
        }
    }

    public static FreezeEffectPayload decode(FriendlyByteBuf buf) {
        int size = buf.readVarInt();

        Map<String, Boolean> state = new HashMap<>();

        for (int i = 0; i < size; i++) {
            String key = buf.readUtf();
            boolean value = buf.readBoolean();
            state.put(key, value);
        }

        return new FreezeEffectPayload(state);
    }

    public static void handle(FreezeEffectPayload msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> ParrierClient.handleFreezePacket(msg));
        ctx.get().setPacketHandled(true);
    }
}
