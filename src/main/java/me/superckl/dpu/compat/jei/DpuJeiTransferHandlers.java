package me.superckl.dpu.compat.jei;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.gui.ingredient.IRecipeSlotView;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.transfer.IRecipeTransferContext;
import mezz.jei.api.recipe.transfer.IRecipeTransferError;
import mezz.jei.api.recipe.transfer.IRecipeTransferHandler;
import mezz.jei.api.recipe.transfer.IRecipeTransferHandlerHelper;
import mezz.jei.api.recipe.transfer.IRecipeTransferInfo;
import mezz.jei.api.registration.IRecipeTransferRegistration;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.CrafterMenu;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import org.jetbrains.annotations.Nullable;

/**
 * Keeps JEI's normal one-click filling for base recipes and vanilla recipes, but disables it for
 * filter-list operations that could move items the player does not intend to lose.
 */
final class DpuJeiTransferHandlers {

    private static final int[] PLAYER_GRID_INDEXES = {0, 1, 3, 4};

    private DpuJeiTransferHandlers() {}

    static void register(final IRecipeTransferRegistration registration) {
        final IRecipeTransferHandlerHelper helper = registration.getTransferHelper();
        registerStandard(registration, helper, CraftingMenu.class, MenuType.CRAFTING, 1, 9, 10, 36);
        registerStandard(registration, helper, CrafterMenu.class, MenuType.CRAFTER_3x3, 0, 9, 9, 36);
        registration.addRecipeTransferHandler(new PlayerInventoryTransferHandler(helper), RecipeTypes.CRAFTING);
    }

    private static <C extends AbstractContainerMenu> void registerStandard(
            final IRecipeTransferRegistration registration, final IRecipeTransferHandlerHelper helper,
            final Class<C> containerClass, final MenuType<C> menuType, final int recipeSlotStart,
            final int recipeSlotCount, final int inventorySlotStart, final int inventorySlotCount) {
        final IRecipeTransferInfo<C, RecipeHolder<CraftingRecipe>> info = helper.createBasicRecipeTransferInfo(
                containerClass, menuType, RecipeTypes.CRAFTING, recipeSlotStart, recipeSlotCount, inventorySlotStart,
                inventorySlotCount);
        final IRecipeTransferHandler<C, RecipeHolder<CraftingRecipe>> fallback = helper
                .createUnregisteredRecipeTransferHandler(info);
        registration.addRecipeTransferHandler(new StandardCraftingHandler<>(helper, fallback), RecipeTypes.CRAFTING);
    }

    private static boolean isManualOnly(final RecipeHolder<CraftingRecipe> recipeHolder) {
        return recipeHolder.value() instanceof DpuJeiRecipe recipe && recipe.kind().isManualTransferOnly();
    }

    private static IRecipeTransferError manualOnlyError(final IRecipeTransferHandlerHelper helper) {
        return helper.createUserErrorWithTooltip(Component.translatable("dpu.jei.transfer.manual_only"));
    }

    private static final class StandardCraftingHandler<C extends AbstractContainerMenu>
            implements IRecipeTransferHandler<C, RecipeHolder<CraftingRecipe>> {

        private final IRecipeTransferHandlerHelper helper;
        private final IRecipeTransferHandler<C, RecipeHolder<CraftingRecipe>> fallback;

        private StandardCraftingHandler(final IRecipeTransferHandlerHelper helper,
                final IRecipeTransferHandler<C, RecipeHolder<CraftingRecipe>> fallback) {
            this.helper = helper;
            this.fallback = fallback;
        }

        @Override
        public Class<? extends C> getContainerClass() {
            return this.fallback.getContainerClass();
        }

        @Override
        public Optional<MenuType<C>> getMenuType() {
            return this.fallback.getMenuType();
        }

        @Override
        public RecipeType<RecipeHolder<CraftingRecipe>> getRecipeType() {
            return RecipeTypes.CRAFTING;
        }

        @Override
        @SuppressWarnings({"deprecation", "removal"})
        public @Nullable IRecipeTransferError transferRecipe(final C container,
                final RecipeHolder<CraftingRecipe> recipe, final IRecipeSlotsView recipeSlots, final Player player,
                final boolean maxTransfer, final boolean doTransfer) {
            if (isManualOnly(recipe))
                return manualOnlyError(this.helper);
            return this.fallback.transferRecipe(container, recipe, recipeSlots, player, maxTransfer, doTransfer);
        }

        @Override
        public @Nullable IRecipeTransferError transferRecipe(
                final IRecipeTransferContext<RecipeHolder<CraftingRecipe>, C> context, final boolean doTransfer) {
            if (isManualOnly(context.getRecipe()))
                return manualOnlyError(this.helper);
            return this.fallback.transferRecipe(context, doTransfer);
        }
    }

    private static final class PlayerInventoryTransferHandler
            implements IRecipeTransferHandler<InventoryMenu, RecipeHolder<CraftingRecipe>> {

        private final IRecipeTransferHandlerHelper helper;
        private final IRecipeTransferHandler<InventoryMenu, RecipeHolder<CraftingRecipe>> fallback;

        private PlayerInventoryTransferHandler(final IRecipeTransferHandlerHelper helper) {
            this.helper = helper;
            final IRecipeTransferInfo<InventoryMenu, RecipeHolder<CraftingRecipe>> info = helper
                    .createBasicRecipeTransferInfo(InventoryMenu.class, null, RecipeTypes.CRAFTING, 1, 4, 9, 36);
            this.fallback = helper.createUnregisteredRecipeTransferHandler(info);
        }

        @Override
        public Class<? extends InventoryMenu> getContainerClass() {
            return InventoryMenu.class;
        }

        @Override
        public Optional<MenuType<InventoryMenu>> getMenuType() {
            return this.fallback.getMenuType();
        }

        @Override
        public RecipeType<RecipeHolder<CraftingRecipe>> getRecipeType() {
            return RecipeTypes.CRAFTING;
        }

        @Override
        @SuppressWarnings({"deprecation", "removal"})
        public @Nullable IRecipeTransferError transferRecipe(final InventoryMenu container,
                final RecipeHolder<CraftingRecipe> recipe, final IRecipeSlotsView recipeSlots, final Player player,
                final boolean maxTransfer, final boolean doTransfer) {
            if (isManualOnly(recipe))
                return manualOnlyError(this.helper);

            final List<IRecipeSlotView> slots = recipeSlots.getSlotViews(RecipeIngredientRole.INPUT);
            if (!fitsPlayerInventoryGrid(slots)) {
                return this.helper.createUserErrorWithTooltip(
                        Component.translatable("jei.tooltip.error.recipe.transfer.too.large.player.inventory"));
            }
            final List<IRecipeSlotView> filtered = new ArrayList<>(PLAYER_GRID_INDEXES.length);
            for (final int index : PLAYER_GRID_INDEXES)
                filtered.add(slots.get(index));
            return this.fallback.transferRecipe(container, recipe, this.helper.createRecipeSlotsView(filtered),
                    player, maxTransfer, doTransfer);
        }

        private static boolean fitsPlayerInventoryGrid(final List<IRecipeSlotView> slots) {
            if (slots.size() < 5)
                return false;
            for (int i = 0; i < slots.size(); i++) {
                if (!isPlayerGridIndex(i) && !slots.get(i).isEmpty())
                    return false;
            }
            return true;
        }

        private static boolean isPlayerGridIndex(final int index) {
            for (final int allowed : PLAYER_GRID_INDEXES)
                if (index == allowed)
                    return true;
            return false;
        }
    }
}
