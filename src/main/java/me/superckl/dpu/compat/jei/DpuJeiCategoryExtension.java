package me.superckl.dpu.compat.jei;

import java.util.ArrayList;
import java.util.List;

import com.mojang.datafixers.util.Pair;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.ITooltipBuilder;
import mezz.jei.api.gui.ingredient.ICraftingGridHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.category.extensions.vanilla.crafting.ICraftingCategoryExtension;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;

final class DpuJeiCategoryExtension implements ICraftingCategoryExtension<DpuJeiRecipe> {

    @Override
    public boolean isHandled(final RecipeHolder<DpuJeiRecipe> recipeHolder) {
        return true;
    }

    @Override
    public int getWidth(final RecipeHolder<DpuJeiRecipe> recipeHolder) {
        return recipeHolder.value().kind().isBase() ? 3 : 0;
    }

    @Override
    public int getHeight(final RecipeHolder<DpuJeiRecipe> recipeHolder) {
        return recipeHolder.value().kind().isBase() ? 3 : 0;
    }

    @Override
    public void setRecipe(final RecipeHolder<DpuJeiRecipe> recipeHolder, final IRecipeLayoutBuilder builder,
            final ICraftingGridHelper craftingGridHelper, final IFocusGroup focuses) {
        final DpuJeiRecipe recipe = recipeHolder.value();
        final DpuJeiRecipeKind kind = recipe.kind();
        craftingGridHelper.createAndSetOutputs(builder, List.of(recipe.resultStack()));

        if (kind.isBase()) {
            craftingGridHelper.createAndSetIngredients(builder, recipe.getIngredients(), 3, 3);
        } else {
            final List<Ingredient> ingredients = recipe.getIngredients();
            final List<Pair<String, Ingredient>> namedIngredients = new ArrayList<>(ingredients.size());
            for (int i = 0; i < ingredients.size(); i++)
                namedIngredients.add(Pair.of("dpu:jei_filter_" + i, ingredients.get(i)));
            craftingGridHelper.createAndSetNamedIngredients(builder, namedIngredients, 0, 0);
        }
    }

    @Override
    public void getTooltip(final ITooltipBuilder tooltip, final RecipeHolder<DpuJeiRecipe> recipeHolder,
            final double mouseX, final double mouseY) {
        final DpuJeiRecipeKind kind = recipeHolder.value().kind();
        if (!kind.isBase())
            tooltip.add(Component.translatable(kind.translationKey("name")).withStyle(ChatFormatting.GOLD));
    }
}
