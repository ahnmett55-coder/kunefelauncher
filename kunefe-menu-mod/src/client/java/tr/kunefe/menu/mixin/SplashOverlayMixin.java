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
                NativeImage ni = NativeImage.read(SplashOverlayMixin.class.getResourceAsStream("/assets/kunefemenu/textures/logo.png"));
                kunefe$iw = ni.getWidth();
                kunefe$ih = ni.getHeight();
                kunefe$tex = Identifier.of("kunefemenu", "dynamic/logo");
                mc.getTextureManager().registerTexture(kunefe$tex, new NativeImageBackedTexture(() -> "kunefe_logo", ni));
                kunefe$start = System.currentTimeMillis();
            }
            int w = ctx.getScaledWindowWidth();
            int h = ctx.getScaledWindowHeight();
            ctx.fill(0, 0, w, h, 0xFF120E0B);
            int sz = (int) (Math.min(w, h) * 0.22f);
            int ox = (w - sz) / 2, oy = (h - sz) / 2 - 8;
            ctx.getMatrices().pushMatrix();
            ctx.getMatrices().translate((float)(ox), (float)(oy));
            ctx.getMatrices().scale((float)(sz / (float) kunefe$iw), (float)(sz / (float) kunefe$ih));
            ctx.drawTexture(net.minecraft.client.gl.RenderPipelines.GUI_TEXTURED, kunefe$tex, 0, 0, 0f, 0f, kunefe$iw, kunefe$ih, kunefe$iw, kunefe$ih);
            ctx.getMatrices().popMatrix();
            float p = 1f - (float) Math.exp(-(System.currentTimeMillis() - kunefe$start) / 6000.0);
            int bw = sz, bx = ox, by = oy + sz + 10;
            ctx.fill(bx, by, bx + bw, by + 3, 0xFF2A211A);
            ctx.fill(bx, by, bx + (int) (bw * Math.min(0.97f, p)), by + 3, 0xFFFF7A1A);
        } catch (Throwable t) {
            kunefe$failed = true;
        }
    }
}
