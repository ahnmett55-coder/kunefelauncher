package tr.kunefe.menu;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.Text;

/** Künefe ESC menüsü: üstte oyuncu, büyük "Oyuna Dön", altında kart ızgarası. */
public class KunefePauseScreen extends Screen {
    private static final class Card {
        final String title, sub;
        final Item icon;
        final Runnable run;
        int x, y, w, h;
        Card(String t, String s, Item i, Runnable r) { title = t; sub = s; icon = i; run = r; }
    }

    private final java.util.List<Card> cards = new java.util.ArrayList<>();
    private int px, py, pw, ph;

    public KunefePauseScreen() {
        super(Text.literal("Künefe Menü"));
    }

    private void go(Screen s) { this.client.setScreen(s); }

    @Override
    protected void init() {
        cards.clear();
        MinecraftClient mc = this.client;
        cards.add(new Card("KOZMETİK", "Şapka, kanat ve efektler", Items.LEATHER_HELMET, () -> go(new ModulesScreen(this, 1))));
        cards.add(new Card("VIP", "Ayrıcalıklar ve fiyatlar", Items.GOLDEN_HELMET, () -> go(new VipScreen(this))));
        cards.add(new Card("SUNUCULAR", "Sunucular arasında geç", Items.COMPASS, () -> go(new ServersScreen(this))));
        cards.add(new Card("ARKADAŞLAR", KunefeJoin.friends().size() + " çevrimiçi", Items.PLAYER_HEAD, () -> go(new ModulesScreen(this, 4))));
        cards.add(new Card("AYARLAR", "Otomatik FPS ayarı", Items.COMPARATOR, () -> go(new QuickSettingsScreen(this))));
        cards.add(new Card("EMOTELER", "Dab, Floss, Siuuu ve fazlası", Items.MUSIC_DISC_CAT, () -> go(new ModulesScreen(this, 3))));
        cards.add(new Card("MODLAR", "Zoom, HUD, nişangah ve fazlası", Items.REDSTONE, () -> go(new ModulesScreen(this, 0))));
        cards.add(new Card("PAKETLER", "Doku paketlerini aç/kapat", Items.PAINTING, () -> {
            try {
                go(new net.minecraft.client.gui.screen.pack.PackScreen(mc.getResourcePackManager(), m -> {
                    mc.options.refreshResourcePacks(m);
                    mc.setScreen(this);
                }, mc.getResourcePackDir(), Text.literal("Paketler")));
            } catch (Throwable ignored) {}
        }));
        pw = Math.min(this.width - 20, 440);
        ph = 262;
        px = (this.width - pw) / 2;
        py = Math.max(6, (this.height - ph) / 2);
        int gx = px + 14, gw = pw - 28;
        int cw = (gw - 16) / 3, ch = 46;
        int y0 = py + 82;
        for (int i = 0; i < 6; i++) {
            Card c = cards.get(i);
            c.x = gx + (i % 3) * (cw + 8);
            c.y = y0 + (i / 3) * (ch + 8);
            c.w = cw; c.h = ch;
        }
        for (int i = 6; i < 8; i++) {
            Card c = cards.get(i);
            c.w = (gw - 8) / 2;
            c.x = gx + (i - 6) * (c.w + 8);
            c.y = y0 + 2 * (ch + 8);
            c.h = 36;
        }
    }

    @Override
    public boolean shouldPause() {
        return true;
    }

    @Override
    public void renderBackground(DrawContext ctx, int mx, int my, float d) {
        ctx.fill(0, 0, this.width, this.height, 0xAA000000);
    }

    private int bottomY() { return py + ph - 30; }

