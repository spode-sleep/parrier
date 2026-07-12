package org.lilbrocodes.parrier.registries;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.lilbrocodes.parrier.Parrier;

public class Sounds {
    public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(Registries.SOUND_EVENT, Parrier.MOD_ID);

    public static final DeferredHolder<SoundEvent, SoundEvent> PARRY = SOUNDS.register(
            "parry",
            () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(Parrier.MOD_ID, "parry"))
    );
}
