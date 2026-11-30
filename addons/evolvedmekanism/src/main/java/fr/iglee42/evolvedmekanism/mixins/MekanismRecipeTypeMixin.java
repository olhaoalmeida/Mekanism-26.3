package fr.iglee42.evolvedmekanism.mixins;

import fr.iglee42.evolvedmekanism.interfaces.EMInputRecipeCache;
import fr.iglee42.evolvedmekanism.recipes.AlloyerRecipe;
import fr.iglee42.evolvedmekanism.recipes.ChemixerRecipe;
import fr.iglee42.evolvedmekanism.recipes.FluidAlloyingRecipe;
import fr.iglee42.evolvedmekanism.recipes.FluidCombiningRecipe;
import fr.iglee42.evolvedmekanism.recipes.MeltingRecipe;
import fr.iglee42.evolvedmekanism.recipes.SolidificationRecipe;
import fr.iglee42.evolvedmekanism.registries.EMRecipeType;
import mekanism.api.recipes.ItemStackChemicalToItemStackRecipe;
import mekanism.api.recipes.book.MekanismBookCategory;
import mekanism.api.recipes.MekanismRecipe;
import mekanism.common.Mekanism;
import mekanism.common.recipe.MekanismRecipeType;
import mekanism.common.recipe.lookup.cache.IInputRecipeCache;
import mekanism.common.recipe.lookup.cache.InputRecipeCache;
import mekanism.common.registration.impl.RecipeBookCategoryDeferredRegister.MekanismRecipeBookTypes;
import mekanism.common.registration.impl.RecipeTypeRegistryObject;
import mekanism.common.registries.MekanismRecipeBookCategories;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.crafting.RecipeInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.Function;

@Mixin(value = MekanismRecipeType.class, remap = false)
public abstract class MekanismRecipeTypeMixin {


    @Shadow
    private static <VANILLA_INPUT extends RecipeInput, BOOK_CATEGORY extends MekanismBookCategory, BOOK_INFO extends Recipe.BookInfo<BOOK_CATEGORY>,
          RECIPE extends MekanismRecipe<VANILLA_INPUT, BOOK_CATEGORY, BOOK_INFO>, INPUT_CACHE extends IInputRecipeCache>
    RecipeTypeRegistryObject<VANILLA_INPUT, BOOK_CATEGORY, BOOK_INFO, RECIPE, INPUT_CACHE> register(Identifier name, MekanismRecipeBookTypes recipeBookTypes,
          Function<MekanismRecipeType<VANILLA_INPUT, BOOK_CATEGORY, BOOK_INFO, RECIPE, INPUT_CACHE>, INPUT_CACHE> inputCacheCreator) {
        return null;
    }

    /// NeoForge requires enum extension names to start with the mod id, so our book types are EVOLVEDMEKANISM_* (see enumextensions.json)
    /// while the recipe types are registered in the mekanism namespace (and Mekanism looks the book type up as MEKANISM_*).
    @ModifyArg(method = "<init>", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/inventory/RecipeBookType;valueOf(Ljava/lang/String;)Lnet/minecraft/world/inventory/RecipeBookType;"), index = 0)
    private String evolvedmekanism$bookTypeName(String name) {
        //Note: no static state here, this is called while the target is still in its <clinit>
        return switch (name) {
            case "MEKANISM_ALLOYING", "MEKANISM_CHEMIXING", "MEKANISM_APT", "MEKANISM_MELTING", "MEKANISM_SOLIDIFICATION", "MEKANISM_FLUID_COMBINING", "MEKANISM_FLUID_ALLOYING" ->
                  "EVOLVEDMEKANISM_" + name.substring("MEKANISM_".length());
            default -> name;
        };
    }

    @Inject(method = "<clinit>", at= @At("TAIL"))
    private static void evolvedmekanism$initEmRecipe(CallbackInfo ci){
        EMRecipeType.ALLOYING = register(Mekanism.rl("alloying"), MekanismRecipeBookCategories.COMBINING, recipeType -> new EMInputRecipeCache.TripleItem<>(recipeType, AlloyerRecipe::getMainInput, AlloyerRecipe::getExtraInput, AlloyerRecipe::getTertiaryExtraInput));
        EMRecipeType.CHEMIXING = register(Mekanism.rl("chemixing"), MekanismRecipeBookCategories.INJECTING, recipeType -> new EMInputRecipeCache.ItemItemChemical<>(recipeType, ChemixerRecipe::getInputMain, ChemixerRecipe::getInputExtra, ChemixerRecipe::getInputGas));
        EMRecipeType.APT = register(Mekanism.rl("apt"), MekanismRecipeBookCategories.COMPRESSING, recipeType -> new InputRecipeCache.ItemChemical<>(recipeType, ItemStackChemicalToItemStackRecipe::getItemInput,
                ItemStackChemicalToItemStackRecipe::getChemicalInput));
        EMRecipeType.MELTING = register(Mekanism.rl("melting"), MekanismRecipeBookCategories.LIQUIFICATION, recipeType -> new InputRecipeCache.SingleItem<>(recipeType, MeltingRecipe::getInput));
        EMRecipeType.SOLIDIFICATION =register(Mekanism.rl("solidification"), MekanismRecipeBookCategories.COMBINING, recipeType -> new EMInputRecipeCache.ItemFluidFluid<>(recipeType, SolidificationRecipe::getInputSolid,
                SolidificationRecipe::getInputFluid, SolidificationRecipe::getFluidInputExtra));
        EMRecipeType.FLUID_COMBINING = register(Mekanism.rl("fluid_combining"), MekanismRecipeBookCategories.COMBINING, recipeType -> new EMInputRecipeCache.DoubleFluid<>(recipeType, FluidCombiningRecipe::getMainInput, FluidCombiningRecipe::getExtraInput));
        EMRecipeType.FLUID_ALLOYING = register(Mekanism.rl("fluid_alloying"), MekanismRecipeBookCategories.COMBINING, recipeType -> new EMInputRecipeCache.TripleFluid<>(recipeType, FluidAlloyingRecipe::getMainInput, FluidAlloyingRecipe::getExtraInput, FluidAlloyingRecipe::getTertiaryExtraInput));
    }



}
