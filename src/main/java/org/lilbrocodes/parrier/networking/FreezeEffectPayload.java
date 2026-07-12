package org.lilbrocodes.parrier.networking;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import org.lilbrocodes.parrier.Parrier;

import java.util.HashMap;
import java.util.Map;

public record FreezeEffectPayload(Map<String, Boolean> state) implements CustomPacketPayload {
    public static final Type<FreezeEffectPayload> TYPE = new Type<>(Parrier.FREEZE_S2C_ID);

    public static final StreamCodec<RegistryFriendlyByteBuf, FreezeEffectPayload> STREAM_CODEC = new StreamCodec<>() {
        @Override
        public FreezeEffectPayload decode(RegistryFriendlyByteBuf buf) {
            int size = buf.readVarInt();
            Map<String, Boolean> state = new HashMap<>();

            for (int i = 0; i < size; i++) {
                String key = buf.readUtf();
                boolean value = buf.readBoolean();
                state.put(key, value);
            }

            return new FreezeEffectPayload(state);
        }

        @Override
        public void encode(RegistryFriendlyByteBuf buf, FreezeEffectPayload payload) {
            buf.writeVarInt(payload.state().size());

            for (Map.Entry<String, Boolean> entry : payload.state().entrySet()) {
                buf.writeUtf(entry.getKey());
                buf.writeBoolean(entry.getValue());
            }
        }
    };

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
