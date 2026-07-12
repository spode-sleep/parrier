package org.lilbrocodes.parrier.util;

import net.neoforged.fml.loading.FMLEnvironment;

public class Environment {
    public static boolean isClient() {
        return FMLEnvironment.dist.isClient();
    }
}
