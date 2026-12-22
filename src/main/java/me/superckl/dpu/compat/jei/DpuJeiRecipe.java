package me.superckl.dpu.compat.jei;

import me.superckl.dpu.DPURegistries;
import me.superckl.dpu.common.crafting.ExcludifierRecipeMaterials;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

/**
 * A JEI-only recipe description. It is never registered in Minecraft's recipe manager.
 */
final class DpuJeiRecipe extends CustomRecipe {

    private static final Ingredient ANY_EXCLUDIFIER = Ingredient.of(DPURegistries.EXCLUDIFIER.get());

    private final DpuJeiRecipeKind kind;
    private final NonNullList<Ingredient> ingredients;

    DpuJeiRecipe(final DpuJeiRecipeKind kind) {
        super(CraftingBookCategory.MISC);
        this.kind = kind;
        this.ingredients = this.createIngredients();
    }

    private NonNullList<Ingredient> createIngredients() {
        if (this.kind.isBase()) {
            final NonNullList<Ingredient> result = NonNullList.withSize(9, Ingredient.EMPTY);
            for (int row = 0; row < 3; row++)
                for (int column = 0; column < 3; column++)
                    result.set(column + row * 3, ExcludifierRecipeMaterials.forSlot(this.kind.isEasy(), row, column));
            return result;
        }
        final int count = this.kind == DpuJeiRecipeKind.EXCLUDIFIER_COPY ? 2 : 1;
        final NonNullList<Ingredient> result = NonNullList.withSize(count, ANY_EXCLUDIFIER);
        result.set(0, ANY_EXCLUDIFIER);
        return result;
    }

    DpuJeiRecipeKind kind() {
        return this.kind;
    }

    ItemStack resultStack() {
        return new ItemStack(DPURegistries.EXCLUDIFIER.get());
    }

    @Override
    public boolean matches(final CraftingInput input, final Level level) {
        return false;
    }

    @Override
    public ItemStack assemble(final CraftingInput input, final HolderLookup.Provider registries) {
        return this.resultStack();
    }

    @Override
    public boolean canCraftInDimensions(final int width, final int height) {
        if (this.kind.isBase())
            return width >= 3 && height >= 3;
        return width * height >= this.ingredients.size();
    }

    @Override
    public ItemStack getResultItem(final HolderLookup.Provider registries) {
        return this.resultStack();
    }

    @Override
    public NonNullList<Ingredient> getIngredients() {
        return this.ingredients;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        throw new UnsupportedOperationException("JEI display-only recipe");
    }
}
