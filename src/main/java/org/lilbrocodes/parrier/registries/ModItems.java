package org.lilbrocodes.parrier.registries;

import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.lilbrocodes.parrier.Parrier;
import org.lilbrocodes.parrier.item.AmuletOfUltrakillItem;

public class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Parrier.MOD_ID);

    public static final DeferredItem<AmuletOfUltrakillItem> AMULET_OF_ULTRAKILL = ITEMS.register(
            "amulet_of_ultrakill",
            () -> new AmuletOfUltrakillItem(new Item.Properties().stacksTo(1))
    );
}
