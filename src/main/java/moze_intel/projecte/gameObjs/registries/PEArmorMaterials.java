package moze_intel.projecte.gameObjs.registries;

import java.util.EnumMap;
import java.util.Map;
import moze_intel.projecte.PECore;
import net.minecraft.Util;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;

/**
 * In 1.21.4 armor materials are no longer registry entries but plain records referenced directly by items. The visual layers moved to client side
 * equipment assets ({@code assets/projecte/equipment/<name>.json}).
 */
public class PEArmorMaterials {

	private PEArmorMaterials() {
	}

	/**
	 * Same slot to defense mapping as vanilla diamond armor.
	 */
	private static final Map<ArmorType, Integer> DIAMOND_RESISTANCES = Util.make(new EnumMap<>(ArmorType.class), map -> {
		map.put(ArmorType.BOOTS, 3);
		map.put(ArmorType.LEGGINGS, 6);
		map.put(ArmorType.CHESTPLATE, 8);
		map.put(ArmorType.HELMET, 3);
		map.put(ArmorType.BODY, 11);
	});

	/**
	 * Vanilla diamond armor uses a durability multiplier of 33.
	 */
	private static final int DURABILITY = 33;

	public static final ArmorMaterial DARK_MATTER = create("dark_matter", 0.1F);
	public static final ArmorMaterial RED_MATTER = create("red_matter", 0.2F);
	public static final ArmorMaterial GEM_ARMOR = create("gem_armor", 0.25F);

	private static ArmorMaterial create(String name, float knockbackResistance) {
		ResourceLocation id = PECore.rl(name);
		return new ArmorMaterial(
				DURABILITY,
				DIAMOND_RESISTANCES,
				//1.21.4 requires a positive enchantment value, vanilla diamond armor uses 10
				10,
				SoundEvents.ARMOR_EQUIP_NETHERITE,
				2,
				knockbackResistance,
				TagKey.create(Registries.ITEM, id),
				ResourceKey.<EquipmentAsset>create(EquipmentAssets.ROOT_ID, id)
		);
	}
}
