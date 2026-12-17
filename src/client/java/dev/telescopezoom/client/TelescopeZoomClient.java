package dev.telescopezoom.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import org.lwjgl.glfw.GLFW;

/**
 * Client-only spyglass zoom. Holding the zoom key (C by default) applies the
 * same FOV, overlay, mouse sensitivity and sounds as a vanilla spyglass without
 * needing a spyglass item or any server-side changes.
 */
public final class TelescopeZoomClient implements ClientModInitializer {
	public static final String MOD_ID = "telescopezoom";

	/**
	 * Vanilla spyglass FOV multiplier (see SpyglassItem.FOV_MULTIPLIER).
	 */
	public static final float SPYGLASS_ZOOM_MULTIPLIER = 0.1F;

	/**
	 * How far the block-under-crosshair raycast reaches while zooming.
	 */
	private static final double MAX_COORDINATE_DISTANCE = 512.0;

	private static KeyBinding zoomKey;
	private static boolean zooming;

	@Override
	public void onInitializeClient() {
		zoomKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
				"key.telescopezoom.zoom",
				InputUtil.Type.KEYSYM,
				GLFW.GLFW_KEY_C,
				KeyBinding.Category.MISC
		));

		ClientTickEvents.END_CLIENT_TICK.register(TelescopeZoomClient::onEndClientTick);
	}

	private static void onEndClientTick(MinecraftClient client) {
		boolean canZoom = client.player != null
				&& client.currentScreen == null
				&& client.options.getPerspective().isFirstPerson()
				&& zoomKey.isPressed()
				&& !client.player.isUsingSpyglass();

		if (canZoom && !zooming) {
			zooming = true;
			client.player.playSound(SoundEvents.ITEM_SPYGLASS_USE, 1.0F, 1.0F);
		} else if (!canZoom && zooming) {
			zooming = false;

			if (client.player != null && !client.player.isUsingSpyglass()) {
				client.player.playSound(SoundEvents.ITEM_SPYGLASS_STOP_USING, 1.0F, 1.0F);
			}
		}
	}

	/**
	 * @return whether the mod's spyglass zoom is currently active
	 */
	public static boolean isZooming() {
		return zooming;
	}

	/**
	 * @return the FOV multiplier applied while zooming
	 */
	public static float getZoomMultiplier() {
		return SPYGLASS_ZOOM_MULTIPLIER;
	}

	/**
	 * Casts a long ray through the crosshair to find the block the player is
	 * looking at through the scope. The ray is much longer than the vanilla
	 * interaction range so distant blocks can be shared in chat.
	 *
	 * @return coordinates formatted for chat, with a trailing space for typing,
	 *         or {@code null} if no block is targeted
	 */
	public static String getTargetBlockCoordinates() {
		MinecraftClient client = MinecraftClient.getInstance();

		if (client.player == null || client.world == null) {
			return null;
		}

		Vec3d start = client.player.getCameraPosVec(1.0F);
		Vec3d direction = client.player.getRotationVec(1.0F);
		Vec3d end = start.add(direction.multiply(MAX_COORDINATE_DISTANCE));

		BlockHitResult hit = client.world.raycast(new RaycastContext(
				start,
				end,
				RaycastContext.ShapeType.OUTLINE,
				RaycastContext.FluidHandling.NONE,
				client.player
		));

		if (hit.getType() != HitResult.Type.BLOCK) {
			return null;
		}

		BlockPos pos = hit.getBlockPos();
		return pos.getX() + " " + pos.getY() + " " + pos.getZ() + " ";
	}
}
