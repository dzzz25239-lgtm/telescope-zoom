package dev.telescopezoom.client.mixin;

import dev.telescopezoom.client.TelescopeZoomClient;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.hud.ChatHud;
import net.minecraft.client.gui.screen.ChatScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(MinecraftClient.class)
public abstract class MinecraftClientMixin {
	@Redirect(
			method = "openChatScreen(Lnet/minecraft/client/gui/hud/ChatHud$ChatMethod;)V",
			at = @At(
					value = "INVOKE",
					target = "Lnet/minecraft/client/gui/hud/ChatHud;setClientScreen(Lnet/minecraft/client/gui/hud/ChatHud$ChatMethod;Lnet/minecraft/client/gui/screen/ChatScreen$Factory;)V"
			)
	)
	private void telescopezoom$openChatWithTarget(ChatHud chatHud, ChatHud.ChatMethod method, ChatScreen.Factory<?> factory) {
		if (method == ChatHud.ChatMethod.MESSAGE && TelescopeZoomClient.isZooming()) {
			String target = TelescopeZoomClient.getTargetChatText();

			if (target != null) {
				chatHud.setClientScreen(method, (text, draft) -> new ChatScreen(target, false));
				return;
			}
		}

		chatHud.setClientScreen(method, factory);
	}
}
