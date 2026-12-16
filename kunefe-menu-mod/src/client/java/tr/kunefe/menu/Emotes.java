package tr.kunefe.menu;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.Perspective;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.Hand;

/** Künefe emoteleri: gerçek hareketlerden oluşur, bu yüzden mod olmayan oyuncular da görür. */
public final class Emotes {
    public static final String[] NAMES = {"", "Selam", "Dans", "Zıplayan", "Dönüş", "Zafer Dansı", "Havai Fişek"};
    public static final String[] DESC = {"", "El sallar", "Dönerek eğilip kalkar", "Sürekli zıplar ve el sallar",
            "Hızlı tur atar", "Zıplar, döner, kutlar", "Havai fişek yağdırır"};
    private static final int[] LEN = {0, 60, 90, 80, 40, 100, 80};

    private static int active;
    private static int t;
    private static Perspective prev;

    private Emotes() {}

    public static boolean playing() {
        return active != 0;
    }

    public static void play(MinecraftClient mc, int id) {
        if (mc.player == null || id <= 0 || id >= NAMES.length) return;
        if (!Cloud.owns("e", id)) return;
        stop(mc);
        active = id;
        t = 0;
        try {
            prev = mc.options.getPerspective();
            mc.options.setPerspective(Perspective.THIRD_PERSON_FRONT);
        } catch (Throwable ignored) {}
        mc.setScreen(null);
    }

    public static void stop(MinecraftClient mc) {
        if (active == 0) return;
        active = 0;
        try { mc.options.sneakKey.setPressed(false); } catch (Throwable ignored) {}
        try { if (prev != null) mc.options.setPerspective(prev); } catch (Throwable ignored) {}
    }

    public static void tick(MinecraftClient mc) {
        if (active == 0 || mc.player == null) return;
        // hareket etmeye çalışırsan emote biter
        if (mc.options.forwardKey.isPressed() || mc.options.backKey.isPressed()
                || mc.options.leftKey.isPressed() || mc.options.rightKey.isPressed()) {
            stop(mc);
            return;
        }
        t++;
        if (t > LEN[active]) { stop(mc); return; }
        float yaw = mc.player.getYaw();
        double x = mc.player.getX(), y = mc.player.getY(), z = mc.player.getZ();
        switch (active) {
            case 1:
                if (t % 7 == 1) mc.player.swingHand(Hand.MAIN_HAND);
                break;
            case 2:
                mc.player.setYaw(yaw + 9f);
                mc.options.sneakKey.setPressed((t / 5) % 2 == 0);
                if (t % 10 == 0) mc.player.swingHand(Hand.MAIN_HAND);
                break;
            case 3:
                if (t % 14 == 1 && mc.player.isOnGround()) mc.player.jump();
                if (t % 7 == 1) mc.player.swingHand(Hand.MAIN_HAND);
                break;
            case 4:
                mc.player.setYaw(yaw + 24f);
                if (t % 6 == 1) mc.player.swingHand(Hand.MAIN_HAND);
                break;
            case 5:
                mc.player.setYaw(yaw + 14f);
                if (t % 16 == 1 && mc.player.isOnGround()) mc.player.jump();
                if (t % 5 == 1) mc.player.swingHand(Hand.MAIN_HAND);
                if (t % 3 == 0) mc.world.addParticle(ParticleTypes.HAPPY_VILLAGER, x, y + 1.0, z, 0, 0.05, 0);
                break;
            case 6:
                mc.options.sneakKey.setPressed((t / 8) % 2 == 0);
                if (t % 4 == 0) {
                    mc.world.addParticle(ParticleTypes.FIREWORK, x + (Math.random() - 0.5), y + 1.5 + Math.random(), z + (Math.random() - 0.5), 0, 0.1, 0);
                }
                if (t % 9 == 1) mc.player.swingHand(Hand.MAIN_HAND);
                break;
            default:
                break;
        }
    }
}
