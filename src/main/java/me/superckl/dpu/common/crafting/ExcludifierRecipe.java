package me.superckl.dpu.common.crafting;

import me.superckl.dpu.DPUConfig;
import me.superckl.dpu.DPURegistries;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

public class ExcludifierRecipe extends CustomRecipe {

    public ExcludifierRecipe(final CraftingBookCategory category) {
        super(category);
    }

    @Override
    public boolean matches(final CraftingInput input, final Level level) {
        if (input.width() != 3 || input.height() != 3)
            return false;

        final boolean easy = DPUConfig.easyRecipe();
        for (int row = 0; row < 3; row++)
            for (int column = 0; column < 3; column++) {
                if (!ExcludifierRecipeMaterials.forSlot(easy, row, column).test(input.getItem(column + row * 3)))
                    return false;
            }
        return true;
    }

    @Override
    public ItemStack assemble(final CraftingInput input, final HolderLookup.Provider registries) {
        return new ItemStack(DPURegistries.EXCLUDIFIER.get());
    }

    @Override
    public boolean canCraftInDimensions(final int width, final int height) {
        return width >= 3 && height >= 3;
    }

    @Override
    public ItemStack getResultItem(final HolderLookup.Provider registries) {
        return new ItemStack(DPURegistries.EXCLUDIFIER.get());
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return DPURegistries.EXCLUDIFIER_RECIPE.get();
    }
}
