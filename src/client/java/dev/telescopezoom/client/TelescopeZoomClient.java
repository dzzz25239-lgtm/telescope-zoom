package dev.telescopezoom.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.sound.SoundEvents;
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
}
