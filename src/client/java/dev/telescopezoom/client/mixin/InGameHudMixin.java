package dev.telescopezoom.client.mixin;

import dev.telescopezoom.client.TelescopeZoomClient;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.network.ClientPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(InGameHud.class)
public abstract class InGameHudMixin {
	@Redirect(
			method = "renderMiscOverlays(Lnet/minecraft/client/gui/DrawContext;Lnet/minecraft/client/render/RenderTickCounter;)V",
			at = @At(
					value = "INVOKE",
					target = "Lnet/minecraft/client/network/ClientPlayerEntity;isUsingSpyglass()Z"
			)
	)
	private boolean telescopezoom$showSpyglassOverlay(ClientPlayerEntity player) {
		return player.isUsingSpyglass() || TelescopeZoomClient.isZooming();
	}
}
