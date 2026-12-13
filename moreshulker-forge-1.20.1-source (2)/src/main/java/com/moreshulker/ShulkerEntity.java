package com.moreshulker;

import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.entity.ContainerOpenersCounter;
import net.minecraft.world.level.block.state.BlockState;

public class ShulkerEntity extends BaseContainerBlockEntity {
    private static final int ANIM_TICKS = 7;
    private final Tier tier;
    private NonNullList<ItemStack> items;
    private int closeDelay;
    private boolean lidOpening;
    private float progress, previous;

    private final ContainerOpenersCounter openers = new ContainerOpenersCounter() {
        @Override protected void onOpen(Level level, BlockPos pos, BlockState state) {
            level.setBlock(pos, state.setValue(TieredShulkerBlock.OPEN, true), 3);
            sound(SoundEvents.SHULKER_BOX_OPEN);
        }
        @Override protected void onClose(Level level, BlockPos pos, BlockState state) {
            closeDelay = ANIM_TICKS;
            sound(SoundEvents.SHULKER_BOX_CLOSE);
        }
        @Override protected void openerCountChanged(Level level, BlockPos pos, BlockState state, int before, int now) {
            level.blockEvent(pos, state.getBlock(), 1, now);
        }
        @Override protected boolean isOwnContainer(Player player) {
            return player.containerMenu instanceof ShulkerMenu menu && menu.container == ShulkerEntity.this;
        }
    };

    public ShulkerEntity(BlockPos pos, BlockState state) {
        super(MoreShulker.BLOCK_ENTITY.get(), pos, state);
        tier = ((TieredShulkerBlock) state.getBlock()).tier;
        items = NonNullList.withSize(tier.slots, ItemStack.EMPTY);
    }

    private void sound(SoundEvent event) {
        level.playSound(null, worldPosition, event, SoundSource.BLOCKS, 0.6F, 1.0F);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, ShulkerEntity be) {
        if (level.isClientSide) {
            be.previous = be.progress;
            be.progress = Math.max(0, Math.min(1, be.progress + (be.lidOpening ? 1F : -1F) / ANIM_TICKS));
            return;
        }
        if (be.closeDelay > 0) be.closeDelay--;
        // Also resets a box saved mid-open (server stopped while someone was using it).
        if (be.closeDelay == 0 && state.getValue(TieredShulkerBlock.OPEN) && be.openers.getOpenerCount() == 0) {
            level.setBlock(pos, state.setValue(TieredShulkerBlock.OPEN, false), 3);
        }
    }

    public float progress(float partial) { return previous + (progress - previous) * partial; }

    @Override public boolean triggerEvent(int id, int value) {
        if (id != 1) return super.triggerEvent(id, value);
        lidOpening = value > 0;
        return true;
    }

    @Override public void startOpen(Player player) {
        if (!remove && !player.isSpectator()) openers.incrementOpeners(player, level, worldPosition, getBlockState());
    }
    @Override public void stopOpen(Player player) {
        if (!remove && !player.isSpectator()) openers.decrementOpeners(player, level, worldPosition, getBlockState());
    }
    public void recheckOpen() {
        if (!remove) openers.recheckOpeners(level, worldPosition, getBlockState());
    }

    @Override protected Component getDefaultName() { return getBlockState().getBlock().getName(); }
    @Override protected AbstractContainerMenu createMenu(int id, Inventory inv) { return new ShulkerMenu(id, inv, this, tier); }

    @Override public void load(CompoundTag tag) {
        super.load(tag);
        items = NonNullList.withSize(tier.slots, ItemStack.EMPTY);
        ContainerHelper.loadAllItems(tag, items);
    }
    @Override protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        ContainerHelper.saveAllItems(tag, items);
    }

    @Override public int getContainerSize() { return tier.slots; }
    @Override public boolean isEmpty() { return items.stream().allMatch(ItemStack::isEmpty); }
    @Override public ItemStack getItem(int slot) { return items.get(slot); }
    @Override public ItemStack removeItem(int slot, int amount) {
        ItemStack out = ContainerHelper.removeItem(items, slot, amount);
        if (!out.isEmpty()) setChanged();
        return out;
    }
    @Override public ItemStack removeItemNoUpdate(int slot) { return ContainerHelper.takeItem(items, slot); }
    @Override public void setItem(int slot, ItemStack stack) {
        items.set(slot, stack);
        if (stack.getCount() > getMaxStackSize()) stack.setCount(getMaxStackSize());
        setChanged();
    }
    @Override public boolean canPlaceItem(int slot, ItemStack stack) { return stack.getItem().canFitInsideContainerItems(); }
    @Override public boolean stillValid(Player player) { return Container.stillValidBlockEntity(this, player); }
    @Override public void clearContent() { items.clear(); }
}
