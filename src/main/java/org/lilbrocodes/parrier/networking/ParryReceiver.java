package org.lilbrocodes.parrier.networking;

import net.minecraft.server.level.ServerPlayer;
import org.lilbrocodes.parrier.Parrier;
import org.lilbrocodes.parrier.registries.ModItems;
import top.theillusivec4.curios.api.CuriosApi;

public class ParryReceiver {
    public void handle(ServerPlayer player) {
        // Gate the whole parry mechanic behind having the Amulet of Ultrakill equipped in a
        // Curios slot. If it's not equipped, don't arm the parry window at all.
        boolean hasAmulet = CuriosApi.getCuriosInventory(player)
                .map(handler -> handler.isEquipped(ModItems.AMULET_OF_ULTRAKILL.get()))
                .orElse(false);
        if (!hasAmulet) return;

        Parrier.parryTicksList.put(player.getUUID(), 4);
    }
}
