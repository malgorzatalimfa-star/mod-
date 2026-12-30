package pl.armorenchants.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.armorenchants.Opt;

@Mixin(net.minecraft.client.render.WorldRenderer.class)
public class WeatherMixin {
    @Inject(method = "renderWeather", at = @At("HEAD"), cancellable = true)
    private void armorenchants$skip(CallbackInfo ci) {
        if (Opt.WEATHER.on) ci.cancel();
    }
}
