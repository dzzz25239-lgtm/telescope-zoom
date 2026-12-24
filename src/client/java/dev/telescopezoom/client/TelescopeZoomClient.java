package dev.telescopezoom.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.render.state.SimpleGuiElementRenderState;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.projectile.ProjectileUtil;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Properties;
import java.util.Set;

/**
 * Client-only spyglass zoom. Holding the zoom key (C by default) applies the
 * same FOV, overlay, mouse sensitivity and sounds as a vanilla spyglass without
 * needing a spyglass item or any server-side changes.
 */
public final class TelescopeZoomClient implements ClientModInitializer {
	public static final String MOD_ID = "telescopezoom";

	private static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
	private static final String CONFIG_FILE_NAME = "telescope-zoom.properties";
	private static final String NORMAL_HUD_PROPERTY = "restoreNormalHud";

	/**
	 * Vanilla spyglass FOV multiplier (see SpyglassItem.FOV_MULTIPLIER).
	 */
	public static final float SPYGLASS_ZOOM_MULTIPLIER = 0.1F;

	/**
	 * Limits for adjusting the zoom with the mouse wheel: 0.02 is 50x
	 * magnification, 1.0 is the normal (unzoomed) field of view.
	 */
	private static final float MIN_ZOOM_MULTIPLIER = 0.02F;
	private static final float MAX_ZOOM_MULTIPLIER = 1.0F;

	/**
	 * Multiplicative change of the FOV multiplier per mouse wheel notch.
	 */
	private static final double ZOOM_SCROLL_STEP = 1.15;

	/**
	 * How far the target-under-crosshair raycasts reach while zooming.
	 */
	private static final double MAX_TARGET_DISTANCE = 512.0;

	/**
	 * Opacity applied to HUD elements while zooming.
	 */
	private static final float HUD_OPACITY = 0.75F;

	private static KeyBinding zoomKey;
	private static KeyBinding restoreHudKey;
	private static boolean zooming;
	private static float zoomMultiplier = SPYGLASS_ZOOM_MULTIPLIER;
	private static boolean restoreNormalHud;
	private static boolean renderingHudElements;
	private static boolean renderingHotbarElement;
	private static boolean renderingHotbarHud;
	private static final Set<SimpleGuiElementRenderState> HOTBAR_ELEMENTS =
			Collections.newSetFromMap(new IdentityHashMap<>());

