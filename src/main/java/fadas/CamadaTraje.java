package fadas;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;

/** Traje: vestido azul-noite com barra pérola, meia capa de estrelas, tiara, braceletes e sandálias. */
public class CamadaTraje<T extends LivingEntity, M extends HumanoidModel<T>> extends RenderLayer<T, M> {
    public static final ModelLayerLocation MODELO = new ModelLayerLocation(Fadas.id("traje"), "main");
    private static final ResourceLocation CORPO = Fadas.id("textures/entity/traje.png");
    private static final ResourceLocation TECIDO = Fadas.id("textures/entity/tecido.png");
    private final HumanoidModel<T> modelo;

    public CamadaTraje(RenderLayerParent<T, M> pai, EntityModelSet modelos) {
        super(pai);
        modelo = new HumanoidModel<>(modelos.bakeLayer(MODELO));
    }

    public static LayerDefinition criar() {
        return LayerDefinition.create(HumanoidModel.createMesh(new CubeDeformation(0.3f), 0f), 64, 64);
    }

    /** Ticks desde a transformação; -1 se não estiver transformada. Os clones já nascem prontos. */
    public static float idadeDaFada(LivingEntity e, float parcial) {
        if (e instanceof Ilusao) return 100f;
        Long inicio = Cliente.ASAS.get(e.getUUID());
        return inicio == null ? -1f : e.level().getGameTime() - inicio + parcial;
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffers, int luz, T e, float swing, float swingAmount,
                       float parcial, float idade, float yaw, float pitch) {
        float t = idadeDaFada(e, parcial);
        if (t < 0 || e.isInvisible()) return;
        getParentModel().copyPropertiesTo(modelo);
        // As peças aparecem uma de cada vez.
        modelo.setAllVisible(false);
        modelo.rightLeg.visible = modelo.leftLeg.visible = t > 6;
        modelo.body.visible = t > 14;
        modelo.rightArm.visible = modelo.leftArm.visible = t > 22;
        modelo.head.visible = t > 30;
        modelo.renderToBuffer(pose, buffers.getBuffer(RenderType.entityTranslucent(CORPO)), luz, OverlayTexture.NO_OVERLAY);
        if (t <= 14) return;

        VertexConsumer v = buffers.getBuffer(RenderType.entityTranslucent(TECIDO));
        pose.pushPose();
        getParentModel().body.translateAndRotate(pose);
        PoseStack.Pose m = pose.last();
        // Saia rodada em 12 gomos.
        float balanco = 1f + Math.min(swingAmount, 1f) * 0.25f;
        for (int i = 0; i < 12; i++) {
            float a = Mth.TWO_PI * i / 12, b = Mth.TWO_PI * (i + 1) / 12;
            quad(v, m, luz,
                    Mth.cos(a) * 0.28f, 0.62f, Mth.sin(a) * 0.17f, Mth.cos(b) * 0.28f, 0.62f, Mth.sin(b) * 0.17f,
                    Mth.cos(b) * 0.43f * balanco, 1.0f, Mth.sin(b) * 0.32f * balanco,
                    Mth.cos(a) * 0.43f * balanco, 1.0f, Mth.sin(a) * 0.32f * balanco, 0f, 0.5f);
        }
        // Meia capa que ondula nas costas.
        float onda = 0.22f + Mth.sin(idade * 0.15f) * 0.04f + Math.min(swingAmount, 1f) * 0.3f;
        quad(v, m, luz, -0.27f, 0.02f, 0.17f, 0.27f, 0.02f, 0.17f,
                0.36f, 0.85f, 0.17f + onda, -0.36f, 0.85f, 0.17f + onda, 0.5f, 1f);
        pose.popPose();
    }

    private static void quad(VertexConsumer v, PoseStack.Pose m, int luz,
                             float x1, float y1, float z1, float x2, float y2, float z2,
                             float x3, float y3, float z3, float x4, float y4, float z4, float v1, float v2) {
        canto(v, m, luz, x1, y1, z1, 0f, v1);
        canto(v, m, luz, x2, y2, z2, 1f, v1);
        canto(v, m, luz, x3, y3, z3, 1f, v2);
        canto(v, m, luz, x4, y4, z4, 0f, v2);
    }

    private static void canto(VertexConsumer v, PoseStack.Pose m, int luz, float x, float y, float z, float u, float w) {
        v.addVertex(m, x, y, z).setColor(255, 255, 255, 255).setUv(u, w)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(luz).setNormal(m, 0f, 0f, 1f);
    }
}
