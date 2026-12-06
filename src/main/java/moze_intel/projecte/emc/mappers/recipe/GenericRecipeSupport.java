package moze_intel.projecte.emc.mappers.recipe;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Best effort support for crafting station recipes that come from other mods.
 *
 * <p>Every 1.21.4 recipe has to answer {@link Recipe#placementInfo()}, which already gives us the ingredients of most modded
 * crafting tables for free. What is frequently missing is the result of the recipe, as the vanilla helper methods only know about
 * vanilla recipe classes. This helper falls back to the recipe display, and finally to a reflective scan of the recipe object, so
 * that recipes from other mods can still be converted into EMC values without any mod specific code.
 */
public final class GenericRecipeSupport {

	private static final ClassValue<Hints> HINTS = new ClassValue<>() {
		@Override
		protected Hints computeValue(@NotNull Class<?> type) {
			return new Hints(type);
		}
	};

	private GenericRecipeSupport() {
	}

	/**
	 * Tries to find the ingredients of a recipe without relying on any mod specific knowledge.
	 */
	@NotNull
	public static Collection<Ingredient> guessIngredients(@NotNull Recipe<?> recipe) {
		Hints hints = HINTS.get(recipe.getClass());
		List<Ingredient> found = new ArrayList<>();
		for (Method method : hints.ingredientMethods) {
			collectIngredients(invoke(method, recipe), found);
			if (!found.isEmpty()) {
				return found;
			}
		}
		for (Field field : hints.ingredientFields) {
			collectIngredients(read(field, recipe), found);
			if (!found.isEmpty()) {
				return found;
			}
		}
		return List.of();
	}

	/**
	 * Tries to find the output of a recipe without relying on any mod specific knowledge.
	 *
	 * @return the output, or null if it could not be determined
	 */
	@Nullable
	public static ItemStack guessOutput(@NotNull Recipe<?> recipe, @NotNull RegistryAccess registryAccess) {
		try {
			for (RecipeDisplay display : recipe.display()) {
				ItemStack stack = fromSlotDisplay(display.result());
				if (!stack.isEmpty()) {
					return stack;
				}
			}
		} catch (Exception ignored) {
			//Fall through to the reflective lookup below
		}
		Hints hints = HINTS.get(recipe.getClass());
		for (Method method : hints.outputMethods) {
			ItemStack stack = toStack(invoke(method, recipe));
			if (!stack.isEmpty()) {
				return stack;
			}
		}
		for (Method method : hints.contextualOutputMethods) {
			ItemStack stack = toStack(invokeWithContext(method, recipe, registryAccess));
			if (!stack.isEmpty()) {
				return stack;
			}
		}
		for (Field field : hints.outputFields) {
			ItemStack stack = toStack(read(field, recipe));
			if (!stack.isEmpty()) {
				return stack;
			}
		}
		return null;
	}

	/**
	 * Best effort lookup of how often the ingredients of a recipe have to be consumed, for example compressors that turn {@code cost}
	 * copies of an item into a single result. Returns {@code 1} when nothing sensible could be found.
	 */
	public static int guessInputMultiplier(@NotNull Recipe<?> recipe) {
		Hints hints = HINTS.get(recipe.getClass());
		for (Method method : hints.amountMethods) {
			int amount = toAmount(invoke(method, recipe));
			if (amount > 1) {
				return amount;
			}
		}
		for (Field field : hints.amountFields) {
			int amount = toAmount(read(field, recipe));
			if (amount > 1) {
				return amount;
			}
		}
		return 1;
	}

	private static int toAmount(@Nullable Object value) {
		if (value instanceof Integer amount && amount > 1 && amount <= 4096) {
			return amount;
		}
		return 1;
	}

	@NotNull
	private static ItemStack fromSlotDisplay(@Nullable SlotDisplay display) {
		if (display instanceof SlotDisplay.ItemStackSlotDisplay stackDisplay) {
			return stackDisplay.stack().copy();
		} else if (display instanceof SlotDisplay.ItemSlotDisplay itemDisplay) {
			return new ItemStack(itemDisplay.item().value());
		}
		return ItemStack.EMPTY;
	}

	@NotNull
	private static ItemStack toStack(@Nullable Object value) {
		if (value instanceof ItemStack stack) {
			return stack.copy();
		} else if (value instanceof Holder<?> holder && holder.value() instanceof Item item) {
			return new ItemStack(item);
		} else if (value instanceof Item item) {
			return new ItemStack(item);
		}
		return ItemStack.EMPTY;
	}

	private static void collectIngredients(@Nullable Object value, @NotNull List<Ingredient> found) {
		if (value instanceof Ingredient ingredient) {
			found.add(ingredient);
		} else if (value instanceof Collection<?> collection) {
			for (Object element : collection) {
				if (element instanceof Ingredient ingredient) {
					found.add(ingredient);
				}
			}
		} else if (value instanceof Object[] array) {
			for (Object element : array) {
				if (element instanceof Ingredient ingredient) {
					found.add(ingredient);
				}
			}
		}
	}

	@Nullable
	private static Object invoke(@NotNull Method method, @NotNull Object target) {
		try {
			if (!method.canAccess(target)) {
				method.setAccessible(true);
			}
			return method.invoke(target);
		} catch (Exception e) {
			return null;
		}
	}

	@Nullable
	private static Object invokeWithContext(@NotNull Method method, @NotNull Object target, @NotNull Object context) {
		try {
			if (!method.canAccess(target)) {
				method.setAccessible(true);
			}
			return method.invoke(target, context);
		} catch (Exception e) {
			return null;
		}
	}

	@Nullable
	private static Object read(@NotNull Field field, @NotNull Object target) {
		try {
			if (!field.canAccess(target)) {
				field.setAccessible(true);
			}
			return field.get(target);
		} catch (Exception e) {
			return null;
		}
	}

	/**
	 * Cached reflective view of a recipe class. Nothing mod specific is required, the members are picked by name and type.
	 */
	private static final class Hints {

		private final List<Method> ingredientMethods = new ArrayList<>();
		private final List<Method> outputMethods = new ArrayList<>();
		private final List<Method> contextualOutputMethods = new ArrayList<>();
		private final List<Method> amountMethods = new ArrayList<>();
		private final List<Field> ingredientFields = new ArrayList<>();
		private final List<Field> outputFields = new ArrayList<>();
		private final List<Field> amountFields = new ArrayList<>();

		private Hints(@NotNull Class<?> type) {
			for (Method method : type.getMethods()) {
				if (Modifier.isStatic(method.getModifiers()) || method.getDeclaringClass() == Object.class) {
					continue;
				}
				Class<?> returnType = method.getReturnType();
				if (method.getParameterCount() == 1) {
					//Modded recipes often expose their result only as getResultItem(HolderLookup.Provider), so remember those separately
					String contextualName = method.getName().toLowerCase(Locale.ROOT);
					Class<?> parameterType = method.getParameterTypes()[0];
					if ((contextualName.contains("result") || contextualName.contains("output"))
						&& (ItemStack.class.isAssignableFrom(returnType) || Item.class.isAssignableFrom(returnType) || Holder.class.isAssignableFrom(returnType))
						&& (parameterType.isAssignableFrom(RegistryAccess.class) || parameterType == HolderLookup.Provider.class
							|| parameterType.isAssignableFrom(HolderLookup.Provider.class) || parameterType == HolderLookup.class)) {
						contextualOutputMethods.add(method);
					}
					continue;
				}
				if (method.getParameterCount() != 0) {
					continue;
				}
				if (returnType == void.class) {
					continue;
				}
				String name = method.getName().toLowerCase(Locale.ROOT);
				if (name.contains("ingredient") || name.contains("input") || name.contains("item")) {
					if (Collection.class.isAssignableFrom(returnType) || returnType.isArray()) {
						ingredientMethods.add(method);
					}
				}
				if (name.contains("result") || name.contains("output")) {
					if (ItemStack.class.isAssignableFrom(returnType) || Item.class.isAssignableFrom(returnType) || Holder.class.isAssignableFrom(returnType)) {
						outputMethods.add(method);
					}
				}
				if (returnType == int.class || returnType == Integer.class) {
					if (name.equals("cost") || name.equals("getcost") || name.equals("amount") || name.equals("getamount") || name.equals("count")
						|| name.equals("getcount") || name.equals("required") || name.equals("getrequired") || name.equals("inputcount")
						|| name.equals("getinputcount") || name.equals("inputamount") || name.equals("getinputamount")) {
						amountMethods.add(method);
					}
				}
			}
			for (Class<?> current = type; current != null && current != Object.class; current = current.getSuperclass()) {
				for (Field field : current.getDeclaredFields()) {
					if (Modifier.isStatic(field.getModifiers())) {
						continue;
					}
					Class<?> fieldType = field.getType();
					String name = field.getName().toLowerCase(Locale.ROOT);
					if ((Collection.class.isAssignableFrom(fieldType) || fieldType.isArray()) && (name.contains("ingredient") || name.contains("input"))) {
						ingredientFields.add(field);
					}
					if (name.contains("result") || name.contains("output")) {
						if (ItemStack.class.isAssignableFrom(fieldType) || Item.class.isAssignableFrom(fieldType) || Holder.class.isAssignableFrom(fieldType)) {
							outputFields.add(field);
						}
					}
					if (fieldType == int.class || fieldType == Integer.class) {
						if (name.equals("cost") || name.equals("amount") || name.equals("count") || name.equals("required")
							|| name.equals("inputcount") || name.equals("inputamount")) {
							amountFields.add(field);
						}
					}
				}
			}
		}
	}
}