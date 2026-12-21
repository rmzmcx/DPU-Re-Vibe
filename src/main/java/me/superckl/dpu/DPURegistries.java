package me.superckl.dpu;

import me.superckl.dpu.common.crafting.ClearExcludifierRecipe;
import me.superckl.dpu.common.crafting.ExcludifierCopyRecipe;
import me.superckl.dpu.common.crafting.ExcludifierRecipe;
import me.superckl.dpu.common.data.ExcludifierData;
import me.superckl.dpu.common.item.ExcludifierItem;
import me.superckl.dpu.common.menu.ExcludifierMenu;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class DPURegistries {

    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(DPUMod.MOD_ID);
    private static final DeferredRegister<CreativeModeTab> CREATIVE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB,
            DPUMod.MOD_ID);
    private static final DeferredRegister.DataComponents DATA_COMPONENTS = DeferredRegister
            .createDataComponents(Registries.DATA_COMPONENT_TYPE, DPUMod.MOD_ID);
    private static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, DPUMod.MOD_ID);
    private static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS = DeferredRegister
            .create(Registries.RECIPE_SERIALIZER, DPUMod.MOD_ID);

    public static final DeferredItem<ExcludifierItem> EXCLUDIFIER = ITEMS.registerItem("excludifier", ExcludifierItem::new,
            new Item.Properties().stacksTo(1));

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> CREATIVE_TAB = CREATIVE_TABS.register("dpu",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.dpu"))
                    .icon(() -> EXCLUDIFIER.get().getDefaultInstance())
                    .displayItems((parameters, output) -> output.accept(EXCLUDIFIER.get()))
                    .build());

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<ExcludifierData>> EXCLUDIFIER_DATA = DATA_COMPONENTS
            .registerComponentType("excludifier_data",
                    builder -> builder.persistent(ExcludifierData.CODEC).networkSynchronized(ExcludifierData.STREAM_CODEC));

    public static final DeferredHolder<MenuType<?>, MenuType<ExcludifierMenu>> EXCLUDIFIER_MENU = MENUS
            .register("excludifier", () -> new MenuType<>(ExcludifierMenu::new, FeatureFlags.DEFAULT_FLAGS));

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<ExcludifierRecipe>> EXCLUDIFIER_RECIPE = RECIPE_SERIALIZERS
            .register("crafting_excludifier", () -> new SimpleCraftingRecipeSerializer<>(ExcludifierRecipe::new));
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<ExcludifierCopyRecipe>> EXCLUDIFIER_COPY_RECIPE = RECIPE_SERIALIZERS
            .register("crafting_excludifier_copy", () -> new SimpleCraftingRecipeSerializer<>(ExcludifierCopyRecipe::new));
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<ClearExcludifierRecipe>> CLEAR_EXCLUDIFIER_RECIPE = RECIPE_SERIALIZERS
            .register("crafting_excludifier_clear", () -> new SimpleCraftingRecipeSerializer<>(ClearExcludifierRecipe::new));

    private DPURegistries() {}

    public static void register(final IEventBus modEventBus) {
        ITEMS.register(modEventBus);
        CREATIVE_TABS.register(modEventBus);
        DATA_COMPONENTS.register(modEventBus);
        MENUS.register(modEventBus);
        RECIPE_SERIALIZERS.register(modEventBus);
    }
}
