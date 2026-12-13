package com.moreshulker.client;

import com.moreshulker.MoreShulker;
import com.moreshulker.ShulkerMenu;
import com.moreshulker.Tier;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class ShulkerScreen extends AbstractContainerScreen<ShulkerMenu> {
    public ShulkerScreen(ShulkerMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
        imageHeight = menu.tier.height;
        inventoryLabelY = imageHeight - 93;
    }

    @Override public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        renderBackground(g);
        super.render(g, mouseX, mouseY, partial);
        renderTooltip(g, mouseX, mouseY);
    }

    @Override protected void renderBg(GuiGraphics g, float partial, int mouseX, int mouseY) {
        g.blit(MoreShulker.rl("textures/gui/" + menu.tier.id() + ".png"), leftPos, topPos, 0, 0, imageWidth, imageHeight);
    }

    @Override protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        int color = menu.tier == Tier.NETHERITE ? 0xEBE6E6 : 0x303030;
        g.drawString(font, title, titleLabelX, titleLabelY, color, false);
        g.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, color, false);
    }
}
