package tr.kunefe.menu;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

/** Ücretsiz VIP: davet kodu = oyuncu adın. Kendi alan metin kutusuyla (ölçeklenir). */
public class InviteScreen extends KScreen {
    private final Screen parent;
    private final StringBuilder code = new StringBuilder();
    private volatile String info = "";
    private volatile int count = -1;

    public InviteScreen(Screen parent) {
        super("Ücretsiz VIP");
        this.parent = parent;
        dw = 460; dh = 215;
    }

    private String me() { return this.client != null && this.client.player != null ? this.client.player.getName().getString() : ""; }

    @Override
    protected void init() {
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
    protected void draw(DrawContext ctx, int mx, int my, float d) {
        int w = 460, x0 = (vw() - w) / 2, y0 = Math.max(2, (vh() - 205) / 2);
        KUi.panel(ctx, x0, y0, w, 205);
        ctx.drawTextWithShadow(this.textRenderer, Text.literal("ARKADAŞINI DAVET ET, ÜCRETSİZ VİP AL".replace("VİP", "VIP")), x0 + 14, y0 + 12, KUi.GOLD);
        ctx.drawTextWithShadow(this.textRenderer, Text.literal("Arkadaşın senin kodunu girerse sana 1 günlük VIP hediye!"), x0 + 14, y0 + 25, KUi.MUTED);
        ctx.drawTextWithShadow(this.textRenderer, Text.literal("SENİN DAVET KODUN (oyuncu adın)"), x0 + 14, y0 + 44, KUi.MUTED);
        ctx.fill(x0 + 14, y0 + 56, x0 + w - 14, y0 + 82, 0xFF1A1511);
        KUi.border(ctx, x0 + 14, y0 + 56, w - 28, 26, KUi.GOLD);
        ctx.drawCenteredTextWithShadow(this.textRenderer, Text.literal(me()), x0 + w / 2, y0 + 65, KUi.TEXT);
        KUi.btn(ctx, x0 + 14, y0 + 88, w - 28, 20, "KOPYALA", KUi.in(mx, my, x0 + 14, y0 + 88, w - 28, 20), 2);
        String st = count < 0 ? "Davet sayın yükleniyor..." : (count == 0 ? "Henüz kimse gelmedi. Kodunu paylaş!" : count + " arkadaşın geldi, ödülün tanımlandı.");
        ctx.drawTextWithShadow(this.textRenderer, Text.literal(st), x0 + 14, y0 + 114, KUi.MUTED);
        ctx.drawTextWithShadow(this.textRenderer, Text.literal("Sen davet edildiysen arkadaşının kodunu gir:"), x0 + 14, y0 + 132, KUi.TEXT);
        int fy = y0 + 144, fw = w - 28 - 100;
        ctx.fill(x0 + 14, fy, x0 + 14 + fw, fy + 20, 0xFF1A1511);
        KUi.border(ctx, x0 + 14, fy, fw, 20, KUi.ORANGE);
        boolean blink = (System.currentTimeMillis() / 500) % 2 == 0;
        String shown = code.length() == 0 ? "Arkadaşının davet kodu" : code + (blink ? "_" : "");
        ctx.drawTextWithShadow(this.textRenderer, Text.literal(shown), x0 + 20, fy + 6, code.length() == 0 ? KUi.MUTED : KUi.TEXT);
        KUi.btn(ctx, x0 + w - 14 - 92, fy, 92, 20, "Kodu Kullan", KUi.in(mx, my, x0 + w - 106, fy, 92, 20), 1);
        if (!info.isEmpty()) ctx.drawTextWithShadow(this.textRenderer, Text.literal(info), x0 + 14, y0 + 170, KUi.GREEN);
        KUi.btn(ctx, x0 + 14, y0 + 183, 60, 16, "Geri", KUi.in(mx, my, x0 + 14, y0 + 183, 60, 16), 0);
    }

    private void use() {
        final String c = code.toString().trim();
        if (c.isEmpty()) return;
        Cloud.async(() -> {
            try {
                JsonObject o = new JsonObject();
                o.addProperty("code", c);
                JsonObject r = JsonParser.parseString(Cloud.authPost("/invite", o)).getAsJsonObject();
                info = r.get("ok").getAsBoolean() ? "Kod kullanıldı! Davet edene 1 gün VIP tanımlandı." : "Hata: " + r.get("err").getAsString();
            } catch (Exception e) {
                info = "Oyunu KünefeLauncher ile açmalısın.";
            }
        });
    }

    @Override
    protected boolean click(int mx, int my, int b) {
        int w = 460, x0 = (vw() - w) / 2, y0 = Math.max(2, (vh() - 205) / 2);
        if (KUi.in(mx, my, x0 + 14, y0 + 88, w - 28, 20)) {
            this.client.keyboard.setClipboard(me());
            info = "Kopyalandı: " + me();
            return true;
        }
        if (KUi.in(mx, my, x0 + w - 106, y0 + 144, 92, 20)) { use(); return true; }
        if (KUi.in(mx, my, x0 + 14, y0 + 183, 60, 16)) { close(); return true; }
        return false;
    }

    @Override
    protected boolean typed(char c) {
        if (code.length() < 16 && (Character.isLetterOrDigit(c) || c == '_')) { code.append(c); return true; }
        return false;
    }

    @Override
    protected boolean key(int k, int mods) {
        if (k == GLFW.GLFW_KEY_BACKSPACE && code.length() > 0) { code.setLength(code.length() - 1); return true; }
        if (k == GLFW.GLFW_KEY_ENTER || k == GLFW.GLFW_KEY_KP_ENTER) { use(); return true; }
        if (k == GLFW.GLFW_KEY_V && (mods & GLFW.GLFW_MOD_CONTROL) != 0) {
            String cb = this.client.keyboard.getClipboard();
            for (char ch : cb.toCharArray()) if (code.length() < 16 && (Character.isLetterOrDigit(ch) || ch == '_')) code.append(ch);
            return true;
        }
        return false;
    }

    @Override
    public void close() { this.client.setScreen(parent); }
}
