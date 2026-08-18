package com.github.eterdelta.broomsmod.registry;

import com.github.eterdelta.broomsmod.BroomsMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.Level;

public class BroomsEnchantments {

    public static final ResourceKey<Enchantment> AIR_SKILLS = createKey("air_skills");
    public static final ResourceKey<Enchantment> HOVERING = createKey("hovering");
    public static final ResourceKey<Enchantment> LAND_SKILLS = createKey("land_skills");
    public static final ResourceKey<Enchantment> SEA_BREEZE = createKey("seabreeze");

    public static int getLevel(Level level, ItemStack stack, ResourceKey<Enchantment> enchantment) {
        return stack.getEnchantmentLevel(level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(enchantment));
    }

    private static ResourceKey<Enchantment> createKey(String name) {
        return ResourceKey.create(Registries.ENCHANTMENT, BroomsMod.id(name));
    }
}
