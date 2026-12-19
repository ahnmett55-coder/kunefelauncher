package tr.kunefe.menu.mixin;

import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleManager;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import tr.kunefe.menu.KunefeConfig;

/** Kristal Ayarları: kristal patlama partiküllerini istemcide gizler. */
@Mixin(ParticleManager.class)
public class ParticleManagerMixin {
    @Inject(method = "addParticle(Lnet/minecraft/particle/ParticleEffect;DDDDDD)Lnet/minecraft/client/particle/Particle;",
            at = @At("HEAD"), cancellable = true, require = 0)
    private void kunefe$crystal(ParticleEffect p, double x, double y, double z, double vx, double vy, double vz,
                                CallbackInfoReturnable<Particle> cir) {
        try {
            if (KunefeConfig.d.noCrystalFx && (p.getType() == ParticleTypes.EXPLOSION_EMITTER || p.getType() == ParticleTypes.EXPLOSION)) {
                cir.setReturnValue(null);
            }
            if (KunefeConfig.d.noCrystalSmoke && (p.getType() == ParticleTypes.LARGE_SMOKE)) {
                cir.setReturnValue(null);
            }
        } catch (Throwable ignored) {}
    }
}
