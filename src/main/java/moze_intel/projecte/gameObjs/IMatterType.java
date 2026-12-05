package moze_intel.projecte.gameObjs;

import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.level.block.Block;

/**
 * 1.21.4 removed the {@code Tier} interface, tools now take a {@link ToolMaterial} record. Matter types therefore expose both the raw values and
 * a ready to use tool material.
 */
public interface IMatterType {

	float getChargeModifier();

	int getMatterTier();

	float getSpeed();

	float getAttackDamageBonus();

	TagKey<Block> getIncorrectBlocksForDrops();

	/**
	 * @return The tool material backing any tool made of this matter type.
	 */
	ToolMaterial asToolMaterial();
}
