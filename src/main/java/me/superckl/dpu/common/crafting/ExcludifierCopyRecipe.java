package me.superckl.dpu.common.crafting;

import me.superckl.dpu.DPUConfig;
import me.superckl.dpu.DPURegistries;
import me.superckl.dpu.common.data.ExcludifierData;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

public class ExcludifierCopyRecipe extends CustomRecipe {

    public ExcludifierCopyRecipe(final CraftingBookCategory category) {
        super(category);
    }

    @Override
    public boolean matches(final CraftingInput input, final Level level) {
        if (!DPUConfig.allowNbtCopying())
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
        return excludifiers >= 2;
    }

    @Override
    public ItemStack assemble(final CraftingInput input, final HolderLookup.Provider registries) {
        ExcludifierData merged = null;
        for (int i = 0; i < input.size(); i++) {
            final ItemStack stack = input.getItem(i);
            if (!stack.is(DPURegistries.EXCLUDIFIER.get()))
                continue;
            final ExcludifierData data = ExcludifierData.get(stack);
            merged = merged == null ? data : merged.merge(data);
        }

        final ItemStack result = new ItemStack(DPURegistries.EXCLUDIFIER.get());
        if (merged != null)
            ExcludifierData.set(result, merged);
        return result;
    }

    @Override
    public boolean canCraftInDimensions(final int width, final int height) {
        return width * height >= 2;
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(final CraftingInput input) {
        final NonNullList<ItemStack> remaining = NonNullList.withSize(input.size(), ItemStack.EMPTY);
        boolean baseReturned = false;
        for (int i = 0; i < input.size(); i++) {
            final ItemStack stack = input.getItem(i);
            if (!stack.is(DPURegistries.EXCLUDIFIER.get()))
                continue;
            if (!baseReturned) {
                baseReturned = true;
                continue;
            }
            remaining.set(i, stack.copy());
        }
        return remaining;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return DPURegistries.EXCLUDIFIER_COPY_RECIPE.get();
    }
}
