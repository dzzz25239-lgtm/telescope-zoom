package dev.telescopezoom.client.mixin;

import dev.telescopezoom.client.TelescopeZoomClient;
import net.minecraft.client.Mouse;
import net.minecraft.client.network.ClientPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Mouse.class)
public abstract class MouseMixin {
	@Redirect(
			method = "updateMouse(D)V",
			at = @At(
					value = "INVOKE",
					target = "Lnet/minecraft/client/network/ClientPlayerEntity;isUsingSpyglass()Z"
			)
	)
	private boolean telescopezoom$slowMouseLikeSpyglass(ClientPlayerEntity player) {
		return player.isUsingSpyglass() || TelescopeZoomClient.isZooming();
	}

	@Inject(method = "onMouseScroll(JDD)V", at = @At("HEAD"), cancellable = true)
	private void telescopezoom$adjustZoomWithScroll(long window, double horizontal, double vertical, CallbackInfo ci) {
		if (TelescopeZoomClient.adjustZoom(vertical)) {
			ci.cancel();
		}
	}
}
