package fadas;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

public class Efeitos {
    public static final ParticleOptions OURO = new DustParticleOptions(new Vector3f(1f, 0.78f, 0.2f), 1.2f);
    public static final ParticleOptions PRATA = new DustParticleOptions(new Vector3f(0.72f, 0.78f, 1f), 1.2f);

    public static void ponto(ServerLevel l, ParticleOptions o, Vec3 v) {
        l.sendParticles(o, v.x, v.y, v.z, 1, 0, 0, 0, 0);
    }

    public static void anel(ServerLevel l, ParticleOptions o, Vec3 c, double raio, int n) {
        for (int i = 0; i < n; i++) {
            double a = Math.PI * 2 * i / n;
            ponto(l, o, c.add(Math.cos(a) * raio, 0, Math.sin(a) * raio));
        }
    }

    public static void transformacao(ServerPlayer p) {
        p.getPersistentData().putInt("fadas_anim", 40);
    }

    public static void tick(ServerPlayer p) {
        int t = p.getPersistentData().getInt("fadas_anim");
        ServerLevel l = p.serverLevel();
        if (t > 0) {
            int passo = 40 - t;
            for (int k = 0; k < 4; k++) {
                double h = (passo + k / 4.0) / 40.0;
                double a = h * Math.PI * 7;
                double r = 1.3 - h * 0.6;
                Vec3 v = new Vec3(Math.cos(a) * r, h * 2.3, Math.sin(a) * r);
                ponto(l, OURO, p.position().add(v));
                ponto(l, PRATA, p.position().add(-v.x, v.y, -v.z));
            }
            if (passo % 10 == 0) anel(l, ParticleTypes.END_ROD, p.position().add(0, 0.1, 0), 1.4, 24);
            if (t == 1) {
                l.sendParticles(ParticleTypes.FLASH, p.getX(), p.getY() + 1, p.getZ(), 1, 0, 0, 0, 0);
                l.sendParticles(ParticleTypes.END_ROD, p.getX(), p.getY() + 1, p.getZ(), 80, 0.3, 0.6, 0.3, 0.15);
            }
            p.getPersistentData().putInt("fadas_anim", t - 1);
        }
        // Brilho em volta de quem está transformada e, no cetro, um sol e uma lua em órbita.
        if (Servidor.dados(p).getBoolean("transformada") && p.tickCount % 3 == 0) {
            l.sendParticles(p.tickCount % 2 == 0 ? OURO : PRATA, p.getX(), p.getY() + 0.8, p.getZ(), 2, 0.4, 0.6, 0.4, 0);
            if (p.getMainHandItem().is(Fadas.CETRO.get())) {
                Vec3 frente = p.getLookAngle();
                Vec3 lado = new Vec3(-frente.z, 0, frente.x).normalize();
                Vec3 ponta = p.position().add(lado.scale(0.45)).add(frente.x * 0.5, 1.9, frente.z * 0.5);
                double a = p.tickCount * 0.25;
                Vec3 o = new Vec3(Math.cos(a) * 0.3, Math.sin(a) * 0.3, Math.sin(a) * 0.3);
                ponto(l, OURO, ponta.add(o));
                ponto(l, PRATA, ponta.subtract(o));
            }
        }
    }
}
