package tr.kunefe.menu;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.Text;
import net.minecraft.util.Util;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Supplier;

/** Künefe merkezi: kenar menü + kartlı modül listesi. */
public class ModulesScreen extends Screen {
    private static final String[] TABS = {"Modüller", "Kozmetikler", "Performans", "Emoteler", "Arkadaşlar", "Efektler"};
    private static final int SIDE_W = 140;
    private static final int CARD_H = 36;

    private static final class Entry {
        final String title;
        final Supplier<String> desc;
        final Item icon;
        final BooleanSupplier get;
        final Consumer<Boolean> set;
        BooleanSupplier locked;
        boolean action;

        Entry locked(BooleanSupplier l) { this.locked = l; return this; }
        Entry action() { this.action = true; return this; }
        boolean isLocked() { return locked != null && locked.getAsBoolean(); }

        Entry(String title, Supplier<String> desc, Item icon, BooleanSupplier get, Consumer<Boolean> set) {
            this.title = title;
            this.desc = desc;
            this.icon = icon;
            this.get = get;
            this.set = set;
        }
    }

    private final Screen parent;
    private int tab;
    private int scroll;
    private final List<Entry> mods = new ArrayList<>();
    private final List<Entry> cos = new ArrayList<>();
    private final List<Entry> perf = new ArrayList<>();
    private final List<Entry> emo = new ArrayList<>();
    private final List<Entry> fx = new ArrayList<>();
    private int shopFilter; // 0 hepsi, 1 şapkalar, 2 kanat/sırt

    public ModulesScreen(Screen parent) {
        this(parent, 0);
    }

