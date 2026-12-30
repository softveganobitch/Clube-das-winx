package fadas;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public class CamadaAsas extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    private static final ResourceLocation TEXTURA = Fadas.id("textures/entity/asas.png");

    public CamadaAsas(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> pai) {
        super(pai);
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffers, int luz, AbstractClientPlayer p,
                       float swing, float swingAmount, float parcial, float idade, float yaw, float pitch) {
        Long inicio = Cliente.ASAS.get(p.getUUID());
        if (inicio == null || p.isInvisible()) return;
        float t = Mth.clamp((p.level().getGameTime() - inicio + parcial) / 40f, 0f, 1f);
        float abrir = 1f - (1f - t) * (1f - t) * (1f - t);
        boolean voando = !p.onGround();
        float angulo = 30f + Mth.sin(idade * (voando ? 0.7f : 0.12f)) * (voando ? 28f : 9f);

        pose.pushPose();
        getParentModel().body.translateAndRotate(pose);
        pose.translate(0f, 0.2f, 0.16f);
        pose.scale(abrir, abrir, abrir);
        VertexConsumer v = buffers.getBuffer(RenderType.entityTranslucentEmissive(TEXTURA));
        for (int lado = -1; lado <= 1; lado += 2) {
            pose.pushPose();
            pose.mulPose(Axis.YP.rotationDegrees(-lado * angulo));
            PoseStack.Pose m = pose.last();
            float x = lado * 1.3f;
            canto(v, m, 0f, -0.75f, 0f, 0f);
            canto(v, m, 0f, 0.95f, 0f, 1f);
            canto(v, m, x, 0.95f, 1f, 1f);
            canto(v, m, x, -0.75f, 1f, 0f);
            pose.popPose();
        }
        pose.popPose();
    }

    private static void canto(VertexConsumer v, PoseStack.Pose m, float x, float y, float u, float w) {
        v.addVertex(m, x, y, 0f).setColor(255, 255, 255, 230).setUv(u, w)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT)
                .setNormal(m, 0f, 0f, 1f);
    }
}
