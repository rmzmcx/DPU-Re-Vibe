package me.superckl.dpu.common.crafting;

import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.common.Tags;

/**
 * Shared material definitions for the normal and easy Excludifier recipes.
 */
public final class ExcludifierRecipeMaterials {

    private static final Ingredient NORMAL_OUTER = Ingredient.of(Tags.Items.INGOTS_IRON);
    private static final Ingredient NORMAL_CENTER = Ingredient.of(Items.ENDER_PEARL);
    private static final Ingredient NORMAL_BOTTOM = Ingredient.of(Items.REDSTONE);
    private static final Ingredient EASY_OUTER = Ingredient.of(Tags.Items.STONES);
    private static final Ingredient EASY_CENTER = Ingredient.of(Blocks.STONE_BUTTON.asItem());
    private static final Ingredient EASY_BOTTOM = Ingredient.of(Blocks.STONE_SLAB.asItem());
    private static final Ingredient GLASS = Ingredient.of(Blocks.GLASS.asItem());

    private ExcludifierRecipeMaterials() {}

    /**
     * Returns the ingredient for one slot of the 3x3 Excludifier pattern.
     */
    public static Ingredient forSlot(final boolean easy, final int row, final int column) {
        if (column == 1) {
            if (row == 0)
                return GLASS;
            if (row == 1)
                return easy ? EASY_CENTER : NORMAL_CENTER;
            return easy ? EASY_BOTTOM : NORMAL_BOTTOM;
        }
        return easy ? EASY_OUTER : NORMAL_OUTER;
    }
}
