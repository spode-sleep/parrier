package org.lilbrocodes.parrier.registries;

import net.minecraft.world.item.Item;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.lilbrocodes.parrier.Parrier;
import org.lilbrocodes.parrier.item.AmuletOfUltrakillItem;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, Parrier.MOD_ID);

    public static final RegistryObject<Item> AMULET_OF_ULTRAKILL = ITEMS.register("amulet_of_ultrakill",
            () -> new AmuletOfUltrakillItem(new Item.Properties()));
}
