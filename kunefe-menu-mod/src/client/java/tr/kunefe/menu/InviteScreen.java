package tr.kunefe.menu;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

/** Ücretsiz VIP: arkadaşını davet et. Davet kodu = oyuncu adın. */
public class InviteScreen extends Screen {
    private final Screen parent;
    private TextFieldWidget field;
    private volatile String info = "";
    private volatile int count = -1;

    public InviteScreen(Screen parent) {
        super(Text.literal("Ücretsiz VIP"));
        this.parent = parent;
    }

    private int pw() { return Math.min(this.width - 16, 460); }
    private int px() { return (this.width - pw()) / 2; }
    private int py() { return this.height / 2 - 95; }
    private String me() { return this.client.player != null ? this.client.player.getName().getString() : ""; }

    @Override
    protected void init() {
        field = new TextFieldWidget(this.textRenderer, px() + 14, py() + 134, pw() - 28 - 100, 20, Text.literal("Davet kodu"));
        field.setMaxLength(16);
        field.setPlaceholder(Text.literal("Arkadaşının davet kodu"));
        this.addDrawableChild(field);
        Cloud.async(() -> {
            try {
                String r = Cloud.authPost("/invites", new JsonObject());
                count = JsonParser.parseString(r).getAsJsonObject().get("count").getAsInt();
            } catch (Exception e) {
                info = "Davet bilgisi için oyunu KünefeLauncher ile aç.";
            }
        });
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float d) {
        ctx.fill(0, 0, this.width, this.height, 0xAA000000);
        int x0 = px(), y0 = py(), w = pw();
        KUi.panel(ctx, x0, y0, w, 190);
        ctx.drawTextWithShadow(this.textRenderer, Text.literal("ARKADAŞINI DAVET ET, ÜCRETSİZ VIP AL"), x0 + 14, y0 + 12, KUi.GOLD);
        ctx.drawTextWithShadow(this.textRenderer, Text.literal("Arkadaşın senin kodunu girerse sana 1 günlük VIP hediye!"), x0 + 14, y0 + 26, KUi.MUTED);
        ctx.drawTextWithShadow(this.textRenderer, Text.literal("SENİN DAVET KODUN"), x0 + 14, y0 + 46, KUi.MUTED);
        ctx.fill(x0 + 14, y0 + 58, x0 + w - 14, y0 + 82, 0xFF1A1511);
        KUi.border(ctx, x0 + 14, y0 + 58, w - 28, 24, KUi.GOLD);
        ctx.drawCenteredTextWithShadow(this.textRenderer, Text.literal(me()), x0 + w / 2, y0 + 66, KUi.TEXT);
        KUi.btn(ctx, x0 + 14, y0 + 90, w - 28, 20, "KOPYALA", KUi.in(mx, my, x0 + 14, y0 + 90, w - 28, 20), 2);
        String st = count < 0 ? "Davet sayın yükleniyor..." : (count == 0 ? "Henüz kimse gelmedi. Kodunu paylaş!" : count + " arkadaşın geldi, ödülün tanımlandı.");
        ctx.drawTextWithShadow(this.textRenderer, Text.literal(st), x0 + 14, y0 + 116, KUi.MUTED);
        ctx.drawTextWithShadow(this.textRenderer, Text.literal("Sen davet edildiysen kodu buraya gir:"), x0 + 14, y0 + 124 - 0, KUi.TEXT);
        KUi.btn(ctx, x0 + w - 14 - 92, y0 + 134, 92, 20, "Kodu Kullan", KUi.in(mx, my, x0 + w - 106, y0 + 134, 92, 20), 1);
        if (!info.isEmpty()) ctx.drawTextWithShadow(this.textRenderer, Text.literal(info), x0 + 14, y0 + 160, KUi.GREEN);
        KUi.btn(ctx, x0 + 14, y0 + 166, 60, 18, "Geri", KUi.in(mx, my, x0 + 14, y0 + 166, 60, 18), 0);
        super.render(ctx, mx, my, d);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int b) {
        int x0 = px(), y0 = py(), w = pw();
        if (KUi.in(mx, my, x0 + 14, y0 + 90, w - 28, 20)) {
            this.client.keyboard.setClipboard(me());
            info = "Kopyalandı: " + me();
            return true;
        }
        if (KUi.in(mx, my, x0 + w - 106, y0 + 134, 92, 20)) {
            final String code = field.getText().trim();
            if (code.isEmpty()) return true;
            Cloud.async(() -> {
                try {
                    JsonObject o = new JsonObject();
                    o.addProperty("code", code);
                    JsonObject r = JsonParser.parseString(Cloud.authPost("/invite", o)).getAsJsonObject();
                    info = r.get("ok").getAsBoolean() ? "Kod kullanıldı! Davet edene 1 gün VIP tanımlandı." : "Hata: " + r.get("err").getAsString();
                } catch (Exception e) {
                    info = "Oyunu KünefeLauncher ile açmalısın.";
                }
            });
            return true;
        }
        if (KUi.in(mx, my, x0 + 14, y0 + 166, 60, 18)) { close(); return true; }
        return super.mouseClicked(mx, my, b);
    }

    @Override
    public void close() { this.client.setScreen(parent); }
}
