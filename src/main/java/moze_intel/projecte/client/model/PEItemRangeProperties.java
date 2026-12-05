package moze_intel.projecte.client.model;

import com.mojang.serialization.MapCodec;
import moze_intel.projecte.gameObjs.registries.PEDataComponentTypes;
import moze_intel.projecte.gameObjs.registries.PEItems;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.properties.numeric.RangeSelectItemModelProperty;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

/**
 * Custom range select properties used by the item models of ProjectE to switch between "inactive" and "active" textures,
 * as well as the different modes of the Arcana ring style items.
 */
public final class PEItemRangeProperties {

	private PEItemRangeProperties() {
	}

	public record Active() implements RangeSelectItemModelProperty {

		public static final MapCodec<Active> CODEC = MapCodec.unit(new Active());

		@Override
		public float get(ItemStack stack, ClientLevel level, LivingEntity entity, int seed) {
			return stack.getOrDefault(PEDataComponentTypes.ACTIVE.get(), false) ? 1.0F : 0.0F;
		}

		@Override
		public MapCodec<Active> type() {
			return CODEC;
		}
	}

	public record Mode() implements RangeSelectItemModelProperty {

		public static final MapCodec<Mode> CODEC = MapCodec.unit(new Mode());

		@Override
		public float get(ItemStack stack, ClientLevel level, LivingEntity entity, int seed) {
			return stack.getOrDefault(PEDataComponentTypes.ARCANA_MODE.get(), PEItems.ARCANA_RING.asItem().getDefaultMode()).ordinal();
		}

		@Override
		public MapCodec<Mode> type() {
			return CODEC;
		}
	}
}
