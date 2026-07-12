package org.lilbrocodes.parrier.item;

import net.minecraft.world.item.Item;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

/**
 * Curio worn in any Curios slot that gates the parry mechanic (see
 * {@link org.lilbrocodes.parrier.networking.ParryReceiver}). All of {@link ICurioItem}'s
 * methods are default, so implementing the interface with an empty body is enough to make
 * this a valid curio in any slot with no additional passive behavior.
 */
public class AmuletOfUltrakillItem extends Item implements ICurioItem {
    public AmuletOfUltrakillItem(Properties properties) {
        super(properties);
    }
}
