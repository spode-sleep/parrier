package org.lilbrocodes.parrier.networking;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;
import org.lilbrocodes.parrier.Parrier;

public class NetworkHandler {
    private static final String PROTOCOL_VERSION = "1";

    public static SimpleChannel INSTANCE;

    public static void register() {
        INSTANCE = NetworkRegistry.ChannelBuilder
                .named(new ResourceLocation(Parrier.MOD_ID, "main"))
                .networkProtocolVersion(() -> PROTOCOL_VERSION)
                .clientAcceptedVersions(PROTOCOL_VERSION::equals)
                .serverAcceptedVersions(PROTOCOL_VERSION::equals)
                .simpleChannel();

        int id = 0;
        INSTANCE.registerMessage(id++, ParryPayload.class, ParryPayload::encode, ParryPayload::decode, ParryPayload::handle);
        INSTANCE.registerMessage(id++, FreezeEffectPayload.class, FreezeEffectPayload::encode, FreezeEffectPayload::decode, FreezeEffectPayload::handle);
    }
}
