package tr.kunefe.menu;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

/** Ekrana sığmayan panelleri otomatik küçülten taban sınıf (büyük GUI ölçeğinde bile tam görünür). */
public abstract class KScreen extends Screen {
    protected int dw = 440, dh = 270;

    protected KScreen(String title) {
        super(Text.literal(title));
    }

    protected final float sc() {
        return Math.min(1f, Math.min((this.width - 6f) / dw, (this.height - 6f) / dh));
    }

    protected final int vw() { return (int) (this.width / sc()); }
    protected final int vh() { return (int) (this.height / sc()); }

    protected abstract void draw(DrawContext ctx, int mx, int my, float d);

    protected boolean click(int mx, int my, int button) { return false; }

    protected boolean typed(char c) { return false; }

    protected boolean key(int code, int mods) { return false; }

    @Override
    public void renderBackground(DrawContext ctx, int mx, int my, float d) {
        ctx.fill(0, 0, this.width, this.height, 0xB0000000);
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float d) {
        renderBackground(ctx, mx, my, d);
        float s = sc();
        ctx.getMatrices().push();
        ctx.getMatrices().scale(s, s, 1f);
        draw(ctx, (int) (mx / s), (int) (my / s), d);
        ctx.getMatrices().pop();
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        float s = sc();
        if (button == 0 && click((int) (mx / s), (int) (my / s), button)) return true;
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean charTyped(char c, int mods) {
        return typed(c) || super.charTyped(c, mods);
    }

    @Override
    public boolean keyPressed(int code, int scan, int mods) {
        return key(code, mods) || super.keyPressed(code, scan, mods);
    }
}
