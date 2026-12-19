package tr.kunefe.menu;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.RotationAxis;

/** Oyuncu modeline kozmetik takar. */
public class CosmeticFeature extends FeatureRenderer<PlayerEntityRenderState, PlayerEntityModel> {
    public CosmeticFeature(FeatureRendererContext<PlayerEntityRenderState, PlayerEntityModel> ctx) {
        super(ctx);
    }

    @Override
    public void render(MatrixStack matrices, VertexConsumerProvider vcp, int light, PlayerEntityRenderState st,
                       float limbAngle, float limbDistance) {
        try {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc.world == null || Cosmetics.SPECS.isEmpty()) return;
            PlayerEntity target = null;
            double best = 2.0;
            for (PlayerEntity p : mc.world.getPlayers()) {
                double dx = p.getX() - st.x, dy = p.getY() - st.y, dz = p.getZ() - st.z;
                double dd = Math.sqrt(dx * dx + dy * dy + dz * dz);
                if (dd < best) { best = dd; target = p; }
            }
            if (target == null || target.isInvisible()) return;
            Cosmetics.Spec sp = Cosmetics.spec(Cosmetics.idFor(target));
            if (sp == null) return;
            ModelPart attach = sp.head ? this.getContextModel().head : this.getContextModel().body;
            matrices.push();
            attach.rotate(matrices);
            if (Cosmetics.forceId > 0 && Cosmetics.previewFlip && sp.back) {
                matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180f));
            }
            VertexConsumer vc = vcp.getBuffer(RenderLayer.getEntityCutoutNoCull(Cosmetics.TEX));
            sp.model.render(matrices, vc, sp.glow ? 0xF000F0 : light, OverlayTexture.DEFAULT_UV);
            matrices.pop();
        } catch (Throwable ignored) {
        }
    }
}