    public ModulesScreen(Screen parent, int tab) {
        super(Text.literal("Künefe Menü"));
        this.parent = parent;
        this.tab = tab;
        hud("Zırh Göstergesi", "Giydiğin zırhları gösterir", "armor", Items.IRON_CHESTPLATE);
        hud("Kalkan Durumu", "Kalkan aktif mi gösterir", "shield", Items.SHIELD);
        hud("Koordinatlar", "Konum bilgilerini gösterir", "coords", Items.COMPASS);
        hud("Eşya Sayacı", "Elindeki eşyadan envanterde kaç tane var", "itemcount", Items.CHEST);
        hud("FPS", "FPS değerini gösterir", "fps", Items.CLOCK);
        hud("Blok Bilgisi", "Baktığın bloğun/varlığın adı", "target", Items.GRASS_BLOCK);
        hud("Yaratık Canları", "Baktığın canlının canını gösterir", "mobhp", Items.GOLDEN_APPLE);
        hud("Özel Can Çubukları", "Can ve açlığını sayıyla gösterir", "hp", Items.APPLE);
        hud("Ping", "Sunucu gecikmesini gösterir", "ping", Items.REDSTONE);
        hud("Yön", "Baktığın yönü gösterir", "direction", Items.MAP);
        hud("Saat", "Sistem saatini gösterir", "clock", Items.CLOCK);
        hud("İksir Göstergesi", "Aktif iksir efektlerini gösterir", "potions", Items.POTION);
        hud("CPS", "Saniyedeki tıklamaları gösterir", "cps", Items.WOODEN_SWORD);
        hud("Kombo Sayacı", "Art arda vuruş sayısını gösterir", "combo", Items.IRON_SWORD);
        hud("Vuruş Menzili", "Hedefe olan mesafeyi gösterir", "reach", Items.ARROW);
        hud("Tuş Vuruşları", "WASD ve zıplama tuşlarını gösterir", "keys", Items.OAK_BUTTON);
        KunefeConfig.Data d = KunefeConfig.d;
        mods.add(new Entry("Tam Parlaklık", () -> "Sürekli gece görüşü", Items.SUNFLOWER, () -> d.fullbright, v -> d.fullbright = v));
        mods.add(new Entry("Nişangah", () -> "Özel nişangah (sol menüden ayarla)", Items.SPYGLASS, () -> d.crossOn, v -> d.crossOn = v));
        mods.add(new Entry("El Item Pozisyonu", () -> "Birinci şahıs eşya konumu ve boyutu", Items.DIAMOND_SWORD, () -> d.handOn, v -> d.handOn = v));
        mods.add(new Entry("Koşu Kilidi", () -> "İleri giderken otomatik koşar", Items.LEATHER_BOOTS, () -> d.sprintLock, v -> d.sprintLock = v));
        mods.add(new Entry("Yakınlaştırma", () -> "C tuşuna basılı tut", Items.ENDER_EYE, () -> d.zoom, v -> d.zoom = v));
        mods.add(new Entry("Vuruş Kutuları", () -> "Varlıkların hitboxlarını gösterir", Items.BARRIER, () -> d.hitboxes, v -> d.hitboxes = v));
        mods.add(new Entry("Zaman Değiştirici", () -> "Sadece sende: " + new String[]{"kapalı", "gündüz", "gün batımı", "gece"}[d.timeMode] + " (tıkla: değiştir)",
                Items.CLOCK, () -> d.timeMode != 0, v -> d.timeMode = (d.timeMode + 1) % 4));
        mods.add(new Entry("Hava Durumu Değiştirici", () -> "Yağmur ve fırtınayı sadece sende kapatır", Items.WATER_BUCKET, () -> d.clearWeather, v -> d.clearWeather = v));

        mods.add(new Entry("Kristal Ayarları: Patlama", () -> "Kristal patlama partikülleri (kapat: FPS artar)", Items.END_CRYSTAL, () -> d.noCrystalFx, v -> d.noCrystalFx = v));
        mods.add(new Entry("Kristal Ayarları: Duman", () -> "Kristal patlama dumanını gizler", Items.END_CRYSTAL, () -> d.noCrystalSmoke, v -> d.noCrystalSmoke = v));

        perf.add(new Entry("Akıllı Kozmetik FPS", () -> "FPS düşünce model kozmetiklerin çizimini sınırlar", Items.REPEATER, () -> d.cosmeticSmart, v -> d.cosmeticSmart = v));
        for (int i = 1; i < Emotes.NAMES.length; i++) {
            final int idx = i;
            emo.add(new Entry(Emotes.NAMES[i], () -> Cloud.owns("e", idx) ? Emotes.DESC[idx] : "Kilitli • " + Cloud.TIER_NAMES[Math.max(1, Cloud.needTier("e", idx))] + " • " + Cloud.price("e", idx) + " Site Kredisi",
                    Items.MUSIC_DISC_CAT, () -> false, v -> Emotes.play(MinecraftClient.getInstance(), idx)).locked(() -> !Cloud.owns("e", idx)).action());
        }
        for (int i = 1; i < Effects.TRAIL.length; i++) {
            final int idx = i;
            fx.add(new Entry("İz: " + Effects.TRAIL[i], () -> Cloud.tier >= 2 ? "Yürürken arkanda iz bırakır (sadece sende görünür)" : "Kilitli • VIP+ ve üstü",
                    Items.BLAZE_POWDER, () -> d.trail == idx, v -> d.trail = v ? idx : 0).locked(() -> Cloud.tier < 2));
        }
        MinecraftClient mc = MinecraftClient.getInstance();
        perf.add(new Entry("FPS Modu", () -> "Parçacık, bulut, gölge ve mesafeyi hafifletir", Items.LIGHTNING_ROD,
                () -> Perf.fast(mc), v -> Perf.apply(mc, v)));
        perf.add(new Entry("Bulutlar", () -> "Kapalıyken FPS artar", Items.WHITE_WOOL, () -> Perf.clouds(mc), v -> Perf.setClouds(mc, v)));
        perf.add(new Entry("Varlık Gölgeleri", () -> "Kapalıyken FPS artar", Items.BLACK_CARPET, () -> Perf.shadows(mc), v -> Perf.setShadows(mc, v)));
    }

    private void hud(String title, String desc, String id, Item icon) {
        mods.add(new Entry(title, () -> desc, icon, () -> HudConfig.MODS.get(id).on, v -> {
            HudConfig.MODS.get(id).on = v;
            HudConfig.save();
        }));
    }

    private List<Entry> list() {
        return tab == 0 ? mods : tab == 1 ? cos : tab == 3 ? emo : tab == 5 ? fx : perf;
    }

