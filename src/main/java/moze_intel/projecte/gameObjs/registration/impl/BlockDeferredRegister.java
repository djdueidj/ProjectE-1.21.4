package moze_intel.projecte.gameObjs.registration.impl;

import java.util.function.Function;
import java.util.function.Supplier;
import moze_intel.projecte.gameObjs.registration.DoubleDeferredRegister;
import moze_intel.projecte.gameObjs.registration.RegistryIds;
import moze_intel.projecte.gameObjs.registration.impl.BlockRegistryObject.WallOrFloorBlockRegistryObject;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.StandingAndWallBlockItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.neoforge.registries.DeferredHolder;

public class BlockDeferredRegister extends DoubleDeferredRegister<Block, Item> {

	/**
	 * Creates block properties that are already bound to the id of the block currently being registered.
	 * 1.21.4 requires {@link BlockBehaviour.Properties#setId(ResourceKey)} before a block instance is created.
	 */
	public static BlockBehaviour.Properties props() {
		return RegistryIds.blockProps();
	}

	/**
	 * Creates item properties bound to the id of the block item currently being registered.
	 */
	public static Item.Properties itemProps() {
		return RegistryIds.itemProps();
	}

	public BlockDeferredRegister(String modid) {
		super(Registries.BLOCK, new ItemDeferredRegister(modid), modid);
	}

	public BlockRegistryObject<Block, BlockItem> register(String name, BlockBehaviour.Properties properties) {
		return register(name, () -> new Block(properties.setId(RegistryIds.blockKey())));
	}

	public <BLOCK extends Block> BlockRegistryObject<BLOCK, BlockItem> register(String name, Supplier<? extends BLOCK> blockSupplier) {
		return register(name, blockSupplier, block -> new BlockItem(block, RegistryIds.itemProps()));
	}

	public <BLOCK extends Block, WALL_BLOCK extends Block> WallOrFloorBlockRegistryObject<BLOCK, WALL_BLOCK, StandingAndWallBlockItem> registerWallOrFloorItem(String name,
			Function<BlockBehaviour.Properties, BLOCK> blockSupplier, Function<BlockBehaviour.Properties, WALL_BLOCK> wallBlockSupplier,
			Supplier<BlockBehaviour.Properties> baseProperties) {
		DeferredHolder<Block, BLOCK> primaryObject = primaryRegister.register(name,
				moze_intel.projecte.gameObjs.registration.PEDeferredRegister.identified(primaryRegister, name, () -> blockSupplier.apply(baseProperties.get())));
		DeferredHolder<Block, WALL_BLOCK> wallObject = primaryRegister.register("wall_" + name,
				moze_intel.projecte.gameObjs.registration.PEDeferredRegister.identified(primaryRegister, "wall_" + name, () -> wallBlockSupplier.apply(baseProperties.get())));
		return new WallOrFloorBlockRegistryObject<>(primaryObject, wallObject, secondaryRegister.register(name,
				moze_intel.projecte.gameObjs.registration.PEDeferredRegister.identified(secondaryRegister, name,
						() -> new StandingAndWallBlockItem(primaryObject.get(), wallObject.get(), Direction.DOWN, RegistryIds.itemProps()))));
	}

	public <BLOCK extends Block, ITEM extends BlockItem> BlockRegistryObject<BLOCK, ITEM> register(String name, Supplier<? extends BLOCK> blockSupplier,
			Function<BLOCK, ITEM> itemCreator) {
		return register(name, blockSupplier, itemCreator, BlockRegistryObject::new);
	}
}