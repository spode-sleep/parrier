package org.lilbrocodes.parrier.item;

import net.minecraft.world.item.Item;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

/**
 * A Curios trinket that gates the Parrier parry mechanic (see {@link org.lilbrocodes.parrier.networking.ParryReceiver}).
 * It has no passive stat effects of its own - {@link ICurioItem} is implemented with all-default
 * methods purely so the item is recognized as a valid curio in any slot.
 */
public class AmuletOfUltrakillItem extends Item implements ICurioItem {
    public AmuletOfUltrakillItem(Properties properties) {
        super(properties);
    }
}
