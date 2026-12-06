package moze_intel.projecte.emc.mappers.recipe;

import java.util.Collection;
import java.util.List;
import moze_intel.projecte.api.mapper.collector.IMappingCollector;
import moze_intel.projecte.api.mapper.recipe.INSSFakeGroupManager;
import moze_intel.projecte.api.mapper.recipe.RecipeTypeMapper;
import moze_intel.projecte.api.nss.NormalizedSimpleStack;
import moze_intel.projecte.config.PEConfigTranslations;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SmithingTransformRecipe;
import net.minecraft.world.item.crafting.SmithingTrimRecipe;
import java.util.Optional;
import java.util.stream.Stream;

@RecipeTypeMapper(priority = Integer.MIN_VALUE)
public class FallbackRecipeTypeMapper extends BaseRecipeTypeMapper {

	@Override
	public String getName() {
		return PEConfigTranslations.MAPPING_CRAFTING_MAPPER_FALLBACK.title();
	}

	@Override
	public String getTranslationKey() {
		return PEConfigTranslations.MAPPING_CRAFTING_MAPPER_FALLBACK.getTranslationKey();
	}

	@Override
	public String getDescription() {
		return PEConfigTranslations.MAPPING_CRAFTING_MAPPER_FALLBACK.tooltip();
	}

	@Override
	public boolean canHandle(RecipeType<?> recipeType) {
		//Pretend that we can handle
		return true;
	}

	@Override
	public boolean handleRecipe(IMappingCollector<NormalizedSimpleStack, Long> mapper, RecipeHolder<?> recipeHolder, RegistryAccess registryAccess, INSSFakeGroupManager fakeGroupManager) {
		//Note: We no longer require the recipe to be one of the vanilla crafting classes, as recipes from other mods' crafting
		// stations (crafting tables, extreme crafting tables, ...) can be resolved generically via their placement info,
		// recipe display, or a reflective lookup of their result. This also covers recipes that extend the vanilla classes.
		boolean handled = super.handleRecipe(mapper, recipeHolder, registryAccess, fakeGroupManager);
		if (!handled && moze_intel.projecte.PECore.LOGGER.isDebugEnabled()) {
			Recipe<?> value = recipeHolder.value();
			ItemStack output = getRecipeOutput(value, registryAccess);
			Collection<Ingredient> ingredients = getIngredients(value);
			moze_intel.projecte.PECore.LOGGER.debug("Skipped recipe {} of type {}: special={}, output={}, ingredients={}",
					recipeHolder.id().location(), value.getType(), value.isSpecial(), output, ingredients.size());
		}
		return handled;
	}

	@Override
	protected boolean skipSpecialRecipe(Recipe<?> recipe) {
		//The fallback mapper is the last resort, so modded "special" recipes (nearly every modded crafting station flags its recipes that
		// way) are still worth a try as long as they are not one of the vanilla classes, which are skipped like before.
		return isVanillaRecipe(recipe);
	}

	@Override
	protected Collection<Ingredient> getIngredients(Recipe<?> recipe) {
		Collection<Ingredient> ingredients = super.getIngredients(recipe);
		if (ingredients.isEmpty()) {
			//If the extension of upgrade recipe doesn't override getIngredients (just like vanilla doesn't)
			// grab the values from the recipe's object itself
			if (recipe instanceof SmithingTransformRecipe transformRecipe) {
				return Stream.of(transformRecipe.template, transformRecipe.base, transformRecipe.addition).flatMap(Optional::stream).toList();
			} else if (recipe instanceof SmithingTrimRecipe trimRecipe) {
				return Stream.of(trimRecipe.template, trimRecipe.base, trimRecipe.addition).flatMap(Optional::stream).toList();
			}
		}
		return ingredients;
	}
}