package dev.telescopezoom.client.mixin;

import dev.telescopezoom.client.TelescopeZoomClient;
import net.minecraft.client.gui.render.state.GuiRenderState;
import net.minecraft.client.gui.render.state.SimpleGuiElementRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GuiRenderState.class)
public abstract class GuiRenderStateMixin {
	@Inject(
			method = "addSimpleElement(Lnet/minecraft/client/gui/render/state/SimpleGuiElementRenderState;)V",
			at = @At("HEAD")
	)
	private void telescopezoom$rememberHotbarElement(SimpleGuiElementRenderState state, CallbackInfo ci) {
		TelescopeZoomClient.markHotbarElement(state);
	}
}
