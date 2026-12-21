package me.superckl.dpu.common.crafting;

import me.superckl.dpu.DPUConfig;
import me.superckl.dpu.DPURegistries;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

public class ClearExcludifierRecipe extends CustomRecipe {

    public ClearExcludifierRecipe(final CraftingBookCategory category) {
        super(category);
    }

    @Override
    public boolean matches(final CraftingInput input, final Level level) {
        if (!DPUConfig.allowNbtClearing())
            return false;
        int excludifiers = 0;
        for (int i = 0; i < input.size(); i++) {
            final ItemStack stack = input.getItem(i);
            if (stack.isEmpty())
                continue;
            if (!stack.is(DPURegistries.EXCLUDIFIER.get()))
                return false;
            excludifiers++;
        }
        return excludifiers == 1;
    }

    @Override
    public ItemStack assemble(final CraftingInput input, final HolderLookup.Provider registries) {
        return new ItemStack(DPURegistries.EXCLUDIFIER.get());
    }

    @Override
    public boolean canCraftInDimensions(final int width, final int height) {
        return width >= 1 && height >= 1;
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(final CraftingInput input) {
        return NonNullList.withSize(input.size(), ItemStack.EMPTY);
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return DPURegistries.CLEAR_EXCLUDIFIER_RECIPE.get();
    }
}
