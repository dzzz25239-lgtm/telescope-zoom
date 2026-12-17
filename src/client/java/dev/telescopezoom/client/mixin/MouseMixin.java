package dev.telescopezoom.client.mixin;

import dev.telescopezoom.client.TelescopeZoomClient;
import net.minecraft.client.Mouse;
import net.minecraft.client.network.ClientPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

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
}
