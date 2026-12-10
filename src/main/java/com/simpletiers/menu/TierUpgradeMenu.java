package com.simpletiers.menu;

import com.simpletiers.registry.ModMenus;
import com.simpletiers.tier.TierLogic;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * Slots: 0 item | 1 material base | 2 ametista | 3 lápis-lazúli | 4 redstone | 5 resultado | 6..41 inventário.
 * Custo por upgrade: o item + 1 de cada material. Sempre dá certo e sobe 1 categoria.
 */
public class TierUpgradeMenu extends AbstractContainerMenu {
    public static final int SLOT_ITEM = 0, SLOT_MATERIAL = 1, SLOT_AMETHYST = 2, SLOT_LAPIS = 3, SLOT_REDSTONE = 4;
    public static final int SLOT_RESULT = 5;
    private static final int INV_START = 6, INV_END = 42;

    private final ContainerLevelAccess access;
    private final Player player;

    private final SimpleContainer inputs = new SimpleContainer(5) {
        @Override
        public void setChanged() {
            super.setChanged();
            TierUpgradeMenu.this.slotsChanged(this);
        }
    };
    private final ResultContainer result = new ResultContainer();

    public TierUpgradeMenu(int id, Inventory inv) {
        this(id, inv, ContainerLevelAccess.NULL);
    }

    public TierUpgradeMenu(int id, Inventory inv, ContainerLevelAccess access) {
        super(ModMenus.TIER_UPGRADE.get(), id);
        this.access = access;
        this.player = inv.player;

        addSlot(new Slot(inputs, SLOT_ITEM, 8, 35) {
            @Override public boolean mayPlace(ItemStack stack) { return TierLogic.isEligible(stack); }
        });
        addSlot(new Slot(inputs, SLOT_MATERIAL, 30, 35) {
            @Override public boolean mayPlace(ItemStack stack) {
                ItemStack target = inputs.getItem(SLOT_ITEM);
               return !target.isEmpty() && target.getItem().isValidRepairItem(target, stack);
            }
        });
        addSlot(new Slot(inputs, SLOT_AMETHYST, 52, 35) {
            @Override public boolean mayPlace(ItemStack stack) { return stack.is(Items.AMETHYST_SHARD); }
        });
        addSlot(new Slot(inputs, SLOT_LAPIS, 74, 35) {
            @Override public boolean mayPlace(ItemStack stack) { return stack.is(Items.LAPIS_LAZULI); }
        });
        addSlot(new Slot(inputs, SLOT_REDSTONE, 96, 35) {
            @Override public boolean mayPlace(ItemStack stack) { return stack.is(Items.REDSTONE); }
        });
        addSlot(new ResultSlot(result, 0, 140, 35));

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(inv, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(inv, col, 8 + col * 18, 142));
        }
    }

    @Override
    public void slotsChanged(Container container) {
        super.slotsChanged(container);
        if (container == inputs) updateResult();
    }

    private void updateResult() {
        if (player.level().isClientSide) return; // o servidor calcula e sincroniza
        ItemStack in = inputs.getItem(SLOT_ITEM);
        ItemStack out = ItemStack.EMPTY;

        if (!in.isEmpty()
                && inputs.getItem(SLOT_AMETHYST).is(Items.AMETHYST_SHARD)
                && inputs.getItem(SLOT_LAPIS).is(Items.LAPIS_LAZULI)
                && inputs.getItem(SLOT_REDSTONE).is(Items.REDSTONE)
                && !inputs.getItem(SLOT_MATERIAL).isEmpty()
                && in.getItem().isValidRepairItem(in, inputs.getItem(SLOT_MATERIAL))) {
            TierLogic.ensureRolled(in, player.getRandom());
            out = in.copy();
            if (!TierLogic.upgrade(out)) out = ItemStack.EMPTY; // já é Ultimate (ou sem categoria)
        }
        result.setItem(0, out);
    }

    private class ResultSlot extends Slot {
        ResultSlot(Container container, int index, int x, int y) {
            super(container, index, x, y);
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return false;
        }

        @Override
        public void onTake(Player taker, ItemStack stack) {
            inputs.setItem(SLOT_ITEM, ItemStack.EMPTY);
            for (int i = SLOT_MATERIAL; i <= SLOT_REDSTONE; i++) {
                inputs.removeItem(i, 1);
            }
            access.execute((level, pos) ->
                    level.playSound(null, pos, SoundEvents.SMITHING_TABLE_USE, SoundSource.BLOCKS, 1.0F, 1.0F));
            super.onTake(taker, stack);
        }
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (slot == null || !slot.hasItem() || index == SLOT_RESULT) return ItemStack.EMPTY;

        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();

        if (index < SLOT_RESULT) {
            if (!moveItemStackTo(stack, INV_START, INV_END, true)) return ItemStack.EMPTY;
        } else {
            if (!moveItemStackTo(stack, SLOT_ITEM, SLOT_REDSTONE + 1, false)) return ItemStack.EMPTY;
        }

        if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
        else slot.setChanged();

        if (stack.getCount() == copy.getCount()) return ItemStack.EMPTY;
        slot.onTake(player, stack);
        return copy;
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(access, player, com.simpletiers.registry.ModBlocks.TIER_UPGRADE_TABLE.get());
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        access.execute((level, pos) -> clearContainer(player, inputs));
    }
}