    @Override
    public void render(DrawContext ctx, int mx, int my, float d) {
        renderBackground(ctx, mx, my, d);
        KUi.panel(ctx, px, py, pw, ph);
        MinecraftClient mc = this.client;
        // başlık: oyuncu
        String name = mc.player != null ? mc.player.getName().getString() : "Oyuncu";
        try {
            if (mc.player != null) net.minecraft.client.gui.PlayerSkinDrawer.draw(ctx, mc.player.getSkinTextures(), px + 14, py + 12, 28);
        } catch (Throwable ignored) {}
        ctx.drawTextWithShadow(this.textRenderer, Text.literal(name), px + 50, py + 15, KUi.TEXT);
        String sv = mc.getCurrentServerEntry() != null ? mc.getCurrentServerEntry().address : "Tek oyunculu";
        int tier = Cloud.tier;
        ctx.drawTextWithShadow(this.textRenderer, Text.literal("● " + sv + (tier > 0 ? "  •  " + Cloud.TIER_NAMES[tier] : "")), px + 50, py + 28, KUi.GREEN);
        KUi.tex(ctx, KUi.LOGO, px + pw - 14 - 30, py + 8, 30, 512);
        // büyük düğmeler
        int by = py + 48, gx = px + 14, gw = pw - 28;
        int bw1 = gw * 62 / 100, bw2 = gw - bw1 - 8;
        KUi.btn(ctx, gx, by, bw1, 26, "▶  OYUNA DÖN", KUi.in(mx, my, gx, by, bw1, 26), 1);
        KUi.btn(ctx, gx + bw1 + 8, by, bw2, 26, "★ ÜCRETSİZ VIP", KUi.in(mx, my, gx + bw1 + 8, by, bw2, 26), 2);
        for (Card c : cards) {
            boolean hov = KUi.in(mx, my, c.x, c.y, c.w, c.h);
            KUi.card(ctx, c.x, c.y, c.w, c.h, hov);
            ctx.drawItem(new ItemStack(c.icon), c.x + 8, c.y + (c.h - 16) / 2);
            ctx.drawTextWithShadow(this.textRenderer, Text.literal(c.title), c.x + 30, c.y + c.h / 2 - 9, KUi.TEXT);
            String sub = c.sub;
            int mw = c.w - 36;
            if (this.textRenderer.getWidth(sub) > mw) sub = this.textRenderer.trimToWidth(sub, mw - 6) + "..";
            ctx.drawTextWithShadow(this.textRenderer, Text.literal(sub), c.x + 30, c.y + c.h / 2 + 2, KUi.MUTED);
        }
        int y = bottomY();
        ctx.fill(px + 14, y - 8, px + pw - 14, y - 7, KUi.LINE);
        int x = px + 14;
        int[] ws = {86, 96, 70};
        String[] ls = {"Lobiye Dön", "Oyun Ayarları", "Gelişmeler"};
        for (int i = 0; i < 3; i++) {
            KUi.btn(ctx, x, y, ws[i], 20, ls[i], KUi.in(mx, my, x, y, ws[i], 20), 0);
            x += ws[i] + 6;
        }
        KUi.btn(ctx, px + pw - 14 - 90, y, 90, 20, "Bağlantıyı Kes", KUi.in(mx, my, px + pw - 14 - 90, y, 90, 20), 3);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (button != 0) return super.mouseClicked(mx, my, button);
        int by = py + 48, gx = px + 14, gw = pw - 28;
        int bw1 = gw * 62 / 100, bw2 = gw - bw1 - 8;
        if (KUi.in(mx, my, gx, by, bw1, 26)) { this.client.setScreen(null); return true; }
        if (KUi.in(mx, my, gx + bw1 + 8, by, bw2, 26)) { go(new InviteScreen(this)); return true; }
        for (Card c : cards) {
            if (KUi.in(mx, my, c.x, c.y, c.w, c.h)) { c.run.run(); return true; }
        }
        int y = bottomY();
        int x = px + 14;
        int[] ws = {86, 96, 70};
        for (int i = 0; i < 3; i++) {
            if (KUi.in(mx, my, x, y, ws[i], 20)) {
                if (i == 0) KunefeJoin.connect(this.client, "87.232.127.49:25567");
                else if (i == 1) go(new OptionsScreen(this, this.client.options));
                else {
                    try { go(new net.minecraft.client.gui.screen.advancement.AdvancementsScreen(this.client.player.networkHandler.getAdvancementHandler())); } catch (Throwable ignored) {}
                }
                return true;
            }
            x += ws[i] + 6;
        }
        if (KUi.in(mx, my, px + pw - 14 - 90, y, 90, 20)) {
            try {
                this.client.world.disconnect();
                this.client.disconnect();
                this.client.setScreen(new MultiplayerScreen(new TitleScreen()));
            } catch (Throwable ignored) {}
            return true;
        }
        return super.mouseClicked(mx, my, button);
    }
}
