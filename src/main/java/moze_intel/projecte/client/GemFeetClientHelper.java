package moze_intel.projecte.client;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Player;

/**
 * Client only helpers for {@link moze_intel.projecte.gameObjs.items.armor.GemFeet}. Keeping the client classes in a separate
 * class makes sure they are never loaded on a dedicated server.
 */
public final class GemFeetClientHelper {

	private GemFeetClientHelper() {
	}

	public static boolean isJumpPressed(Player player) {
		return player instanceof LocalPlayer clientPlayer && clientPlayer.input.keyPresses.jump();
	}
}
