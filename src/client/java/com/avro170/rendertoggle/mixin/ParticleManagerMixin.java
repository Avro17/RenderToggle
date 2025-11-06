package com.avro170.rendertoggle.mixin;

import com.avro170.rendertoggle.RenderToggleClient;
import net.minecraft.client.particle.ParticleManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ParticleManager.class)
public class ParticleManagerMixin {
    @Inject(method = "renderParticles", at = @At("HEAD"), cancellable = true)
    private void cancelParticles(CallbackInfo ci) {
        if (RenderToggleClient.renderingDisabled && RenderToggleClient.canDisableRendering()) {
            ci.cancel();
        }
    }
}
