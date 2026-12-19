package tr.kunefe.menu.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.SplashOverlay;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Künefe yükleme ekranı: hazır görsel + ilerleme çubuğu (yazı çizmez, yazı yükü görselde). */
@Mixin(SplashOverlay.class)
public class SplashOverlayMixin {
    private static Identifier kunefe$tex;
    private static int kunefe$iw, kunefe$ih;
    private static boolean kunefe$failed;
    private static long kunefe$start;

    @Inject(method = "render", at = @At("TAIL"), require = 0)
    private void kunefe$render(DrawContext ctx, int mx, int my, float delta, CallbackInfo ci) {
        if (kunefe$failed) return;
        try {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (kunefe$tex == null) {
                NativeImage ni = NativeImage.read(SplashOverlayMixin.class.getResourceAsStream("/assets/kunefemenu/textures/loading.png"));
                kunefe$iw = ni.getWidth();
                kunefe$ih = ni.getHeight();
                kunefe$tex = Identifier.of("kunefemenu", "dynamic/loading");
                mc.getTextureManager().registerTexture(kunefe$tex, new NativeImageBackedTexture(ni));
                kunefe$start = System.currentTimeMillis();
            }
            int w = ctx.getScaledWindowWidth();
            int h = ctx.getScaledWindowHeight();
            ctx.fill(0, 0, w, h, 0xFF120E0B);
            float s = Math.min((float) w / kunefe$iw, (float) h / kunefe$ih);
            int dw = (int) (kunefe$iw * s), dh = (int) (kunefe$ih * s);
            int ox = (w - dw) / 2, oy = (h - dh) / 2;
            ctx.drawTexture(RenderLayer::getGuiTextured, kunefe$tex, ox, oy, 0f, 0f, dw, dh, dw, dh);
            float p = 1f - (float) Math.exp(-(System.currentTimeMillis() - kunefe$start) / 6000.0);
            int bx = ox + (int) (300 * s), bx2 = ox + (int) (1300 * s);
            int by = oy + (int) (820 * s), by2 = by + Math.max(6, (int) (14 * s));
            ctx.fill(bx - 2, by - 2, bx2 + 2, by2 + 2, 0xFFFF7A1A);
            ctx.fill(bx, by, bx2, by2, 0xFF120E0B);
            ctx.fill(bx, by, bx + (int) ((bx2 - bx) * Math.min(0.97f, p)), by2, 0xFFFF7A1A);
        } catch (Throwable t) {
            kunefe$failed = true;
        }
    }
}
