package fadas;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix4f;

/** Feixe de luz contínuo e círculo mágico, desenhados como luz de verdade. */
@EventBusSubscriber(modid = Fadas.ID, value = Dist.CLIENT)
public class Visual {
    @SubscribeEvent
    public static void desenhar(RenderLevelStageEvent e) {
        if (e.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        float pt = e.getPartialTick().getGameTimeDeltaPartialTick(false);
        double tempo = mc.level.getGameTime() + pt;
        Vec3 cam = e.getCamera().getPosition();
        PoseStack pose = e.getPoseStack();
        MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();
        VertexConsumer v = buffers.getBuffer(RenderType.lightning());
        pose.pushPose();
        pose.translate(-cam.x, -cam.y, -cam.z);
        Matrix4f m = pose.last().pose();
        for (Player p : mc.level.players()) {
            if (p.isUsingItem() && p.getUseItem().is(Fadas.CETRO.get())) feixe(v, m, p, pt, tempo);
            Long inicio = Cliente.ASAS.get(p.getUUID());
            if (inicio != null && tempo - inicio < 60) circulo(v, m, p.getPosition(pt).add(0, 0.05, 0), tempo - inicio);
        }
        pose.popPose();
        buffers.endBatch(RenderType.lightning());
    }

    private static void feixe(VertexConsumer v, Matrix4f m, Player p, float pt, double tempo) {
        Vec3 olho = p.getEyePosition(pt);
        Vec3 olhar = p.getViewVector(pt);
        Vec3 ini = olho.add(olhar.scale(0.9)).add(0, -0.35, 0);
        Vec3 fim = Poderes.mira(p, 30);
        double pulso = 1 + 0.15 * Math.sin(tempo * 1.3);
        raio(v, m, ini, fim, 0.34 * pulso, 255, 150, 40, 50);
        raio(v, m, ini, fim, 0.18 * pulso, 255, 210, 90, 110);
        raio(v, m, ini, fim, 0.06, 255, 255, 240, 230);
        // Duas fitas de luar girando em volta do feixe.
        Vec3 dir = fim.subtract(ini);
        double total = dir.length();
        dir = dir.normalize();
        Vec3 a = lado(dir), b = dir.cross(a);
        for (int k = 0; k < 2; k++) {
            Vec3 antes = ini;
            for (double d = 0.5; d < total; d += 0.5) {
                double g = d * 1.8 - tempo * 0.6 + k * Math.PI;
                Vec3 agora = ini.add(dir.scale(d)).add(a.scale(Math.cos(g) * 0.35)).add(b.scale(Math.sin(g) * 0.35));
                raio(v, m, antes, agora, 0.03, 190, 205, 255, 180);
                antes = agora;
            }
        }
    }

    private static void circulo(VertexConsumer v, Matrix4f m, Vec3 c, double idade) {
        double r = Math.min(1.0, idade / 15.0) * 2.2;
        int alfa = (int) (220 * Math.min(1.0, (60 - idade) / 15.0));
        double giro = idade * 0.06;
        for (int i = 0; i < 48; i++) {
            raio(v, m, naRoda(c, r, i * Math.PI / 24), naRoda(c, r, (i + 1) * Math.PI / 24), 0.05, 255, 200, 70, alfa);
            raio(v, m, naRoda(c, r * 0.72, i * Math.PI / 24), naRoda(c, r * 0.72, (i + 1) * Math.PI / 24), 0.03, 190, 205, 255, alfa);
        }
        for (int i = 0; i < 8; i++) {
            raio(v, m, naRoda(c, r, giro + i * Math.PI / 4), naRoda(c, r, giro + (i + 3) * Math.PI / 4), 0.025, 255, 240, 200, alfa);
        }
    }

    private static Vec3 naRoda(Vec3 c, double r, double a) {
        return c.add(Math.cos(a) * r, 0, Math.sin(a) * r);
    }

    private static Vec3 lado(Vec3 dir) {
        Vec3 ref = Math.abs(dir.y) > 0.95 ? new Vec3(1, 0, 0) : new Vec3(0, 1, 0);
        return dir.cross(ref).normalize();
    }

    /** Duas faixas cruzadas, visíveis dos dois lados. */
    private static void raio(VertexConsumer v, Matrix4f m, Vec3 a, Vec3 b, double larg, int r, int g, int bl, int al) {
        Vec3 dir = b.subtract(a).normalize();
        Vec3 u = lado(dir);
        Vec3 w = dir.cross(u);
        for (Vec3 s : new Vec3[] {u.scale(larg), w.scale(larg)}) {
            Vec3[] q = {a.add(s), b.add(s), b.subtract(s), a.subtract(s)};
            for (int i = 0; i < 4; i++) ponto(v, m, q[i], r, g, bl, al);
            for (int i = 3; i >= 0; i--) ponto(v, m, q[i], r, g, bl, al);
        }
    }

    private static void ponto(VertexConsumer v, Matrix4f m, Vec3 p, int r, int g, int b, int a) {
        v.addVertex(m, (float) p.x, (float) p.y, (float) p.z).setColor(r, g, b, a);
    }
}
