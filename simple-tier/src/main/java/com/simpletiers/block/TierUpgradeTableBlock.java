package com.simpletiers.block;

import com.mojang.serialization.MapCodec;
import com.simpletiers.menu.TierUpgradeMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public class TierUpgradeTableBlock extends Block {
    public static final MapCodec<TierUpgradeTableBlock> CODEC = simpleCodec(TierUpgradeTableBlock::new);
    private static final Component TITLE = Component.translatable("block.simpletiers.tier_upgrade_table");

    public TierUpgradeTableBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide) {
            player.openMenu(getMenuProvider(state, level, pos));
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected MenuProvider getMenuProvider(BlockState state, Level level, BlockPos pos) {
        return new SimpleMenuProvider(
                (id, inv, player) -> new TierUpgradeMenu(id, inv, ContainerLevelAccess.create(level, pos)),
                TITLE);
    }
}
