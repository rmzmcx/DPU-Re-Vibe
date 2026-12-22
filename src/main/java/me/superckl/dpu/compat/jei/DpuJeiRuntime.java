package me.superckl.dpu.compat.jei;

import java.util.ArrayList;
import java.util.List;

import me.superckl.dpu.DPUMod;
import me.superckl.dpu.client.DPUClientState;
import me.superckl.dpu.common.crafting.ClearExcludifierRecipe;
import me.superckl.dpu.common.crafting.ExcludifierCopyRecipe;
import me.superckl.dpu.common.crafting.ExcludifierRecipe;
import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.recipe.IFocus;
import mezz.jei.api.recipe.IRecipeManager;
import mezz.jei.api.runtime.IJeiRuntime;
import mezz.jei.api.runtime.IRecipesGui;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;

final class DpuJeiRuntime {

    private static IRecipeManager recipeManager;
    private static IRecipesGui recipesGui;

    private DpuJeiRuntime() {}

    static void attach(final IJeiRuntime runtime) {
        recipeManager = runtime.getRecipeManager();
        recipesGui = runtime.getGuiRuntime().getRecipesGui();
        refresh();
    }

    static void detach() {
        recipeManager = null;
        recipesGui = null;
    }

    static void refresh() {
        final IRecipeManager manager = recipeManager;
        if (manager == null)
            return;

        final List<RecipeHolder<CraftingRecipe>> visible = new ArrayList<>(3);
        final Minecraft minecraft = Minecraft.getInstance();
        if (DPUClientState.synced() && minecraft.level != null) {
            final List<RecipeHolder<CraftingRecipe>> actual = minecraft.level.getRecipeManager()
                    .getAllRecipesFor(RecipeType.CRAFTING);
            final boolean hasBase = actual.stream().anyMatch(holder -> holder.value() instanceof ExcludifierRecipe);
            final boolean hasCopy = actual.stream().anyMatch(holder -> holder.value() instanceof ExcludifierCopyRecipe);
            final boolean hasClear = actual.stream().anyMatch(holder -> holder.value() instanceof ClearExcludifierRecipe);

            if (hasBase)
                visible.add(DpuJeiRecipes.get(DPUClientState.easyRecipe()
                        ? DpuJeiRecipeKind.EXCLUDIFIER_EASY
                        : DpuJeiRecipeKind.EXCLUDIFIER_NORMAL));
            if (hasCopy && DPUClientState.allowNbtCopying())
                visible.add(DpuJeiRecipes.get(DpuJeiRecipeKind.EXCLUDIFIER_COPY));
            if (hasClear && DPUClientState.allowNbtClearing())
                visible.add(DpuJeiRecipes.get(DpuJeiRecipeKind.EXCLUDIFIER_CLEAR));
        }

        manager.hideRecipes(RecipeTypes.CRAFTING, DpuJeiRecipes.all());
        manager.unhideRecipes(RecipeTypes.CRAFTING, visible);

        if (recipesGui != null && recipesGui.isOpen()) {
            final List<IFocus<?>> focuses = recipesGui.getFocuses();
            if (!focuses.isEmpty()) {
                try {
                    recipesGui.show(focuses);
                } catch (final RuntimeException exception) {
                    DPUMod.LOGGER.warn("Failed to refresh JEI recipe view after a DPU recipe change", exception);
                }
            }
        }
    }
}
