package tr.kunefe.menu;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

/** Künefe arayüz kiti: koyu kahve panel, turuncu vurgu. */
public final class KUi {
    public static final int BG = 0xF0120E0B;
    public static final int SIDE = 0xFF1A1511;
    public static final int CARD = 0xFF272019;
    public static final int CARD_H = 0xFF33291F;
    public static final int LINE = 0xFF3B3127;
    public static final int ORANGE = 0xFFFF7A1A;
    public static final int GOLD = 0xFFE3BC6C;
    public static final int TEXT = 0xFFF1E8D8;
    public static final int MUTED = 0xFF9A8D7B;
    public static final int RED = 0xFFE0504A;
    public static final int GREEN = 0xFF6FD66F;

    private KUi() {}

    public static final net.minecraft.util.Identifier LOGO = net.minecraft.util.Identifier.of("kunefemenu", "textures/logo.png");

    public static boolean in(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    /** Kare dokuyu (texSize x texSize) verilen boyuta ölçekleyerek çizer. */
    public static void tex(DrawContext c, net.minecraft.util.Identifier id, int x, int y, int size, int texSize) {
        c.getMatrices().pushMatrix();
        c.getMatrices().translate((float)(x), (float)(y));
        float s = size / (float) texSize;
        c.getMatrices().scale((float)(s), (float)(s));
        c.drawTexture(net.minecraft.client.gl.RenderPipelines.GUI_TEXTURED, id, 0, 0, 0f, 0f, texSize, texSize, texSize, texSize);
        c.getMatrices().popMatrix();
    }

    /** Düz düğme: style 0 koyu, 1 turuncu, 2 altın, 3 kırmızı. */
    public static void btn(DrawContext c, int x, int y, int w, int h, String label, boolean hov, int style) {
        int fill, line, col = TEXT;
        switch (style) {
            case 1: fill = hov ? 0xFFFF9140 : ORANGE; line = 0xFFFFB070; col = 0xFFFFFFFF; break;
            case 2: fill = hov ? 0xFFF5CF7C : GOLD; line = 0xFFFFE6A8; col = 0xFF2A1A08; break;
            case 3: fill = hov ? 0xFF4F2321 : 0xFF361A1A; line = 0xFF7E3333; col = 0xFFFF8A84; break;
            default: fill = hov ? CARD_H : CARD; line = hov ? 0xFF5A4630 : LINE; break;
        }
        c.fill(x, y, x + w, y + h, fill);
        border(c, x, y, w, h, line);
        MinecraftClient mc = MinecraftClient.getInstance();
        c.drawCenteredTextWithShadow(mc.textRenderer, Text.literal(label), x + w / 2, y + (h - 8) / 2, col);
    }

    public static void panel(DrawContext c, int x, int y, int w, int h) {
        c.fill(x, y, x + w, y + h, 0xF0150F0B);
        border(c, x, y, w, h, LINE);
        c.fill(x, y, x + w, y + 2, ORANGE);
    }

    public static void bg(DrawContext c, int w, int h) {
        c.fill(0, 0, w, h, BG);
    }

    public static void border(DrawContext c, int x, int y, int w, int h, int col) {
        c.fill(x, y, x + w, y + 1, col);
        c.fill(x, y + h - 1, x + w, y + h, col);
        c.fill(x, y, x + 1, y + h, col);
        c.fill(x + w - 1, y, x + w, y + h, col);
    }

    public static void card(DrawContext c, int x, int y, int w, int h, boolean hover) {
        c.fill(x, y, x + w, y + h, hover ? CARD_H : CARD);
        border(c, x, y, w, h, hover ? 0xFF5A4630 : LINE);
    }

    public static void toggle(DrawContext c, int x, int y, boolean on) {
        c.fill(x, y, x + 26, y + 12, on ? ORANGE : 0xFF4A4036);
        border(c, x, y, 26, 12, on ? 0xFFFFA05A : 0xFF5E5245);
        int kx = on ? x + 14 : x + 2;
        c.fill(kx, y + 2, kx + 10, y + 10, on ? 0xFFFFF1DD : 0xFFB8AA95);
    }

    /** Özel görünümlü düğme. */
    public static final class KButton extends net.minecraft.client.gui.widget.ClickableWidget {
        public interface PressAction { void onPress(KButton b); }
        private final PressAction action;
        public boolean primary;
        public boolean danger;
        public boolean selected;

        public KButton(int x, int y, int w, int h, net.minecraft.text.Text msg, PressAction onPress) {
            super(x, y, w, h, msg);
            this.action = onPress;
        }

        @Override
        public void onClick(net.minecraft.client.gui.Click click, boolean dbl) {
            if (this.active) action.onPress(this);
        }

        @Override
        protected void appendClickableNarrations(net.minecraft.client.gui.screen.narration.NarrationMessageBuilder b) {
            this.appendDefaultNarrations(b);
        }

        public KButton primary() { this.primary = true; return this; }
        public KButton danger() { this.danger = true; return this; }

        @Override
        protected void renderWidget(DrawContext c, int mx, int my, float delta) {
            boolean hov = this.isHovered() && this.active;
            int x = getX(), y = getY(), w = getWidth(), h = getHeight();
            int fill;
            int line;
            if (primary) { fill = hov ? 0xFFFF9140 : ORANGE; line = 0xFFFFB070; }
            else if (danger) { fill = hov ? 0xFF4F2321 : 0xFF361A1A; line = 0xFF7E3333; }
            else if (selected) { fill = 0xFF3A2C1C; line = ORANGE; }
            else { fill = hov ? CARD_H : CARD; line = hov ? 0xFF5A4630 : LINE; }
            c.fill(x, y, x + w, y + h, fill);
            border(c, x, y, w, h, line);
            MinecraftClient mc = MinecraftClient.getInstance();
            int col = !this.active ? MUTED : (primary ? 0xFFFFFFFF : (danger ? 0xFFFF8A84 : (selected ? GOLD : TEXT)));
            c.drawCenteredTextWithShadow(mc.textRenderer, getMessage(), x + w / 2, y + (h - 8) / 2, col);
        }
    }
}
