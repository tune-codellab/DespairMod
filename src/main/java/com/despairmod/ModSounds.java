package com.despairmod;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModSounds
{
    public static final DeferredRegister<SoundEvent> SOUND_EVENTS =
            DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, DespairMod.MODID);

    public static final RegistryObject<SoundEvent> STAGE_1 = registerSoundEvent("stage_1");
    public static final RegistryObject<SoundEvent> STAGE_2_TO_4 = registerSoundEvent("stage_2_to_4");
    public static final RegistryObject<SoundEvent> STAGE_5_TO_7 = registerSoundEvent("stage_5_to_7");
    public static final RegistryObject<SoundEvent> STAGE_8_TO_9 = registerSoundEvent("stage_8_to_9");
    public static final RegistryObject<SoundEvent> STAGE_10 = registerSoundEvent("stage_10");
    public static final RegistryObject<SoundEvent> DESPAIR_REMNANT = registerSoundEvent("despair_remnant");
    public static final RegistryObject<SoundEvent> HOPE_CLUSTER = registerSoundEvent("hope_cluster");

    private static RegistryObject<SoundEvent> registerSoundEvent(String name)
    {
        return SOUND_EVENTS.register(name, () -> SoundEvent.createVariableRangeEvent(new ResourceLocation(DespairMod.MODID, name)));
    }

    public static void register(IEventBus eventBus)
    {
        SOUND_EVENTS.register(eventBus);
    }

    private ModSounds()
    {
    }
}
