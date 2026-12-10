package com.simpletiers.registry;

import com.simpletiers.SimpleTiers;
import com.simpletiers.block.TierUpgradeTableBlock;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(SimpleTiers.MODID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(SimpleTiers.MODID);

    public static final DeferredBlock<TierUpgradeTableBlock> TIER_UPGRADE_TABLE = BLOCKS.registerBlock(
            "tier_upgrade_table",
            TierUpgradeTableBlock::new,
            BlockBehaviour.Properties.ofFullCopy(Blocks.SMITHING_TABLE));

    public static final DeferredItem<BlockItem> TIER_UPGRADE_TABLE_ITEM =
            ITEMS.registerSimpleBlockItem(TIER_UPGRADE_TABLE);

    private ModBlocks() {}
}
