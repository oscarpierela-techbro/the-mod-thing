package com.moreshulker;

import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

public class ShulkerItem extends BlockItem {
    public ShulkerItem(Block block, Properties props) { super(block, props); }

    /** No shulkers inside shulkers (or bundles). */
    @Override public boolean canFitInsideContainerItems() { return false; }

    @Override public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> lines, TooltipFlag flag) {
        CompoundTag tag = BlockItem.getBlockEntityData(stack);
        if (tag == null) return;
        NonNullList<ItemStack> items = NonNullList.withSize(63, ItemStack.EMPTY);
        ContainerHelper.loadAllItems(tag, items);
        List<ItemStack> filled = items.stream().filter(s -> !s.isEmpty()).toList();
        filled.stream().limit(4).forEach(s -> lines.add(
                s.getHoverName().copy().append(" x" + s.getCount()).withStyle(ChatFormatting.GRAY)));
        if (filled.size() > 4) lines.add(Component.literal("and " + (filled.size() - 4) + " more...")
                .withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
    }
}
