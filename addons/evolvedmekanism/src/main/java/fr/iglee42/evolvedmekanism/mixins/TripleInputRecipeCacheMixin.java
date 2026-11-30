package fr.iglee42.evolvedmekanism.mixins;

import fr.iglee42.evolvedmekanism.interfaces.EMInputRecipeCache;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Predicate;
import mekanism.api.recipes.MekanismRecipe;
import mekanism.api.recipes.ingredients.InputIngredient;
import mekanism.common.recipe.MekanismRecipeType;
import mekanism.common.recipe.lookup.cache.AbstractInputRecipeCache;
import mekanism.common.recipe.lookup.cache.TripleInputRecipeCache;
import mekanism.common.recipe.lookup.cache.type.IInputCache;
import net.minecraft.core.TypedInstance;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.util.TriPredicate;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

/// Adds [EMInputRecipeCache.IFindRecipes] (a lookup that does not require all three inputs to be present) to the triple input recipe cache.
@Mixin(value = TripleInputRecipeCache.class, remap = false)
public abstract class TripleInputRecipeCacheMixin<HOLDER_A, INPUT_A extends TypedInstance<HOLDER_A>, INGREDIENT_A extends InputIngredient<HOLDER_A, INPUT_A>,
      HOLDER_B, INPUT_B extends TypedInstance<HOLDER_B>, INGREDIENT_B extends InputIngredient<HOLDER_B, INPUT_B>,
      HOLDER_C, INPUT_C extends TypedInstance<HOLDER_C>, INGREDIENT_C extends InputIngredient<HOLDER_C, INPUT_C>,
      RECIPE extends MekanismRecipe<?, ?, ?> & TriPredicate<INPUT_A, INPUT_B, INPUT_C>,
      CACHE_A extends IInputCache<HOLDER_A, INPUT_A, INGREDIENT_A, RECIPE>, CACHE_B extends IInputCache<HOLDER_B, INPUT_B, INGREDIENT_B, RECIPE>,
      CACHE_C extends IInputCache<HOLDER_C, INPUT_C, INGREDIENT_C, RECIPE>> extends AbstractInputRecipeCache<RECIPE>
      implements EMInputRecipeCache.IFindRecipes<HOLDER_A, INPUT_A, INGREDIENT_A, HOLDER_B, INPUT_B, INGREDIENT_B, HOLDER_C, INPUT_C, INGREDIENT_C, RECIPE, CACHE_A, CACHE_B, CACHE_C> {

    @Shadow
    @Final
    private CACHE_A cacheA;
    @Shadow
    @Final
    private CACHE_B cacheB;
    @Shadow
    @Final
    private CACHE_C cacheC;
    @Shadow
    @Final
    private Function<RECIPE, INGREDIENT_A> inputAExtractor;
    @Shadow
    @Final
    private Function<RECIPE, INGREDIENT_B> inputBExtractor;
    @Shadow
    @Final
    private Function<RECIPE, INGREDIENT_C> inputCExtractor;
    @Shadow
    @Final
    private Set<RecipeHolder<RECIPE>> complexRecipes;

    protected TripleInputRecipeCacheMixin(MekanismRecipeType<?, ?, ?, RECIPE, ?> recipeType) {
        super(recipeType);
    }

    @Override
    public @Nullable RecipeHolder<RECIPE> findTypeBasedRecipe(@Nullable Level world, INPUT_A inputA, INPUT_B inputB, INPUT_C inputC, Predicate<RECIPE> matchCriteria) {
        initCacheIfNeeded(world);
        if (cacheA.isEmpty(inputA) || cacheB.isEmpty(inputB)) {
            //Don't allow empty primary inputs
            return null;
        }
        boolean checkC = !cacheC.isEmpty(inputC);
        //Lookup by A first (this is arbitrary), then fallback to the recipes that have a complex ingredient
        for (RecipeHolder<RECIPE> holder : cacheA.getRecipes(inputA)) {
            RECIPE recipe = holder.value();
            if (matchCriteria.test(recipe) && inputBExtractor.apply(recipe).testType(inputB) && (!checkC || inputCExtractor.apply(recipe).testType(inputC))) {
                return holder;
            }
        }
        for (RecipeHolder<RECIPE> holder : complexRecipes) {
            RECIPE recipe = holder.value();
            if (matchCriteria.test(recipe) && inputAExtractor.apply(recipe).testType(inputA) && inputBExtractor.apply(recipe).testType(inputB) &&
                (!checkC || inputCExtractor.apply(recipe).testType(inputC))) {
                return holder;
            }
        }
        return null;
    }
}