    @Override
    protected void init() {
        int nb = TABS.length + 5;
        int step = Math.max(14, Math.min(22, (this.height - 44 - 34 - 10) / nb));
        int bh = step - 2;
        int y = 40;
        for (int i = 0; i < TABS.length; i++) {
            final int ti = i;
            String label = TABS[i];
            if (i == 0) {
                int on = 0;
                for (Entry e : mods) if (e.get.getAsBoolean()) on++;
                label += "  " + on + "/" + mods.size();
            }
            KUi.KButton b = new KUi.KButton(10, y, SIDE_W - 20, bh, Text.literal(label), bt -> { tab = ti; scroll = 0; this.clearAndInit(); });
            b.selected = (tab == i);
            this.addDrawableChild(b);
            y += step;
        }
        y += 4;
        this.addDrawableChild(new KUi.KButton(10, y, SIDE_W - 20, bh, Text.literal("Nişangah"), b -> this.client.setScreen(new CrosshairScreen(this))));
        this.addDrawableChild(new KUi.KButton(10, y + step, SIDE_W - 20, bh, Text.literal("El Pozisyonu"), b -> this.client.setScreen(new HandScreen(this))));
        this.addDrawableChild(new KUi.KButton(10, y + 2 * step, SIDE_W - 20, bh, Text.literal("HUD Düzeni"), b -> this.client.setScreen(new HudEditorScreen(this))));
        this.addDrawableChild(new KUi.KButton(10, y + 3 * step, SIDE_W - 20, bh, Text.literal("Skin Mağazası"), b -> this.client.setScreen(new SkinStoreScreen(this))));
        this.addDrawableChild(new KUi.KButton(10, y + 4 * step, SIDE_W - 20, bh, Text.literal("KP Kozmetikleri"), b -> this.client.setScreen(new CosmeticsScreen(this))));
        this.addDrawableChild(new KUi.KButton(10, this.height - 22, SIDE_W - 20, 18, Text.literal("Geri"), b -> this.close()).primary());
    }

    private int colW() {
        return (this.width - SIDE_W - 16 * 3) / 2;
    }

    private int contentX() {
        return SIDE_W + 16;
    }

    private int viewTop() {
        return 40;
    }

    private int viewBottom() {
        return this.height - 10;
    }

    private static final int SHOP_H = 128;
    private static final net.minecraft.util.Identifier[] ICONS = new net.minecraft.util.Identifier[32];
    static {
        for (int i = 1; i < ICONS.length; i++) ICONS[i] = net.minecraft.util.Identifier.of("kunefemenu", "textures/icon/c" + i + ".png");
    }

    private int shopCols() {
        return 3;
    }

    private int shopW() {
        return (this.width - contentX() - 16 - 2 * 8) / 3;
    }

    private java.util.List<Integer> shopIds() {
        java.util.List<Integer> l = new ArrayList<>();
        for (int i = 1; i < Cosmetics.NAMES.length; i++) {
            Cosmetics.Spec sp = Cosmetics.spec(i);
            if (shopFilter == 1 && (sp == null || !sp.head)) continue;
            if (shopFilter == 2 && (sp == null || sp.head)) continue;
            l.add(i);
        }
        return l;
    }

    private int contentHeight() {
        if (tab == 4) return KunefeJoin.friends().size() * (CARD_H + 6);
        if (tab == 1) return ((shopIds().size() + 2) / 3) * (SHOP_H + 8) + 26;
        return ((list().size() + 1) / 2) * (CARD_H + 6);
    }

    private void renderShop(DrawContext ctx, int mx, int my) {
        MinecraftClient mc = MinecraftClient.getInstance();
        int cw = shopW();
        String[] fl = {"Hepsi", "Şapkalar", "Kanat ve Sırt"};
        for (int f = 0; f < 3; f++) {
            int fx0 = contentX() + f * 92, fy0 = viewTop() + 2 - scroll;
            KUi.btn(ctx, fx0, fy0, 88, 16, fl[f], KUi.in(mx, my, fx0, fy0, 88, 16), shopFilter == f ? 1 : 0);
        }
        java.util.List<Integer> ids = shopIds();
        for (int k = 0; k < ids.size(); k++) {
            int i = ids.get(k);
            int x = contentX() + (k % 3) * (cw + 8);
            int y = viewTop() + 26 + (k / 3) * (SHOP_H + 8) - scroll;
            if (y + SHOP_H < viewTop() || y > viewBottom()) continue;
            boolean hov = mx >= x && mx < x + cw && my >= y && my < y + SHOP_H && my >= viewTop();
            KUi.card(ctx, x, y, cw, SHOP_H, hov);
            try {
                int is = Math.min(cw - 16, SHOP_H - 52);
                ctx.getMatrices().pushMatrix();
                ctx.getMatrices().translate((float)(x + (cw - is) / 2f), (float)(y + 6));
                float sc = is / 128f;
                ctx.getMatrices().scale((float)(sc), (float)(sc));
                ctx.drawTexture(net.minecraft.client.gl.RenderPipelines.GUI_TEXTURED, ICONS[i], 0, 0, 0f, 0f, 128, 128, 128, 128);
                ctx.getMatrices().popMatrix();
            } catch (Throwable ignored) {
            }
            boolean owned = Cloud.owns("c", i);
            boolean on = KunefeConfig.d.cosmetic == i && owned;
            ctx.drawTextWithShadow(this.textRenderer, Text.literal(Cosmetics.NAMES[i]), x + 8, y + SHOP_H - 34, KUi.TEXT);
            String st = !owned ? Cloud.TIER_NAMES[Math.max(1, Cloud.needTier("c", i))] + " • " + Cloud.price("c", i) + " Site Kredisi" : (on ? "Takılı" : (Cosmetics.free(i) ? "Ücretsiz • Tıkla: tak" : "Sahipsin • Tıkla: tak"));
            ctx.drawTextWithShadow(this.textRenderer, Text.literal(st), x + 8, y + SHOP_H - 20, !owned ? KUi.ORANGE : (on ? KUi.GREEN : KUi.GOLD));
        }
    }

