package com.simpletiers.registry;

import com.simpletiers.SimpleTiers;
import com.simpletiers.menu.TierUpgradeMenu;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModMenus {
    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(Registries.MENU, SimpleTiers.MODID);

    public static final DeferredHolder<MenuType<?>, MenuType<TierUpgradeMenu>> TIER_UPGRADE =
            MENUS.register("tier_upgrade",
                    () -> IMenuTypeExtension.create((id, inv, buf) -> new TierUpgradeMenu(id, inv)));

    private ModMenus() {}
}
