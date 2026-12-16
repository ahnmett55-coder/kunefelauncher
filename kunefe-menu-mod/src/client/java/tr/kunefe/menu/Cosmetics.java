package tr.kunefe.menu;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.Perspective;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;

/** Künefe kozmetikleri (parçacık tabanlı, FPS'e duyarlı). Sadece sen görürsün. */
public final class Cosmetics {
    public static final String[] NAMES = {"Yok", "Ateş Aurası", "Kalp Yağmuru", "Nota Dansı", "Büyü Halkası",
            "Melek Halesi", "Yıldız İzi", "Ruh Ateşi"};
    public static final String[] DESC = {"Kozmetik kullanma", "Ayaklarında dönen alev", "Başının üstünde kalpler",
            "Etrafında dans eden notalar", "Etrafında dönen büyü", "Başının üstünde ışık halkası",
            "Yürürken arkanda yıldız izi", "Mavi ruh alevi aurası"};

    private static int t;

    private Cosmetics() {}

    private static void p(MinecraftClient mc, ParticleEffect e, double x, double y, double z) {
        try { mc.world.addParticle(e, x, y, z, 0, 0.01, 0); } catch (Throwable ignored) {}
    }

    public static void tick(MinecraftClient mc) {
        int c = KunefeConfig.d.cosmetic;
        if (c <= 0 || mc.player == null || mc.world == null || mc.isPaused()) return;
        // Birinci şahıs: kendini görmezsin, hiç parçacık üretme (FPS kazancı)
        if (mc.options.getPerspective() == Perspective.FIRST_PERSON) return;
        t++;
        int every = 2;
        if (KunefeConfig.d.cosmeticSmart) {
            int fps = mc.getCurrentFps();
            if (fps < 25) return;
            if (fps < 45) every = 5;
        }
        if (t % every != 0) return;
        double x = mc.player.getX(), y = mc.player.getY(), z = mc.player.getZ();
        double a = t * 0.35;
        switch (c) {
            case 1: p(mc, ParticleTypes.FLAME, x + Math.cos(a) * 0.6, y + 0.1, z + Math.sin(a) * 0.6); break;
            case 2: p(mc, ParticleTypes.HEART, x + (Math.random() - 0.5) * 0.6, y + 2.2, z + (Math.random() - 0.5) * 0.6); break;
            case 3: p(mc, ParticleTypes.NOTE, x + Math.cos(a) * 0.7, y + 1.0 + Math.sin(a * 0.5) * 0.5, z + Math.sin(a) * 0.7); break;
            case 4: p(mc, ParticleTypes.WITCH, x + Math.cos(a) * 0.7, y + 1.0 + Math.sin(a) * 0.4, z + Math.sin(a) * 0.7); break;
            case 5:
                p(mc, ParticleTypes.END_ROD, x + Math.cos(a) * 0.35, y + 2.25, z + Math.sin(a) * 0.35);
                p(mc, ParticleTypes.END_ROD, x + Math.cos(a + Math.PI) * 0.35, y + 2.25, z + Math.sin(a + Math.PI) * 0.35);
                break;
            case 6:
                if (mc.player.getVelocity().horizontalLengthSquared() > 0.001) p(mc, ParticleTypes.END_ROD, x, y + 0.2, z);
                break;
            case 7: p(mc, ParticleTypes.SOUL_FIRE_FLAME, x + Math.cos(a) * 0.6, y + 0.9, z + Math.sin(a) * 0.6); break;
            default: break;
        }
    }
}