    private int totalRows() {
        return 0;
    }

    private int cardX(int i) {
        return contentX() + (i % 2) * (colW() + 16);
    }

    private int cardY(int i) {
        return viewTop() + (i / 2) * (CARD_H + 6) - scroll;
    }

    @Override
    public void renderBackground(DrawContext ctx, int mx, int my, float d) {
        KUi.bg(ctx, this.width, this.height);
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float d) {
        renderBackground(ctx, mx, my, d);
        ctx.fill(0, 0, SIDE_W, this.height, KUi.SIDE);
        ctx.fill(SIDE_W - 1, 0, SIDE_W, this.height, KUi.LINE);
        ctx.drawTextWithShadow(this.textRenderer, Text.literal("KÜNEFECRAFT"), 12, 14, KUi.GOLD);
        ctx.drawTextWithShadow(this.textRenderer, Text.literal("v2.2"), 12, 26, KUi.MUTED);
        ctx.drawTextWithShadow(this.textRenderer, Text.literal(TABS[tab]), contentX(), 16, KUi.TEXT);
        ctx.fill(contentX(), 30, this.width - 16, 31, KUi.LINE);
        if (tab == 1 || tab == 3) {
            String bt = "Siteden Satın Al: kunefecraft.com.tr";
            int bw = this.textRenderer.getWidth(bt) + 12;
            int bx = this.width - 16 - bw;
            boolean hv = mx >= bx && mx < bx + bw && my >= 10 && my < 26;
            ctx.fill(bx, 10, bx + bw, 26, hv ? 0xFFFF9140 : KUi.ORANGE);
            ctx.drawTextWithShadow(this.textRenderer, Text.literal(bt), bx + 6, 14, 0xFFFFFFFF);
        }

        ctx.enableScissor(contentX(), viewTop(), this.width - 8, viewBottom());
        if (tab == 4) renderFriends(ctx, mx, my);
        else if (tab == 1) renderShop(ctx, mx, my);
        else {
            List<Entry> l = list();
            for (int i = 0; i < l.size(); i++) {
                int x = cardX(i), y = cardY(i);
                if (y + CARD_H < viewTop() || y > viewBottom()) continue;
                Entry e = l.get(i);
                boolean hov = mx >= x && mx < x + colW() && my >= y && my < y + CARD_H && my >= viewTop();
                KUi.card(ctx, x, y, colW(), CARD_H, hov);
                boolean on = e.get.getAsBoolean();
                ctx.drawItem(new ItemStack(e.icon), x + 8, y + 10);
                ctx.drawTextWithShadow(this.textRenderer, Text.literal(e.title), x + 32, y + 7, on ? KUi.TEXT : 0xFFC8BCA8);
                String ds = e.desc.get();
                int maxw = colW() - 32 - 44;
                if (this.textRenderer.getWidth(ds) > maxw) ds = this.textRenderer.trimToWidth(ds, maxw - 6) + "...";
                ctx.drawTextWithShadow(this.textRenderer, Text.literal(ds), x + 32, y + 20, KUi.MUTED);
                if (e.isLocked()) {
                    ctx.drawTextWithShadow(this.textRenderer, Text.literal("Kilitli"), x + colW() - 40, y + 14, KUi.RED);
                } else if (e.action) {
                    ctx.drawTextWithShadow(this.textRenderer, Text.literal("Oynat"), x + colW() - 42, y + 14, KUi.ORANGE);
                } else {
                    KUi.toggle(ctx, x + colW() - 36, y + 12, on);
                }
            }
        }
        ctx.disableScissor();
        super.render(ctx, mx, my, d);
    }

