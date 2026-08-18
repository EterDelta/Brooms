package com.github.eterdelta.broomsmod.registry;

import com.github.eterdelta.broomsmod.BroomsMod;
import com.github.eterdelta.broomsmod.entity.WoodenBroomEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class BroomsEntities {

    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(Registries.ENTITY_TYPE, BroomsMod.MODID);

    public static final DeferredHolder<EntityType<?>, EntityType<WoodenBroomEntity>> WOODEN_BROOM = registerBroom(WoodenBroomEntity::new, "wooden_broom");

    public static <T extends Entity> DeferredHolder<EntityType<?>, EntityType<T>> registerBroom(EntityType.EntityFactory<T> entity, String name) {
        return ENTITIES.register(name,
                key -> EntityType.Builder.of(entity, MobCategory.MISC).sized(0.7F, 0.6F).build(
                        net.minecraft.resources.ResourceKey.create(Registries.ENTITY_TYPE, key)));
    }
}
