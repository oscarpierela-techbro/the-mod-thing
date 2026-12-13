package com.moreshulker;

import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class ShulkerMenu extends AbstractContainerMenu {
    public final Container container;
    public final Tier tier;

    public ShulkerMenu(int id, Inventory inv, Container container, Tier tier) {
        super(MoreShulker.MENU.get(), id);
        this.container = container;
        this.tier = tier;
        container.startOpen(inv.player);
        int cols = tier.columns();
        for (int i = 0; i < tier.slots; i++) {
            addSlot(new Slot(container, i, tier.gridX + 1 + i % cols * 18, tier.gridY + 1 + i / cols * 18) {
                @Override public boolean mayPlace(ItemStack stack) { return stack.getItem().canFitInsideContainerItems(); }
            });
        }
        for (int row = 0; row < 3; row++)
            for (int col = 0; col < 9; col++)
                addSlot(new Slot(inv, 9 + row * 9 + col, 8 + col * 18, tier.height - 82 + row * 18));
        for (int col = 0; col < 9; col++) addSlot(new Slot(inv, col, 8 + col * 18, tier.height - 24));
    }

    @Override public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();
        boolean moved = index < tier.slots
                ? moveItemStackTo(stack, tier.slots, slots.size(), true)
                : moveItemStackTo(stack, 0, tier.slots, false);
        if (!moved) return ItemStack.EMPTY;
        if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY); else slot.setChanged();
        return copy;
    }

    @Override public boolean stillValid(Player player) { return container.stillValid(player); }

    @Override public void removed(Player player) {
        super.removed(player);
        container.stopOpen(player);
    }
}
