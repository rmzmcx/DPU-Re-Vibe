package me.superckl.dpu.compat.jei;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import me.superckl.dpu.DPUMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;

final class DpuJeiRecipes {

    private static final Map<DpuJeiRecipeKind, RecipeHolder<CraftingRecipe>> BY_KIND;
    private static final List<RecipeHolder<CraftingRecipe>> ALL;

    static {
        final Map<DpuJeiRecipeKind, RecipeHolder<CraftingRecipe>> byKind = new EnumMap<>(DpuJeiRecipeKind.class);
        for (final DpuJeiRecipeKind kind : DpuJeiRecipeKind.values()) {
            final ResourceLocation id = ResourceLocation.fromNamespaceAndPath(DPUMod.MOD_ID, "jei/" + kind.id());
            byKind.put(kind, new RecipeHolder<>(id, new DpuJeiRecipe(kind)));
        }
        BY_KIND = Collections.unmodifiableMap(byKind);
        ALL = Collections.unmodifiableList(new ArrayList<>(byKind.values()));
    }

    private DpuJeiRecipes() {}

    static RecipeHolder<CraftingRecipe> get(final DpuJeiRecipeKind kind) {
        return BY_KIND.get(kind);
    }

    static List<RecipeHolder<CraftingRecipe>> all() {
        return ALL;
    }
}
