package org.lilbrocodes.parrier.registries;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.lilbrocodes.parrier.Parrier;

public class Sounds {
    public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, Parrier.MOD_ID);

    public static final RegistryObject<SoundEvent> PARRY = SOUNDS.register("parry",
            () -> SoundEvent.createVariableRangeEvent(new ResourceLocation(Parrier.MOD_ID, "parry")));
}
