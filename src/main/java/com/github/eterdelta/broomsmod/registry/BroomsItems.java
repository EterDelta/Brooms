package com.github.eterdelta.broomsmod.registry;

import com.github.eterdelta.broomsmod.BroomsMod;
import com.github.eterdelta.broomsmod.item.WoodenBroomItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class BroomsItems {

    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(BroomsMod.MODID);

    public static final DeferredItem<WoodenBroomItem> WOODEN_BROOM = ITEMS.registerItem(
            "wooden_broom", WoodenBroomItem::new, () -> new Item.Properties().stacksTo(1).enchantable(10));

    public static void addToCreativeTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.accept(WOODEN_BROOM);
        }
    }
}