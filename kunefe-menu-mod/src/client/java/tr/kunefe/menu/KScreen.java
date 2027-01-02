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
        ctx.getMatrices().pushMatrix();
        ctx.getMatrices().scale((float)(s), (float)(s));
        draw(ctx, (int) (mx / s), (int) (my / s), d);
        ctx.getMatrices().popMatrix();
    }

    @Override
    public boolean mouseClicked(net.minecraft.client.gui.Click c, boolean d) {
        float s = sc();
        if (c.button() == 0 && click((int) (c.x() / s), (int) (c.y() / s), c.button())) return true;
        return super.mouseClicked(c, d);
    }

    @Override
    public boolean charTyped(net.minecraft.client.input.CharInput ci) {
        String str = ci.asString();
        return (!str.isEmpty() && typed(str.charAt(0))) || super.charTyped(ci);
    }

    @Override
    public boolean keyPressed(net.minecraft.client.input.KeyInput ki) {
        return key(ki.key(), ki.modifiers()) || super.keyPressed(ki);
    }
}
