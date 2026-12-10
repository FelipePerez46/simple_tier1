package com.simpletiers;

import com.simpletiers.registry.ModBlocks;
import com.simpletiers.registry.ModComponents;
import com.simpletiers.registry.ModMenus;
import net.minecraft.world.item.CreativeModeTabs;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;

@Mod(SimpleTiers.MODID)
public class SimpleTiers {
    public static final String MODID = "simpletiers";

    public SimpleTiers(IEventBus modBus) {
        ModComponents.COMPONENTS.register(modBus);
        ModBlocks.BLOCKS.register(modBus);
        ModBlocks.ITEMS.register(modBus);
        ModMenus.MENUS.register(modBus);
        modBus.addListener(SimpleTiers::addToCreativeTab);
    }

    private static void addToCreativeTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.FUNCTIONAL_BLOCKS) {
            event.accept(ModBlocks.TIER_UPGRADE_TABLE_ITEM);
        }
    }
}
