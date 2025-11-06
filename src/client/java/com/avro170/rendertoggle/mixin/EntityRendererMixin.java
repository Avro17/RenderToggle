package com.avro170.rendertoggle.mixin;

import com.avro170.rendertoggle.RenderToggleClient;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityRenderDispatcher.class)
public class EntityRendererMixin {
    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void cancelEntityRender(CallbackInfo ci) {
        if (RenderToggleClient.renderingDisabled && RenderToggleClient.canDisableRendering()) {
            ci.cancel();
        }
    }
}
