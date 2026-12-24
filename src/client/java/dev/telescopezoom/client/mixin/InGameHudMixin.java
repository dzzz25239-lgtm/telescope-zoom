package dev.telescopezoom.client.mixin;

import dev.telescopezoom.client.TelescopeZoomClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.RenderTickCounter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameHud.class)
public abstract class InGameHudMixin {
	@Inject(method = "renderHotbar(Lnet/minecraft/client/gui/DrawContext;Lnet/minecraft/client/render/RenderTickCounter;)V", at = @At("HEAD"))
	private void telescopezoom$beginHotbar(DrawContext context, RenderTickCounter tickCounter, CallbackInfo ci) {
		TelescopeZoomClient.setRenderingHotbarHud(true);
	}

	@Inject(method = "renderHotbar(Lnet/minecraft/client/gui/DrawContext;Lnet/minecraft/client/render/RenderTickCounter;)V", at = @At("RETURN"))
	private void telescopezoom$endHotbar(DrawContext context, RenderTickCounter tickCounter, CallbackInfo ci) {
		TelescopeZoomClient.setRenderingHotbarHud(false);
	}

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
