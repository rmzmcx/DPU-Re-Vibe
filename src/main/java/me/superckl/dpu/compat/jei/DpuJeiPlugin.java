package me.superckl.dpu.compat.jei;

import me.superckl.dpu.DPUMod;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.registration.IRecipeTransferRegistration;
import mezz.jei.api.registration.IVanillaCategoryExtensionRegistration;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.resources.ResourceLocation;

@JeiPlugin
public final class DpuJeiPlugin implements IModPlugin {

    private static final ResourceLocation UID = ResourceLocation.fromNamespaceAndPath(DPUMod.MOD_ID, "jei");

    @Override
    public ResourceLocation getPluginUid() {
        return UID;
    }

    @Override
    public void registerVanillaCategoryExtensions(final IVanillaCategoryExtensionRegistration registration) {
        registration.getCraftingCategory().addExtension(DpuJeiRecipe.class, new DpuJeiCategoryExtension());
    }

    @Override
    public void registerRecipes(final IRecipeRegistration registration) {
        registration.addRecipes(RecipeTypes.CRAFTING, DpuJeiRecipes.all());
    }

    @Override
    public void registerRecipeTransferHandlers(final IRecipeTransferRegistration registration) {
        DpuJeiTransferHandlers.register(registration);
    }

    @Override
    public void onRuntimeAvailable(final IJeiRuntime jeiRuntime) {
        DpuJeiRuntime.attach(jeiRuntime);
    }

    @Override
    public void onRuntimeUnavailable() {
        DpuJeiRuntime.detach();
    }
}
