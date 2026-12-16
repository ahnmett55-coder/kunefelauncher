package tr.kunefe.menu;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.text.Text;

/** Künefe ESC menüsü. */
public class KunefePauseScreen extends Screen {
    private int px, pw;

    public KunefePauseScreen() {
        super(Text.literal("Künefe Menü"));
    }

    private void add(int x, int y, int w, String label, net.minecraft.client.gui.widget.ButtonWidget.PressAction a, int style) {
        KUi.KButton b = new KUi.KButton(x, y, w, 20, Text.literal(label), a);
        if (style == 1) b.primary(); else if (style == 2) b.danger();
        this.addDrawableChild(b);
    }

    @Override
    protected void init() {
        pw = 220;
        int left = Math.max(10, this.width / 2 - 250);
        int x = left + 14, w = pw - 28;
        int y = this.height / 2 - 56;
        add(x, y, w, "Oyuna Dön", b -> this.client.setScreen(null), 1);
        add(x, y + 24, w, "Künefe Ayarları", b -> this.client.setScreen(new ModulesScreen(this, 0)), 0);
        add(x, y + 48, w, "Oyun Ayarları", b -> this.client.setScreen(new OptionsScreen(this, this.client.options)), 0);
        int hw = (w - 4) / 2;
        add(x, y + 72, hw, "Gelişmeler", b -> {
            try { this.client.setScreen(new net.minecraft.client.gui.screen.advancement.AdvancementsScreen(this.client.player.networkHandler.getAdvancementHandler())); } catch (Throwable ignored) {}
        }, 0);
        add(x + hw + 4, y + 72, hw, "İstatistikler", b -> {
            try { this.client.setScreen(new net.minecraft.client.gui.screen.StatsScreen(this, this.client.player.getStatHandler())); } catch (Throwable ignored) {}
        }, 0);
        add(x, y + 96, hw, "Arkadaşlar", b -> this.client.setScreen(new ModulesScreen(this, 4)), 0);
        add(x + hw + 4, y + 96, hw, "Kozmetikler", b -> this.client.setScreen(new ModulesScreen(this, 1)), 0);
        add(x, y + 120, hw, "Skin Mağazası", b -> this.client.setScreen(new SkinStoreScreen(this)), 0);
        add(x + hw + 4, y + 120, hw, "Emoteler", b -> this.client.setScreen(new ModulesScreen(this, 3)), 0);
        add(x, y + 154, w, "Bağlantıyı Kes", b -> {
            try {
                this.client.world.disconnect();
                this.client.disconnect();
                this.client.setScreen(new MultiplayerScreen(new TitleScreen()));
            } catch (Throwable ignored) {}
        }, 2);
        px = left;
    }

    @Override
    public boolean shouldPause() {
        return true;
    }

    @Override
    public void renderBackground(DrawContext ctx, int mx, int my, float d) {
        ctx.fill(0, 0, this.width, this.height, 0x99000000);
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float d) {
        int y0 = this.height / 2 - 100;
        int y1 = this.height / 2 + 100;
        ctx.fill(px, y0, px + pw, y1, 0xEE15110E);
        KUi.border(ctx, px, y0, pw, y1 - y0, KUi.LINE);
        ctx.fill(px, y0, px + pw, y0 + 2, KUi.ORANGE);
        ctx.getMatrices().push();
        ctx.getMatrices().scale(2f, 2f, 1f);
        ctx.drawCenteredTextWithShadow(this.textRenderer, Text.literal("KÜNEFE"), (px + pw / 2) / 2, (y0 + 10) / 2, KUi.GOLD);
        ctx.getMatrices().pop();
        ctx.drawCenteredTextWithShadow(this.textRenderer, Text.literal("C R A F T"), px + pw / 2, y0 + 30, KUi.ORANGE);
        // sağ panel: oyuncu
        int rx = px + pw + 14, rw = 200;
        ctx.fill(rx, y0, rx + rw, y1, 0xEE15110E);
        KUi.border(ctx, rx, y0, rw, y1 - y0, KUi.LINE);
        if (this.client != null && this.client.player != null) {
            ctx.drawTextWithShadow(this.textRenderer, Text.literal(this.client.player.getName().getString()), rx + 8, y0 + 8, KUi.TEXT);
            String cn = Cosmetics.NAMES[Math.max(0, Math.min(KunefeConfig.d.cosmetic, Cosmetics.NAMES.length - 1))];
            ctx.drawTextWithShadow(this.textRenderer, Text.literal("Kozmetik: " + cn), rx + 8, y0 + 20, KUi.MUTED);
            InventoryScreen.drawEntity(ctx, rx + 4, y0 + 32, rx + rw - 4, y1 - 8, 52, 0.0625f, mx, my, this.client.player);
        }
        super.render(ctx, mx, my, d);
    }
}
