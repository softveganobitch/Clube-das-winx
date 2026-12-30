package fadas;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;

public class CamadaAsas<T extends LivingEntity, M extends HumanoidModel<T>> extends RenderLayer<T, M> {
    private static final ResourceLocation TEXTURA = Fadas.id("textures/entity/asas.png");

    public CamadaAsas(RenderLayerParent<T, M> pai) { super(pai); }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffers, int luz, T p,
                       float swing, float swingAmount, float parcial, float idade, float yaw, float pitch) {
        float desde = CamadaTraje.idadeDaFada(p, parcial);
        if (desde < 0 || p.isInvisible()) return;
        float t = Mth.clamp(desde / 40f, 0f, 1f);
        float abrir = 1f - (1f - t) * (1f - t) * (1f - t);
        float angulo = 30f + Mth.sin(idade * (p.onGround() ? 0.12f : 0.7f)) * (p.onGround() ? 9f : 28f);

        pose.pushPose();
        getParentModel().body.translateAndRotate(pose);
        pose.translate(0f, 0.2f, 0.19f);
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
