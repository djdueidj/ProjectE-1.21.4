package moze_intel.projecte.rendering;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import java.util.UUID;
import moze_intel.projecte.PECore;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.neoforged.fml.loading.FMLEnvironment;
import org.jetbrains.annotations.NotNull;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.state.PlayerRenderState;

public class LayerYue extends RenderLayer<PlayerRenderState, PlayerModel> {

	private static final UUID SIN_UUID = UUID.fromString("5f86012c-ca4b-451a-989c-8fab167af647");
	private static final UUID CLAR_UUID = UUID.fromString("e5c59746-9cf7-4940-a849-d09e1f1efc13");
	private static final ResourceLocation HEART_LOC = PECore.rl("textures/models/heartcircle.png");
	private static final ResourceLocation YUE_LOC = PECore.rl("textures/models/yuecircle.png");

	public LayerYue(PlayerRenderer renderer) {
		super(renderer);
	}

	@Override
	public void render(@NotNull PoseStack matrix, @NotNull MultiBufferSource renderer, int light, @NotNull PlayerRenderState state, float yRot, float xRot) {
		if (state.isInvisibleToPlayer) {
			return;
		}
		if (!FMLEnvironment.production || isAuthor(state)) {
			matrix.pushPose();
			getParentModel().body.translateAndRotate(matrix);
			double yShift = -0.498;
			if (state.isCrouching) {
				//Only modify where it renders if the player's pose is crouching
				matrix.mulPose(Axis.XN.rotation(0.5F));
				yShift = -0.44;
			}
			matrix.mulPose(Axis.ZP.rotation(Mth.PI));
			matrix.scale(3, 3, 3);
			matrix.translate(-0.5, yShift, -0.5);
			VertexConsumer builder = renderer.getBuffer(PERenderType.YEU_RENDERER.apply(getTextureLocation(state)));
			Pose pose = matrix.last();
			builder.addVertex(pose, 0, 0, 0).setUv(0, 0).setColor(0, 255, 0, 255);
			builder.addVertex(pose, 0, 0, 1).setUv(0, 1).setColor(0, 255, 0, 255);
			builder.addVertex(pose, 1, 0, 1).setUv(1, 1).setColor(0, 255, 0, 255);
			builder.addVertex(pose, 1, 0, 0).setUv(1, 0).setColor(0, 255, 0, 255);
			matrix.popPose();
		}
	}

	private static boolean isAuthor(@NotNull PlayerRenderState state) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.level != null && mc.level.getEntity(state.id) instanceof AbstractClientPlayer player) {
			return SIN_UUID.equals(player.getUUID()) || CLAR_UUID.equals(player.getUUID());
		}
		return false;
	}

	@NotNull
	protected ResourceLocation getTextureLocation(@NotNull PlayerRenderState state) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.level != null && mc.level.getEntity(state.id) instanceof AbstractClientPlayer player && CLAR_UUID.equals(player.getUUID())) {
			return HEART_LOC;
		}
		return YUE_LOC;
	}
}