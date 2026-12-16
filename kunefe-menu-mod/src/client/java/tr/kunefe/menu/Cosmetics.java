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

    /** Seçili ve sahip olunan kozmetik (yoksa 0). */
    public static int selected() {
        int c = KunefeConfig.d.cosmetic;
        if (c <= 0 || c >= NAMES.length) return 0;
        return Cloud.owns("c", c) ? c : 0;
    }

    private static void spawn(MinecraftClient mc, int c, double x, double y, double z) {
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
            case 6: p(mc, ParticleTypes.END_ROD, x + (Math.random() - 0.5) * 0.3, y + 0.2, z + (Math.random() - 0.5) * 0.3); break;
            case 7: p(mc, ParticleTypes.SOUL_FIRE_FLAME, x + Math.cos(a) * 0.6, y + 0.9, z + Math.sin(a) * 0.6); break;
            default: break;
        }
    }

    public static void tick(MinecraftClient mc) {
        if (mc.player == null || mc.world == null || mc.isPaused()) return;
        t++;
        int every = 2;
        if (KunefeConfig.d.cosmeticSmart) {
            int fps = mc.getCurrentFps();
            if (fps < 25) return;
            if (fps < 45) every = 5;
        }
        if (t % every != 0) return;
        // kendin (birinci şahısta kendini görmezsin: üretme)
        int mine = selected();
        if (mine > 0 && mc.options.getPerspective() != Perspective.FIRST_PERSON) {
            spawn(mc, mine, mc.player.getX(), mc.player.getY(), mc.player.getZ());
        }
        // diğer KünefeLauncher oyuncuları
        if (Cloud.COS.isEmpty()) return;
        int n = 0;
        for (net.minecraft.entity.player.PlayerEntity o : mc.world.getPlayers()) {
            if (o == mc.player || n >= 6) continue;
            Integer c = Cloud.COS.get(o.getName().getString().toLowerCase(java.util.Locale.ROOT));
            if (c == null || c <= 0 || c >= NAMES.length) continue;
            if (mc.player.squaredDistanceTo(o) > 24 * 24) continue;
            spawn(mc, c, o.getX(), o.getY(), o.getZ());
            n++;
        }
    }
}
