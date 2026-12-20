package tr.kunefe.menu;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.text.Text;

/** Otomatik ayar: En Hızlı / Ortalama / Gerçekçi. */
public class QuickSettingsScreen extends Screen {
    private static final String[] NAME = {"EN HIZLI", "ORTALAMA", "GERÇEKÇİ"};
    private static final String[] SUB = {"Yüksek FPS", "İdeal FPS", "Düşük FPS"};
    private static final String[] DESC = {"En akıcı oyun. Yakını gösterir, gölge ve bulut yok.",
            "Akıcılık ve görüntü dengede. Çoğu cihaz için iyi.", "En güzel görüntü. Güçlü cihaz ister."};
    private static final int[] VIEW = {6, 10, 16};
    private final Screen parent;

    public QuickSettingsScreen(Screen parent) {
        super(Text.literal("Ayarlar"));
        this.parent = parent;
    }

    private void apply(int i) {
        MinecraftClient mc = this.client;
        try {
            Perf.apply(mc, i == 0);
            if (i == 1) { Perf.setClouds(mc, false); Perf.setShadows(mc, false); }
            mc.options.getViewDistance().setValue(VIEW[i]);
            mc.options.getMaxFps().setValue(i == 0 ? 260 : 144);
            mc.options.write();
        } catch (Throwable ignored) {}
    }

    private int pw() { return Math.min(this.width - 20, 460); }
    private int px() { return (this.width - pw()) / 2; }
    private int py() { return this.height / 2 - 100; }

    @Override
    public void render(DrawContext ctx, int mx, int my, float d) {
        ctx.fill(0, 0, this.width, this.height, 0xAA000000);
        KUi.panel(ctx, px(), py(), pw(), 200);
        ctx.drawTextWithShadow(this.textRenderer, Text.literal("AYARLAR"), px() + 14, py() + 12, KUi.TEXT);
        ctx.drawTextWithShadow(this.textRenderer, Text.literal("Birini seç, ayarlar senin için yapılır. Anında uygulanır."), px() + 14, py() + 24, KUi.MUTED);
        int fps = this.client.getCurrentFps();
        ctx.drawTextWithShadow(this.textRenderer, Text.literal("Şu anki FPS: " + fps), px() + 14, py() + 40, KUi.GREEN);
        int cw = (pw() - 28 - 16) / 3;
        int vd = this.client.options.getViewDistance().getValue();
        for (int i = 0; i < 3; i++) {
            int x = px() + 14 + i * (cw + 8), y = py() + 56;
            boolean hov = KUi.in(mx, my, x, y, cw, 90);
            KUi.card(ctx, x, y, cw, 90, hov);
            if (vd == VIEW[i]) KUi.border(ctx, x, y, cw, 90, 0xFF55AAFF);
            ctx.drawTextWithShadow(this.textRenderer, Text.literal(NAME[i]), x + 8, y + 8, KUi.TEXT);
            ctx.drawTextWithShadow(this.textRenderer, Text.literal(SUB[i]), x + 8, y + 20, 0xFF55AAFF);
            int ly = y + 36;
            for (net.minecraft.text.OrderedText ot : this.textRenderer.wrapLines(Text.literal(DESC[i]), cw - 16)) {
                ctx.drawTextWithShadow(this.textRenderer, ot, x + 8, ly, KUi.MUTED);
                ly += 10;
            }
            ctx.drawTextWithShadow(this.textRenderer, Text.literal("Görüş: " + VIEW[i] + " yığın"), x + 8, y + 76, KUi.GOLD);
        }
        int y2 = py() + 156;
        KUi.btn(ctx, px() + 14, y2, 70, 20, "Geri", KUi.in(mx, my, px() + 14, y2, 70, 20), 0);
        KUi.btn(ctx, px() + pw() - 14 - 130, y2, 130, 20, "Tüm Oyun Ayarları", KUi.in(mx, my, px() + pw() - 144, y2, 130, 20), 0);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int b) {
        int cw = (pw() - 28 - 16) / 3;
        for (int i = 0; i < 3; i++) {
            if (KUi.in(mx, my, px() + 14 + i * (cw + 8), py() + 56, cw, 90)) { apply(i); return true; }
        }
        int y2 = py() + 156;
        if (KUi.in(mx, my, px() + 14, y2, 70, 20)) { close(); return true; }
        if (KUi.in(mx, my, px() + pw() - 144, y2, 130, 20)) { this.client.setScreen(new OptionsScreen(this, this.client.options)); return true; }
        return super.mouseClicked(mx, my, b);
    }

    @Override
    public void close() { this.client.setScreen(parent); }
}
