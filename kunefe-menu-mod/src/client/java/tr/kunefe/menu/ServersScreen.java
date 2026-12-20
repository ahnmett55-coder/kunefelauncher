package tr.kunefe.menu;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

/** Sunucular: tek tıkla geçiş. */
public class ServersScreen extends KScreen {
    private static final String[][] SV = {
            {"KÜNEFECRAFT", "Ana sunucu: hayatta kal, ekonomini kur", "87.232.127.49:25565"},
            {"LOBİ (CRACKED)", "Arkadaşlarınla buluş, giriş /login ile", "87.232.127.49:25567"},
    };
    private final Screen parent;

    public ServersScreen(Screen parent) {
        super("Sunucular");
        dw = 420; dh = 170;
        this.parent = parent;
    }

    private int pw() { return Math.min(vw() - 20, 420); }
    private int px() { return (vw() - pw()) / 2; }
    private int py() { return vh() / 2 - 80; }

    @Override
    protected void draw(DrawContext ctx, int mx, int my, float d) {
        KUi.panel(ctx, px(), py(), pw(), 160);
        ctx.drawTextWithShadow(this.textRenderer, Text.literal("SUNUCULAR"), px() + 14, py() + 12, KUi.TEXT);
        ctx.drawTextWithShadow(this.textRenderer, Text.literal("Tek tıkla geç, hesabın aynı kalır"), px() + 14, py() + 24, KUi.MUTED);
        String cur = this.client.getCurrentServerEntry() != null ? this.client.getCurrentServerEntry().address : "";
        for (int i = 0; i < SV.length; i++) {
            int x = px() + 14, y = py() + 44 + i * 50, w = pw() - 28;
            boolean here = cur.equals(SV[i][2]);
            boolean hov = KUi.in(mx, my, x, y, w, 42);
            KUi.card(ctx, x, y, w, 42, hov);
            if (here) KUi.border(ctx, x, y, w, 42, 0xFF55AAFF);
            ctx.drawTextWithShadow(this.textRenderer, Text.literal(SV[i][0]), x + 10, y + 9, KUi.GOLD);
            ctx.drawTextWithShadow(this.textRenderer, Text.literal(SV[i][1]), x + 10, y + 24, KUi.MUTED);
            ctx.drawTextWithShadow(this.textRenderer, Text.literal(here ? "Buradasın" : "Geç"), x + w - 10 - this.textRenderer.getWidth(here ? "Buradasın" : "Geç"), y + 9, here ? 0xFF55AAFF : KUi.ORANGE);
        }
        KUi.btn(ctx, px() + 14, py() + 136 - 4, 60, 18, "Geri", KUi.in(mx, my, px() + 14, py() + 132, 60, 18), 0);
    }

    @Override
    protected boolean click(int mx, int my, int b) {
        for (int i = 0; i < SV.length; i++) {
            if (KUi.in(mx, my, px() + 14, py() + 44 + i * 50, pw() - 28, 42)) {
                this.client.setScreen(null);
                KunefeJoin.connect(this.client, SV[i][2]);
                return true;
            }
        }
        if (KUi.in(mx, my, px() + 14, py() + 132, 60, 18)) { close(); return true; }
        return false;
    }

    @Override
    public void close() { this.client.setScreen(parent); }
}
