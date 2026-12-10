package com.simpletiers.registry;

import com.simpletiers.SimpleTiers;
import com.simpletiers.tier.TierData;
import net.minecraft.core.component.DataComponentType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModComponents {
    public static final DeferredRegister.DataComponents COMPONENTS =
            DeferredRegister.createDataComponents(SimpleTiers.MODID);

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<TierData>> TIER_DATA =
            COMPONENTS.registerComponentType("tier_data", builder -> builder
                    .persistent(TierData.CODEC)
                    .networkSynchronized(TierData.STREAM_CODEC));

    private ModComponents() {}
}