	@Override
	public void onInitializeClient() {
		loadConfig();

		zoomKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
				"key.telescopezoom.zoom",
				InputUtil.Type.KEYSYM,
				GLFW.GLFW_KEY_C,
				KeyBinding.Category.MISC
		));
		restoreHudKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
				"key.telescopezoom.normal_hud",
				InputUtil.Type.KEYSYM,
				GLFW.GLFW_KEY_H,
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
			zoomMultiplier = SPYGLASS_ZOOM_MULTIPLIER;
			client.player.playSound(SoundEvents.ITEM_SPYGLASS_USE, 1.0F, 1.0F);
		} else if (!canZoom && zooming) {
			zooming = false;

			if (client.player != null && !client.player.isUsingSpyglass()) {
				client.player.playSound(SoundEvents.ITEM_SPYGLASS_STOP_USING, 1.0F, 1.0F);
			}
		}

		if (zooming && restoreHudKey.wasPressed()) {
			restoreNormalHud = !restoreNormalHud;
			saveConfig();
		}
	}

	private static Path getConfigPath() {
		return FabricLoader.getInstance().getConfigDir().resolve(CONFIG_FILE_NAME);
	}

	private static void loadConfig() {
		Path path = getConfigPath();

		if (!Files.isRegularFile(path)) {
			return;
		}

		Properties properties = new Properties();

		try (Reader reader = Files.newBufferedReader(path)) {
			properties.load(reader);
			restoreNormalHud = Boolean.parseBoolean(properties.getProperty(NORMAL_HUD_PROPERTY, "false"));
		} catch (IOException exception) {
			LOGGER.warn("Failed to load config from {}", path, exception);
		}
	}

	private static void saveConfig() {
		Path path = getConfigPath();
		Properties properties = new Properties();
		properties.setProperty(NORMAL_HUD_PROPERTY, Boolean.toString(restoreNormalHud));

		try {
			Path parent = path.getParent();

			if (parent != null) {
				Files.createDirectories(parent);
			}

			try (Writer writer = Files.newBufferedWriter(path)) {
				properties.store(writer, "Telescope Zoom client settings");
			}
		} catch (IOException exception) {
			LOGGER.warn("Failed to save config to {}", path, exception);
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
		return zooming ? zoomMultiplier : SPYGLASS_ZOOM_MULTIPLIER;
	}

	/**
	 * Marks whether GUI elements are currently collecting their vertices.
	 * Used to limit HUD transparency to GUI rendering only.
	 */
	public static void setRenderingHudElements(boolean rendering) {
		renderingHudElements = rendering;
	}

	/**
	 * Marks whether the simple GUI element currently being prepared belongs to
	 * the hotbar.
	 */
	public static void setRenderingHotbarElement(boolean rendering) {
		renderingHotbarElement = rendering;
	}

	/**
	 * Marks whether the hotbar HUD is currently creating GUI render states.
	 */
	public static void setRenderingHotbarHud(boolean rendering) {
		renderingHotbarHud = rendering;
	}

	/**
	 * Remembers a simple GUI element created while rendering the hotbar.
	 */
	public static void markHotbarElement(SimpleGuiElementRenderState state) {
		if (renderingHotbarHud) {
			HOTBAR_ELEMENTS.add(state);
		}
	}

	/**
	 * Checks and forgets whether a simple GUI element belongs to the hotbar.
	 */
	public static boolean takeHotbarElement(SimpleGuiElementRenderState state) {
		return HOTBAR_ELEMENTS.remove(state);
	}

	/**
	 * Multiplies the alpha channel of a HUD vertex color while zooming so the
	 * hotbar and other HUD elements become slightly transparent. When the new
	 * toggle key is active, only the hotbar stays transparent while the rest of
	 * the HUD is drawn at normal opacity.
	 *
	 * @param argb the original ARGB color
	 * @return the color with its alpha scaled while zooming
	 */
	public static int applyHudOpacity(int argb) {
		if (!zooming || !renderingHudElements) {
			return argb;
		}

		if (restoreNormalHud && !renderingHotbarElement) {
			return argb;
		}

		int alpha = argb >>> 24;
		int scaledAlpha = Math.round(alpha * HUD_OPACITY);
		return (scaledAlpha << 24) | (argb & 0x00FFFFFF);
	}

	/**
	 * Adjusts the current zoom with the mouse wheel. Positive values (wheel up)
	 * zoom in, negative values (wheel down) zoom out.
	 *
	 * @param verticalScroll the vertical mouse wheel scroll amount
	 * @return whether the scroll was handled by the active zoom
	 */
	public static boolean adjustZoom(double verticalScroll) {
		if (!zooming || verticalScroll == 0.0) {
			return false;
		}

		double scroll = Math.max(-10.0, Math.min(10.0, verticalScroll));
		double factor = Math.pow(ZOOM_SCROLL_STEP, scroll);
		zoomMultiplier = (float) Math.max(
				MIN_ZOOM_MULTIPLIER,
				Math.min(MAX_ZOOM_MULTIPLIER, zoomMultiplier / factor)
		);
		return true;
	}

	/**
	 * Casts long rays through the crosshair to find what the player is looking
	 * at through the scope. Living entities (mobs and players) win when they are
	 * closer than the targeted block; otherwise the block coordinates are used.
	 * The rays are much longer than the vanilla interaction range so distant
	 * targets can be shared in chat.
	 *
	 * @return the target formatted for chat, with a trailing space for typing,
	 *         or {@code null} if neither a living entity nor a block is targeted
	 */
	public static String getTargetChatText() {
		MinecraftClient client = MinecraftClient.getInstance();

		if (client.player == null || client.world == null) {
			return null;
		}

		Vec3d start = client.player.getCameraPosVec(1.0F);
		Vec3d direction = client.player.getRotationVec(1.0F);
		Vec3d end = start.add(direction.multiply(MAX_TARGET_DISTANCE));

		BlockHitResult blockHit = client.world.raycast(new RaycastContext(
				start,
				end,
				RaycastContext.ShapeType.OUTLINE,
				RaycastContext.FluidHandling.NONE,
				client.player
		));

		Box searchBox = client.player.getBoundingBox()
				.stretch(direction.multiply(MAX_TARGET_DISTANCE))
				.expand(1.0, 1.0, 1.0);
		EntityHitResult entityHit = ProjectileUtil.raycast(
				client.player,
				start,
				end,
				searchBox,
				entity -> entity != client.player
						&& entity instanceof LivingEntity
						&& !entity.isSpectator()
						&& entity.isAlive(),
				MAX_TARGET_DISTANCE * MAX_TARGET_DISTANCE
		);

		if (entityHit != null) {
			double entityDistanceSquared = start.squaredDistanceTo(entityHit.getPos());
			boolean blockIsCloser = blockHit.getType() == HitResult.Type.BLOCK
					&& start.squaredDistanceTo(blockHit.getPos()) < entityDistanceSquared;

			if (!blockIsCloser) {
				return formatEntityTarget(entityHit.getEntity());
			}
		}

		if (blockHit.getType() != HitResult.Type.BLOCK) {
			return null;
		}

		BlockPos pos = blockHit.getBlockPos();
		return pos.getX() + " " + pos.getY() + " " + pos.getZ() + " ";
	}

	private static String formatEntityTarget(Entity entity) {
		BlockPos pos = entity.getBlockPos();
		return entity.getStringifiedName() + " " + pos.getX() + " " + pos.getY() + " " + pos.getZ() + " ";
	}
}
