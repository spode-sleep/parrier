package org.lilbrocodes.parrier.networking;

import net.minecraft.server.level.ServerPlayer;
import org.lilbrocodes.parrier.Parrier;
import org.lilbrocodes.parrier.registries.ModItems;
import top.theillusivec4.curios.api.CuriosApi;

public class ParryReceiver {
    public void handle(ServerPlayer player) {
        boolean hasAmulet = CuriosApi.getCuriosInventory(player)
                .map(handler -> handler.isEquipped(ModItems.AMULET_OF_ULTRAKILL.get()))
                .orElse(false);

        if (!hasAmulet) return;

        Parrier.parryTicksList.put(player.getUUID(), 4);
    }
}
