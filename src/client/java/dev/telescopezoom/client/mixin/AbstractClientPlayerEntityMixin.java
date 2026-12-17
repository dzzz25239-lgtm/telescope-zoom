package dev.telescopezoom.client.mixin;

import dev.telescopezoom.client.TelescopeZoomClient;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractClientPlayerEntity.class)
public abstract class AbstractClientPlayerEntityMixin {
	@Inject(method = "getFovMultiplier(ZF)F", at = @At("RETURN"), cancellable = true)
	private void telescopezoom$applyZoomFov(boolean firstPerson, float fovEffectScale, CallbackInfoReturnable<Float> cir) {
		AbstractClientPlayerEntity player = (AbstractClientPlayerEntity) (Object) this;

		if (firstPerson
				&& player == MinecraftClient.getInstance().player
				&& TelescopeZoomClient.isZooming()
				&& !player.isUsingSpyglass()) {
			cir.setReturnValue(TelescopeZoomClient.getZoomMultiplier());
		}
	}
}
