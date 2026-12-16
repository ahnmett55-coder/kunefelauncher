package tr.kunefe.menu;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.CloudRenderMode;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.option.GraphicsMode;
import net.minecraft.client.option.SimpleOption;

/** FPS optimizasyonu: tek tuşla hafif ayarlar. */
public final class Perf {
    private Perf() {}

    public static boolean fast(MinecraftClient mc) {
        try { return ((Enum<?>) mc.options.getParticles().getValue()).ordinal() == 2; } catch (Throwable t) { return false; }
    }

    public static void apply(MinecraftClient mc, boolean on) {
        GameOptions o = mc.options;
        try {
            @SuppressWarnings({"rawtypes", "unchecked"})
            SimpleOption raw = o.getParticles();
            Object[] vs = ((Enum<?>) raw.getValue()).getDeclaringClass().getEnumConstants();
            raw.setValue(vs[on ? 2 : 0]);
        } catch (Throwable ignored) {}
        try { o.getCloudRenderMode().setValue(on ? CloudRenderMode.OFF : CloudRenderMode.FANCY); } catch (Throwable ignored) {}
        try { o.getEntityShadows().setValue(!on); } catch (Throwable ignored) {}
        try { o.getEntityDistanceScaling().setValue(on ? 0.75 : 1.0); } catch (Throwable ignored) {}
        try { o.getBiomeBlendRadius().setValue(on ? 1 : 2); } catch (Throwable ignored) {}
        try { o.getGraphicsMode().setValue(on ? GraphicsMode.FAST : GraphicsMode.FANCY); } catch (Throwable ignored) {}
        try { o.getSimulationDistance().setValue(on ? 6 : 10); } catch (Throwable ignored) {}
        try { o.write(); } catch (Throwable ignored) {}
    }

    public static boolean clouds(MinecraftClient mc) {
        try { return mc.options.getCloudRenderMode().getValue() != CloudRenderMode.OFF; } catch (Throwable t) { return true; }
    }

    public static void setClouds(MinecraftClient mc, boolean v) {
        try { mc.options.getCloudRenderMode().setValue(v ? CloudRenderMode.FANCY : CloudRenderMode.OFF); mc.options.write(); } catch (Throwable ignored) {}
    }

    public static boolean shadows(MinecraftClient mc) {
        try { return mc.options.getEntityShadows().getValue(); } catch (Throwable t) { return true; }
    }

    public static void setShadows(MinecraftClient mc, boolean v) {
        try { mc.options.getEntityShadows().setValue(v); mc.options.write(); } catch (Throwable ignored) {}
    }
}