    private void renderFriends(DrawContext ctx, int mx, int my) {
        List<KunefeJoin.Friend> fl = KunefeJoin.friends();
        if (fl.isEmpty()) {
            ctx.drawTextWithShadow(this.textRenderer, Text.literal("Çevrimiçi arkadaşın yok. Arkadaşları KünefeLauncher'dan ekleyebilirsin."),
                    contentX(), viewTop() + 8, KUi.MUTED);
            return;
        }
        int w = this.width - contentX() - 16;
        for (int i = 0; i < fl.size(); i++) {
            KunefeJoin.Friend f = fl.get(i);
            int y = viewTop() + i * (CARD_H + 6) - scroll;
            if (y + CARD_H < viewTop() || y > viewBottom()) continue;
            KUi.card(ctx, contentX(), y, w, CARD_H, false);
            ctx.drawTextWithShadow(this.textRenderer, Text.literal(f.name), contentX() + 10, y + 7, KUi.TEXT);
            boolean playing = !f.game.isEmpty();
            ctx.drawTextWithShadow(this.textRenderer, Text.literal(playing ? "Oynuyor: " + f.game : "Çevrimiçi (launcher)"),
                    contentX() + 10, y + 20, playing ? KUi.GREEN : KUi.MUTED);
            if (playing && !f.addr.isEmpty()) {
                int bx = contentX() + w - 90;
                boolean hov = mx >= bx && mx < bx + 80 && my >= y + 8 && my < y + 28;
                ctx.fill(bx, y + 8, bx + 80, y + 28, hov ? 0xFFFF9140 : KUi.ORANGE);
                ctx.drawCenteredTextWithShadow(this.textRenderer, Text.literal("Katıl"), bx + 40, y + 14, 0xFFFFFFFF);
            }
        }
    }

    @Override
    public boolean mouseClicked(net.minecraft.client.gui.Click c, boolean d) {
        double mx = c.x(), my = c.y(); int button = c.button();
        if (super.mouseClicked(c, d)) return true;
        if (button == 0 && (tab == 1 || tab == 3) && my >= 10 && my < 26) {
            int bw = this.textRenderer.getWidth("Siteden Satın Al: kunefecraft.com.tr") + 12;
            if (mx >= this.width - 16 - bw && mx < this.width - 16) {
                Util.getOperatingSystem().open(URI.create("https://kunefecraft.com.tr"));
                return true;
            }
        }
        if (button != 0 || mx < contentX() || my < viewTop() || my > viewBottom()) return false;
        if (tab == 4) {
            List<KunefeJoin.Friend> fl = KunefeJoin.friends();
            int w = this.width - contentX() - 16;
            for (int i = 0; i < fl.size(); i++) {
                int y = viewTop() + i * (CARD_H + 6) - scroll;
                int bx = contentX() + w - 90;
                KunefeJoin.Friend f = fl.get(i);
                if (!f.game.isEmpty() && !f.addr.isEmpty() && mx >= bx && mx < bx + 80 && my >= y + 8 && my < y + 28) {
                    this.client.setScreen(null);
                    KunefeJoin.connect(this.client, f.addr);
                    return true;
                }
            }
            return false;
        }
        if (tab == 1) {
            int cw = shopW();
            for (int f = 0; f < 3; f++) {
                if (KUi.in(mx, my, contentX() + f * 92, viewTop() + 2 - scroll, 88, 16)) { shopFilter = f; scroll = 0; return true; }
            }
            java.util.List<Integer> ids = shopIds();
            for (int k = 0; k < ids.size(); k++) {
                int i = ids.get(k);
                int x = contentX() + (k % 3) * (cw + 8);
                int y = viewTop() + 26 + (k / 3) * (SHOP_H + 8) - scroll;
                if (mx >= x && mx < x + cw && my >= y && my < y + SHOP_H) {
                    if (Cloud.owns("c", i)) {
                        KunefeConfig.d.cosmetic = KunefeConfig.d.cosmetic == i ? 0 : i;
                        KunefeConfig.save();
                    }
                    return true;
                }
            }
            return false;
        }
        List<Entry> l = list();
        for (int i = 0; i < l.size(); i++) {
            int x = cardX(i), y = cardY(i);
            if (mx >= x && mx < x + colW() && my >= y && my < y + CARD_H) {
                Entry e = l.get(i);
                if (e.isLocked()) return true;
                e.set.accept(!e.get.getAsBoolean());
                KunefeConfig.save();
                if (tab == 1) { /* kozmetik: seçim değişti, diğerleri güncellenir */ }
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double h, double v) {
        int content = contentHeight();
        int max = Math.max(0, content - (viewBottom() - viewTop()));
        scroll = (int) Math.max(0, Math.min(max, scroll - v * 24));
        return true;
    }

    @Override
    public void close() {
        KunefeConfig.save();
        HudConfig.save();
        if (this.client != null) this.client.setScreen(parent);
    }
}
