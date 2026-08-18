package com.github.eterdelta.broomsmod.registry;

import com.github.eterdelta.broomsmod.BroomsMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class BroomsSounds {

    public static final DeferredRegister<SoundEvent> SOUND_EVENTS = DeferredRegister.create(Registries.SOUND_EVENT, BroomsMod.MODID);

    public static final DeferredHolder<SoundEvent, SoundEvent> BROOM_DESTROY = register("entity.wooden_broom.destroy");
    public static final DeferredHolder<SoundEvent, SoundEvent> BROOM_FALL = register("entity.wooden_broom.fall");

    private static DeferredHolder<SoundEvent, SoundEvent> register(String name) {
        ResourceLocation id = BroomsMod.id(name);
        return SOUND_EVENTS.register(name, () -> SoundEvent.createVariableRangeEvent(id));
    }
}
