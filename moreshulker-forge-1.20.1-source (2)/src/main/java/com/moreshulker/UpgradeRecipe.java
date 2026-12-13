package com.moreshulker;

import com.google.gson.JsonObject;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;

/** A shaped recipe that carries the old box's contents and name into the new tier. */
public class UpgradeRecipe extends ShapedRecipe {
    private UpgradeRecipe(ShapedRecipe r) {
        super(r.getId(), r.getGroup(), r.category(), r.getWidth(), r.getHeight(), r.getIngredients(),
                r.getResultItem(RegistryAccess.EMPTY));
    }

    @Override public ItemStack assemble(CraftingContainer grid, RegistryAccess access) {
        ItemStack result = super.assemble(grid, access);
        for (int i = 0; i < grid.getContainerSize(); i++) {
            ItemStack in = grid.getItem(i);
            if (in.getItem() instanceof ShulkerItem && in.hasTag()) result.setTag(in.getTag().copy());
        }
        return result;
    }

    @Override public RecipeSerializer<?> getSerializer() { return MoreShulker.UPGRADE.get(); }

    public static class Serializer implements RecipeSerializer<UpgradeRecipe> {
        @Override public UpgradeRecipe fromJson(ResourceLocation id, JsonObject json) {
            return new UpgradeRecipe(RecipeSerializer.SHAPED_RECIPE.fromJson(id, json));
        }
        @Override public UpgradeRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buf) {
            return new UpgradeRecipe(RecipeSerializer.SHAPED_RECIPE.fromNetwork(id, buf));
        }
        @Override public void toNetwork(FriendlyByteBuf buf, UpgradeRecipe recipe) {
            RecipeSerializer.SHAPED_RECIPE.toNetwork(buf, recipe);
        }
    }
}
