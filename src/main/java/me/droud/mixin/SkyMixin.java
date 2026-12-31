package me.droud.mixin;

import me.droud.Droud;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.SkyRendering;
import net.minecraft.client.render.state.SkyRenderState;
import net.minecraft.client.world.ClientWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SkyRendering.class)
public class SkyMixin {
    @Inject(method = "updateRenderState", at = @At("TAIL"))
    private void sky(ClientWorld world, float delta, Camera camera, SkyRenderState state, CallbackInfo ci) {
        if (Droud.customSky) state.skyColor = 0xFF000000 | Droud.COLORS[Droud.color];
    }
}
