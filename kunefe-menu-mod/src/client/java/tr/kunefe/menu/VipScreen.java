package tr.kunefe.menu;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import net.minecraft.util.Util;

import java.net.URI;

/** VIP / VIP+ / MVIP / KünefeVIP: ayrıcalıklar ve fiyatlar. Satın alma sitede yapılır. */
public class VipScreen extends Screen {
    private static final int[] COL = {0, 0xFF55AAFF, 0xFF55DDAA, 0xFFFFB347, 0xFFFF7A1A};
    private final Screen parent;
    private int sel = 1;
    private boolean three;

    public VipScreen(Screen parent) {
        super(Text.literal("VIP"));
        this.parent = parent;
    }

    private int pw() { return Math.min(this.width - 16, 520); }
    private int px() { return (this.width - pw()) / 2; }
    private int py() { return Math.max(4, this.height / 2 - 135); }

    private static int count(String kind, int max, int tier) {
        int n = 0;
        for (int i = 1; i <= max; i++) if (Cloud.premium(kind, i) && Cloud.needTier(kind, i) <= tier && Cloud.needTier(kind, i) > 0) n++;
        return n;
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float d) {
        ctx.fill(0, 0, this.width, this.height, 0xAA000000);
        int x0 = px(), y0 = py(), w = pw();
        KUi.panel(ctx, x0, y0, w, 270);
        ctx.drawTextWithShadow(this.textRenderer, Text.literal("VIP"), x0 + 14, y0 + 12, KUi.TEXT);
        ctx.drawTextWithShadow(this.textRenderer, Text.literal("Öne çık, kolay oyna, KünefeCraft'a destek ol"), x0 + 14, y0 + 24, KUi.MUTED);
        String mem = Cloud.tier > 0 ? "Üyeliğin: " + Cloud.TIER_NAMES[Cloud.tier] : "Üyelik yok";
        ctx.drawTextWithShadow(this.textRenderer, Text.literal(mem), x0 + w - 14 - this.textRenderer.getWidth(mem), y0 + 14, Cloud.tier > 0 ? KUi.GREEN : KUi.MUTED);
        // 4 seviye kartı
        int cw = (w - 28 - 24) / 4;
        for (int t = 1; t <= 4; t++) {
            int x = x0 + 14 + (t - 1) * (cw + 8), y = y0 + 42;
            boolean on = sel == t;
            KUi.card(ctx, x, y, cw, 52, KUi.in(mx, my, x, y, cw, 52));
            if (on) KUi.border(ctx, x, y, cw, 52, COL[t]);
            ctx.drawTextWithShadow(this.textRenderer, Text.literal(Cloud.TIER_NAMES[t]), x + 8, y + 8, COL[t]);
            ctx.drawTextWithShadow(this.textRenderer, Text.literal(Cloud.TIER_PRICE[t] + " ₺ / ay"), x + 8, y + 24, KUi.TEXT);
            if (Cloud.tier == t) ctx.drawTextWithShadow(this.textRenderer, Text.literal("Aktif"), x + 8, y + 37, KUi.GREEN);
        }
        // ayrıcalıklar
        int y = y0 + 104;
        ctx.drawTextWithShadow(this.textRenderer, Text.literal(Cloud.TIER_NAMES[sel] + " ayrıcalıkları"), x0 + 14, y, COL[sel]);
        String[] perks = {
                "✔ " + count("c", 40, sel) + " premium kozmetik (şapka, kanat)",
                "✔ " + count("e", 20, sel) + " premium emote",
                sel >= 2 ? "✔ İz efektleri (Alev, Kalp, Büyü, Kıvılcım)" : "✘ İz efektleri (VIP+ ve üstü)",
                sel >= 3 ? "✔ Her şeyi öncelikli kullan, özel rozet" : "✘ Özel rozet (MVIP ve üstü)",
                sel >= 4 ? "✔ Tüm kozmetik ve emotelerin tamamı" : "✘ Her şey açık (KünefeVIP)",
                "Sunucu içi ayrıcalıklar için kunefecraft.com.tr"};
        for (int i = 0; i < perks.length; i++) {
            ctx.drawTextWithShadow(this.textRenderer, Text.literal(perks[i]), x0 + 14, y + 14 + i * 12, perks[i].startsWith("✘") ? KUi.MUTED : (i == 5 ? KUi.MUTED : KUi.TEXT));
        }
        // süre seçimi
        int by = y0 + 196;
        int half = (w - 28 - 8) / 2;
        int p1 = Cloud.TIER_PRICE[sel], p3 = Cloud.price3(sel);
        KUi.card(ctx, x0 + 14, by, half, 24, KUi.in(mx, my, x0 + 14, by, half, 24));
        if (!three) KUi.border(ctx, x0 + 14, by, half, 24, COL[sel]);
        ctx.drawCenteredTextWithShadow(this.textRenderer, Text.literal("1 Ay • " + p1 + " ₺"), x0 + 14 + half / 2, by + 8, KUi.TEXT);
        KUi.card(ctx, x0 + 22 + half, by, half, 24, KUi.in(mx, my, x0 + 22 + half, by, half, 24));
        if (three) KUi.border(ctx, x0 + 22 + half, by, half, 24, COL[sel]);
        ctx.drawCenteredTextWithShadow(this.textRenderer, Text.literal("3 Ay • " + p3 + " ₺  (" + (p1 * 3 - p3) + " ₺ kazanç)"), x0 + 22 + half + half / 2, by + 8, KUi.GREEN);
        int total = three ? p3 : p1;
        KUi.btn(ctx, x0 + 14, by + 32, w - 28, 22, "SİTEDEN SATIN AL • " + total + " ₺", KUi.in(mx, my, x0 + 14, by + 32, w - 28, 22), 1);
        String nm = this.client.player != null ? this.client.player.getName().getString() : "oyuncu adın";
        ctx.drawCenteredTextWithShadow(this.textRenderer, Text.literal("kunefecraft.com.tr'de oyun adını '" + nm + "' yaz • Ödeme sonrası yetkili hesabına tanımlar"), x0 + w / 2, by + 60, KUi.MUTED);
        KUi.btn(ctx, x0 + w - 14 - 60, y0 + 244 - 2, 60, 18, "Geri", KUi.in(mx, my, x0 + w - 74, y0 + 242, 60, 18), 0);
        KUi.btn(ctx, x0 + 14, y0 + 242, 110, 18, "Ücretsiz VIP al", KUi.in(mx, my, x0 + 14, y0 + 242, 110, 18), 2);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int b) {
        int x0 = px(), y0 = py(), w = pw();
        int cw = (w - 28 - 24) / 4;
        for (int t = 1; t <= 4; t++) {
            if (KUi.in(mx, my, x0 + 14 + (t - 1) * (cw + 8), y0 + 42, cw, 52)) { sel = t; return true; }
        }
        int by = y0 + 196, half = (w - 28 - 8) / 2;
        if (KUi.in(mx, my, x0 + 14, by, half, 24)) { three = false; return true; }
        if (KUi.in(mx, my, x0 + 22 + half, by, half, 24)) { three = true; return true; }
        if (KUi.in(mx, my, x0 + 14, by + 32, w - 28, 22)) {
            try { Util.getOperatingSystem().open(URI.create("https://kunefecraft.com.tr")); } catch (Throwable ignored) {}
            return true;
        }
        if (KUi.in(mx, my, x0 + 14, y0 + 242, 110, 18)) { this.client.setScreen(new InviteScreen(this)); return true; }
        if (KUi.in(mx, my, x0 + w - 74, y0 + 242, 60, 18)) { close(); return true; }
        return super.mouseClicked(mx, my, b);
    }

    @Override
    public void close() { this.client.setScreen(parent); }
}
