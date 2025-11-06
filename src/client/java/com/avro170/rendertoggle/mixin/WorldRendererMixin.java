package com.avro170.rendertoggle.mixin;

import com.avro170.rendertoggle.RenderToggleClient;
import net.minecraft.client.render.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(WorldRenderer.class)
public class WorldRendererMixin {
	@Inject(method = "render", at = @At("HEAD"), cancellable = true)
	private void cancelRender(CallbackInfo ci) {
		// Проверяем и canDisableRendering() чтобы не блокировать загрузку
		if (RenderToggleClient.renderingDisabled && RenderToggleClient.canDisableRendering()) {
			ci.cancel();
		}
	}
}
