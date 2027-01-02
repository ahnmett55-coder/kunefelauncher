package tr.kunefe.menu;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.Perspective;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Hand;

/** Künefe emoteleri: gerçek hareketlerden oluşur, bu yüzden mod olmayan oyuncular da görür. */
public final class Emotes {
    public static final String[] NAMES = {"", "Selam", "Dab", "Floss", "Griddy", "Siuuu", "Skibidi", "Moonwalk",
            "Sigma", "Dramatik Bakış", "Orange Justice", "Sus", "Havai Fişek"};
    public static final String[] DESC = {"", "El sallar", "Meşhur dab hareketi", "Floss dansı", "Griddy: zıpla ve salla",
            "Ronaldo: zıpla, dön, SIUUU", "Skibidi kafa sallama", "Geri geri kayar (Michael Jackson)",
            "Sigma duruşu: çömel ve bak", "Dramatik sincap bakışı", "Fortnite: Orange Justice",
            "Among Us: şüpheli (sus)", "Havai fişek yağdırır"};
    private static final int[] LEN = {0, 60, 50, 90, 80, 70, 90, 100, 80, 70, 100, 90, 80};
    private static float yaw0, pitch0;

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
        yaw0 = mc.player.getYaw();
        pitch0 = mc.player.getPitch();
        try {
            prev = mc.options.getPerspective();
            mc.options.setPerspective(Perspective.THIRD_PERSON_FRONT);
        } catch (Throwable ignored) {}
        mc.setScreen(null);
    }

    public static void stop(MinecraftClient mc) {
        if (active == 0) return;
        active = 0;
        try { if (mc.player != null) { mc.player.setPitch(pitch0); } } catch (Throwable ignored) {}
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
        boolean odd = (t / 3) % 2 == 0;
        switch (active) {
            case 1:
                if (t % 7 == 1) mc.player.swingHand(Hand.MAIN_HAND);
                break;
            case 2: // dab
                mc.player.setPitch(55f);
                mc.player.setYaw(yaw0 + 35f);
                mc.options.sneakKey.setPressed(t > 6);
                if (t == 6 || t == 7) mc.player.swingHand(Hand.MAIN_HAND);
                break;
            case 3: // floss
                mc.player.setYaw(yaw0 + (odd ? 28f : -28f));
                mc.options.sneakKey.setPressed((t / 6) % 2 == 0);
                if (t % 3 == 0) mc.player.swingHand(Hand.MAIN_HAND);
                break;
            case 4: // griddy
                mc.player.setYaw(yaw0 + ((t / 4) % 2 == 0 ? 22f : -22f));
                if (t % 10 == 1 && mc.player.isOnGround()) mc.player.jump();
                if (t % 4 == 0) mc.player.swingHand(Hand.MAIN_HAND);
                break;
            case 5: // siuuu
                if (t == 4 && mc.player.isOnGround()) mc.player.jump();
                if (t > 4 && t < 20) mc.player.setYaw(yaw0 + (t - 4) * 11.25f);
                if (t == 20) mc.player.playSound(SoundEvents.ENTITY_PLAYER_LEVELUP, 1.0f, 0.8f);
                if (t == 20) mc.world.addParticleClient(ParticleTypes.FIREWORK, x, y + 1.0, z, 0, 0.2, 0);
                if (t > 22) { mc.options.sneakKey.setPressed(t % 20 < 12); }
                if (t > 20 && t % 6 == 0) mc.player.swingHand(Hand.MAIN_HAND);
                break;
            case 6: // skibidi
                mc.player.setPitch(pitch0 + (odd ? 38f : -22f));
                mc.player.setYaw(yaw0 + (odd ? 10f : -10f));
                if (t % 6 == 0) mc.world.addParticleClient(ParticleTypes.NOTE, x, y + 2.2, z, (t % 24) / 24.0, 0, 0);
                if (t % 9 == 1) mc.player.swingHand(Hand.MAIN_HAND);
                break;
            case 7: { // moonwalk
                double r = Math.toRadians(yaw0);
                mc.player.setYaw(yaw0);
                mc.player.setVelocity(Math.sin(r) * 0.07, mc.player.getVelocity().y, -Math.cos(r) * 0.07);
                if (t % 20 == 0) mc.player.swingHand(Hand.MAIN_HAND);
                break;
            }
            case 8: // sigma
                mc.options.sneakKey.setPressed(true);
                mc.player.setYaw(yaw0);
                mc.player.setPitch(t < 40 ? 12f : -8f);
                if (t == 40) mc.world.addParticleClient(ParticleTypes.SMOKE, x, y + 1.0, z, 0, 0.02, 0);
                if (t % 15 == 0) mc.world.addParticleClient(ParticleTypes.CRIT, x, y + 1.6, z, 0, 0.1, 0);
                break;
            case 9: // dramatik bakış
                if (t == 8) mc.player.playSound(SoundEvents.ENTITY_WARDEN_HEARTBEAT, 1.5f, 0.7f);
                if (t < 12) mc.player.setYaw(yaw0);
                else if (t < 40) mc.player.setYaw(yaw0 + 50f);
                else if (t < 44) mc.player.setYaw(yaw0 + 50f + (t - 40) * 32f);
                else mc.player.setYaw(yaw0 + 178f);
                if (t == 44) mc.player.playSound(SoundEvents.ENTITY_WARDEN_HEARTBEAT, 1.5f, 1.0f);
                if (t == 60) mc.player.playSound(SoundEvents.ENTITY_GHAST_HURT, 0.6f, 0.5f);
                break;
            case 10: // orange justice
                mc.player.setYaw(yaw0 + ((t / 3) % 2 == 0 ? 35f : -35f));
                mc.options.sneakKey.setPressed((t / 2) % 2 == 0);
                if (t % 3 == 0) mc.player.swingHand(Hand.MAIN_HAND);
                if (t % 12 == 0) mc.world.addParticleClient(ParticleTypes.FLAME, x, y + 0.2, z, 0, 0.05, 0);
                break;
            case 11: // sus
                if (t < 25) mc.player.setYaw(yaw0 + 65f);
                else if (t < 50) mc.player.setYaw(yaw0 - 65f);
                else mc.player.setYaw(yaw0 + 65f);
                mc.options.sneakKey.setPressed(t > 55 && (t / 2) % 2 == 0);
                if (t == 25 || t == 50) mc.player.playSound(SoundEvents.ENTITY_VILLAGER_NO, 1.0f, 0.6f);
                if (t > 55 && t % 4 == 0) mc.world.addParticleClient(ParticleTypes.CRIT, x, y + 1.0, z, 0, 0.1, 0);
                break;
            case 12: // havai fişek
                mc.options.sneakKey.setPressed((t / 8) % 2 == 0);
                if (t % 4 == 0) {
                    mc.world.addParticleClient(ParticleTypes.FIREWORK, x + (Math.random() - 0.5), y + 1.5 + Math.random(), z + (Math.random() - 0.5), 0, 0.1, 0);
                }
                if (t % 9 == 1) mc.player.swingHand(Hand.MAIN_HAND);
                break;
            default:
                break;
        }
    }
}
