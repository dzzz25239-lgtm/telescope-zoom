package dev.telescopezoom.client.mixin;

import dev.telescopezoom.client.TelescopeZoomClient;
import net.minecraft.client.gui.render.GuiRenderer;
import net.minecraft.client.gui.render.state.SimpleGuiElementRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GuiRenderer.class)
public abstract class GuiRendererMixin {
	@Inject(method = "prepareSimpleElement(Lnet/minecraft/client/gui/render/state/SimpleGuiElementRenderState;)V", at = @At("HEAD"))
	private void telescopezoom$beginHudOpacity(SimpleGuiElementRenderState state, CallbackInfo ci) {
		TelescopeZoomClient.setRenderingHudElements(true);
		TelescopeZoomClient.setRenderingHotbarElement(TelescopeZoomClient.takeHotbarElement(state));
	}

	@Inject(method = "prepareSimpleElement(Lnet/minecraft/client/gui/render/state/SimpleGuiElementRenderState;)V", at = @At("RETURN"))
	private void telescopezoom$endHudOpacity(SimpleGuiElementRenderState state, CallbackInfo ci) {
		TelescopeZoomClient.setRenderingHudElements(false);
		TelescopeZoomClient.setRenderingHotbarElement(false);
	}
}
