package pl.armorenchants.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.armorenchants.Opt;

@Mixin(net.minecraft.client.particle.ParticleManager.class)
public class ParticleMixin {
    @Inject(method = "addParticle(Lnet/minecraft/client/particle/Particle;)V", at = @At("HEAD"), cancellable = true)
    private void armorenchants$skip(CallbackInfo ci) {
        if (Opt.PARTICLES.on) ci.cancel();
    }
}
