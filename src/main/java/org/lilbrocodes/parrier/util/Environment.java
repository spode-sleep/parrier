package org.lilbrocodes.parrier.util;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.loading.FMLLoader;

public class Environment {
    public static boolean isClient() {
        return FMLLoader.getDist() == Dist.CLIENT;
    }
}
