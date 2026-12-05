package moze_intel.projecte.gameObjs.registration;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Tracks the id of the entry that is currently being created so that {@link Item.Properties} and
 * {@link BlockBehaviour.Properties} can be bound to it. 1.21.4 requires both of them to know their registry id
 * before the item/block instance is constructed.
 */
public final class RegistryIds {

	private static final ThreadLocal<ResourceKey<? extends Registry<?>>> CURRENT_REGISTRY = new ThreadLocal<>();
	private static final ThreadLocal<ResourceLocation> CURRENT_ID = new ThreadLocal<>();

	private RegistryIds() {
	}

	static void push(@NotNull ResourceKey<? extends Registry<?>> registry, @NotNull ResourceLocation id) {
		CURRENT_REGISTRY.set(registry);
		CURRENT_ID.set(id);
	}

	static void pop() {
		CURRENT_REGISTRY.remove();
		CURRENT_ID.remove();
	}

	@Nullable
	public static ResourceLocation currentId() {
		return CURRENT_ID.get();
	}

	public static boolean isCurrent(@Nullable ResourceKey<? extends Registry<?>> registry) {
		return registry != null && registry.equals(CURRENT_REGISTRY.get()) && CURRENT_ID.get() != null;
	}

	/**
	 * Creates item properties bound to the id of the item currently being registered.
	 */
	@NotNull
	public static Item.Properties itemProps() {
		Item.Properties properties = new Item.Properties();
		ResourceLocation id = currentId();
		if (id != null) {
			properties.setId(ResourceKey.create(Registries.ITEM, id));
		}
		return properties;
	}

	/**
	 * Creates block properties bound to the id of the block currently being registered.
	 */
	@NotNull
	public static BlockBehaviour.Properties blockProps() {
		BlockBehaviour.Properties properties = BlockBehaviour.Properties.of();
		ResourceLocation id = currentId();
		if (id != null) {
			properties.setId(ResourceKey.create(Registries.BLOCK, id));
		}
		return properties;
	}

	@NotNull
	public static ResourceKey<Item> itemKey() {
		ResourceLocation id = currentId();
		if (id == null) {
			throw new IllegalStateException("No registry id is currently being created");
		}
		return ResourceKey.create(Registries.ITEM, id);
	}

	@NotNull
	public static ResourceKey<Block> blockKey() {
		ResourceLocation id = currentId();
		if (id == null) {
			throw new IllegalStateException("No registry id is currently being created");
		}
		return ResourceKey.create(Registries.BLOCK, id);
	}
}
