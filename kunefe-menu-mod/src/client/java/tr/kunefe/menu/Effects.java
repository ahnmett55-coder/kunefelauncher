package tr.kunefe.menu;

import net.minecraft.client.MinecraftClient;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;

/** İz efektleri (VIP+): yürürken ayaklarının altında partikül bırakır. Sadece sende görünür. */
public final class Effects {
    public static final String[] TRAIL = {"Kapalı", "Alev", "Kalp", "Büyü", "Kıvılcım"};
    private Effects() {}

    public static void tick(MinecraftClient mc) {
        int t = KunefeConfig.d.trail;
        if (t <= 0 || mc.player == null || mc.world == null || Cloud.tier < 2) return;
        if (mc.player.getVelocity().horizontalLengthSquared() < 0.0004) return;
        ParticleEffect p = t == 1 ? ParticleTypes.FLAME : t == 2 ? ParticleTypes.HEART : t == 3 ? ParticleTypes.WITCH : ParticleTypes.END_ROD;
        if (mc.player.age % 2 == 0)
            mc.world.addParticleClient(p, mc.player.getX(), mc.player.getY() + 0.1, mc.player.getZ(), 0, 0.02, 0);
    }
}
