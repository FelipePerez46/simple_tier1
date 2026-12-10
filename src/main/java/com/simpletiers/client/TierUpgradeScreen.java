package com.simpletiers.client;

import com.simpletiers.menu.TierUpgradeMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Tela desenhada por código (sem textura PNG): painel cinza, slots e ícones fantasmas dos catalisadores. */
public class TierUpgradeScreen extends AbstractContainerScreen<TierUpgradeMenu> {
    private static final ItemStack[] GHOSTS = {
            new ItemStack(Items.AMETHYST_SHARD),
            new ItemStack(Items.LAPIS_LAZULI),
            new ItemStack(Items.REDSTONE)
    };

    public TierUpgradeScreen(TierUpgradeMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = 176;
        this.imageHeight = 166;
        this.inventoryLabelY = 72;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        renderTooltip(g, mouseX, mouseY);
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        int x = leftPos, y = topPos;

        g.fill(x, y, x + imageWidth, y + imageHeight, 0xFF2B2B2B);
        g.fill(x + 1, y + 1, x + imageWidth - 1, y + imageHeight - 1, 0xFFC6C6C6);

        for (Slot s : menu.slots) {
            g.fill(x + s.x - 1, y + s.y - 1, x + s.x + 17, y + s.y + 17, 0xFF373737);
            g.fill(x + s.x, y + s.y, x + s.x + 16, y + s.y + 16, 0xFF8B8B8B);
        }

        // ícone fantasma nos slots vazios de ametista, lápis e redstone
        for (int i = 0; i < GHOSTS.length; i++) {
            Slot s = menu.slots.get(TierUpgradeMenu.SLOT_AMETHYST + i);
            if (!s.hasItem()) {
                g.renderFakeItem(GHOSTS[i], x + s.x, y + s.y);
                g.pose().pushPose();
                g.pose().translate(0, 0, 200);
                g.fill(x + s.x, y + s.y, x + s.x + 16, y + s.y + 16, 0xB08B8B8B);
                g.pose().popPose();
            }
        }

        g.drawString(this.font, ">>", x + 118, y + 39, 0xFF404040, false);
    }
}
