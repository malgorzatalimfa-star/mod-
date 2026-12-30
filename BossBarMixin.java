package pl.armorenchants.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.armorenchants.Opt;

@Mixin(net.minecraft.client.gui.hud.BossBarHud.class)
public class BossBarMixin {
    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void armorenchants$skip(CallbackInfo ci) {
        if (Opt.BOSSBAR.on) ci.cancel();
    }
}
