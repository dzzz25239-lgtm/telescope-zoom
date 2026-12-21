package dev.telescopezoom.client.mixin;

import dev.telescopezoom.client.TelescopeZoomClient;
import net.minecraft.client.render.BufferBuilder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(BufferBuilder.class)
public abstract class BufferBuilderMixin {
	@ModifyVariable(
			method = "color(I)Lnet/minecraft/client/render/VertexConsumer;",
			at = @At("HEAD"),
			argsOnly = true
	)
	private int telescopezoom$applyHudOpacity(int argb) {
		return TelescopeZoomClient.applyHudOpacity(argb);
	}

	@ModifyVariable(
			method = "color(IIII)Lnet/minecraft/client/render/VertexConsumer;",
			at = @At("HEAD"),
			argsOnly = true,
			ordinal = 3
	)
	private int telescopezoom$applyHudOpacityToAlpha(int alpha) {
		int opaque = 0xFF000000 | alpha;
		return TelescopeZoomClient.applyHudOpacity(opaque) & 0xFF;
	}
}
