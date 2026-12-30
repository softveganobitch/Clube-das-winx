package fadas;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class Poderes {
    // Recarga de cada poder, em ticks (20 = 1 segundo).
    private static final int[] RECARGA = {20, 30, 300, 200, 300, 600};

    private static List<LivingEntity> inimigos(ServerLevel l, Vec3 centro, double raio) {
        return l.getEntitiesOfClass(LivingEntity.class, new AABB(centro, centro).inflate(raio),
                e -> e instanceof Enemy && e.isAlive() && e.position().distanceTo(centro) <= raio);
    }

    private static void ferir(ServerPlayer p, LivingEntity alvo, float dano) {
        alvo.hurt(p.serverLevel().damageSources().indirectMagic(p, p), dano);
    }

    private static Vec3 mira(ServerPlayer p, double alcance) {
        Vec3 ini = p.getEyePosition();
        return p.serverLevel().clip(new ClipContext(ini, ini.add(p.getLookAngle().scale(alcance)),
                ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p)).getLocation();
    }

    public static void lancar(ServerPlayer p) {
        if (!Servidor.dados(p).getBoolean("transformada")) {
            p.displayClientMessage(Component.literal("Transforme-se primeiro (R, depois V)"), true);
            return;
        }
        int poder = Servidor.dados(p).getInt("poder");
        ServerLevel l = p.serverLevel();
        String chave = "fadas_cd" + poder;
        long agora = l.getGameTime();
        long falta = p.getPersistentData().getLong(chave) - agora;
        if (falta > 0 && falta <= RECARGA[poder]) {
            p.displayClientMessage(Component.literal("Recarregando: " + (falta / 20 + 1) + "s"), true);
            return;
        }
        p.getPersistentData().putLong(chave, agora + RECARGA[poder]);
        l.playSound(null, p.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 2f, 0.8f + poder * 0.15f);
        switch (poder) {
            case 0 -> lanca(p, l);
            case 1 -> lamina(p, l);
            case 2 -> halo(p, l);
            case 3 -> estrelas(p, l);
            case 4 -> cura(p, l);
            default -> eclipse(p, l);
        }
    }

    private static void lanca(ServerPlayer p, ServerLevel l) {
        Vec3 ini = p.getEyePosition().add(0, -0.2, 0);
        Vec3 fim = mira(p, 30);
        Vec3 dir = fim.subtract(ini).normalize();
        double total = ini.distanceTo(fim);
        List<LivingEntity> atingidos = new ArrayList<>();
        for (double d = 1; d < total; d += 0.3) {
            Vec3 v = ini.add(dir.scale(d));
            Efeitos.ponto(l, Efeitos.OURO, v);
            Vec3 giro = new Vec3(Math.cos(d * 3) * 0.25, Math.sin(d * 3) * 0.25, Math.cos(d * 3) * 0.25);
            Efeitos.ponto(l, ParticleTypes.END_ROD, v.add(giro));
            for (LivingEntity e : inimigos(l, v, 1.4)) if (!atingidos.contains(e)) atingidos.add(e);
        }
        for (LivingEntity e : atingidos) {
            ferir(p, e, 8);
            e.igniteForSeconds(4);
        }
        l.sendParticles(ParticleTypes.FLASH, fim.x, fim.y, fim.z, 1, 0, 0, 0, 0);
    }

    private static void lamina(ServerPlayer p, ServerLevel l) {
        Vec3 frente = p.getLookAngle().multiply(1, 0, 1).normalize();
        Vec3 base = p.position().add(0, 1, 0);
        for (int i = -60; i <= 60; i += 3) {
            double a = Math.toRadians(i);
            Vec3 d = new Vec3(frente.x * Math.cos(a) - frente.z * Math.sin(a), 0,
                    frente.x * Math.sin(a) + frente.z * Math.cos(a));
            for (double r = 3; r <= 5; r += 0.5) {
                if (r > 3 + 2 * Math.cos(a * 1.5)) break;
                Efeitos.ponto(l, Efeitos.PRATA, base.add(d.scale(r)));
            }
        }
        for (LivingEntity e : inimigos(l, p.position(), 6)) {
            Vec3 ate = e.position().subtract(p.position()).multiply(1, 0, 1).normalize();
            if (ate.dot(frente) > 0.45) {
                ferir(p, e, 7);
                e.knockback(1.0, p.getX() - e.getX(), p.getZ() - e.getZ());
            }
        }
    }

    private static void halo(ServerPlayer p, ServerLevel l) {
        p.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 300, 2));
        p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 200, 1));
        for (int i = 0; i <= 8; i++) {
            double h = i / 4.0;
            double r = Math.sqrt(Math.max(0.05, 1.8 * 1.8 - (h - 1) * (h - 1) * 1.8));
            Efeitos.anel(l, i % 2 == 0 ? Efeitos.OURO : Efeitos.PRATA, p.position().add(0, h, 0), r, 28);
        }
        for (LivingEntity e : inimigos(l, p.position(), 4)) e.knockback(1.6, p.getX() - e.getX(), p.getZ() - e.getZ());
    }

    private static void estrelas(ServerPlayer p, ServerLevel l) {
        Vec3 alvo = mira(p, 30);
        for (int i = 0; i < 18; i++) {
            Vec3 chao = alvo.add((p.getRandom().nextDouble() - 0.5) * 8, 0, (p.getRandom().nextDouble() - 0.5) * 8);
            for (double h = 0; h < 7; h += 0.35) {
                Vec3 v = chao.add(h * 0.3, h, 0);
                Efeitos.ponto(l, h < 1 ? ParticleTypes.END_ROD : (i % 2 == 0 ? Efeitos.OURO : Efeitos.PRATA), v);
            }
            l.sendParticles(ParticleTypes.FIREWORK, chao.x, chao.y + 0.2, chao.z, 6, 0.2, 0.1, 0.2, 0.08);
        }
        for (LivingEntity e : inimigos(l, alvo, 5)) ferir(p, e, 10);
    }

    private static void cura(ServerPlayer p, ServerLevel l) {
        for (Player a : l.getEntitiesOfClass(Player.class, p.getBoundingBox().inflate(8))) {
            a.heal(8);
            a.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 160, 1));
            for (int i = 0; i < 40; i++) {
                double ang = i * 0.5;
                Efeitos.ponto(l, i % 2 == 0 ? Efeitos.OURO : Efeitos.PRATA,
                        a.position().add(Math.cos(ang) * 0.8, i * 0.06, Math.sin(ang) * 0.8));
            }
        }
    }

    private static void eclipse(ServerPlayer p, ServerLevel l) {
        Vec3 ceu = p.position().add(0, 5, 0);
        for (int i = 0; i < 90; i++) {
            double a = Math.PI * 2 * i / 90;
            Efeitos.ponto(l, Efeitos.OURO, ceu.add(Math.cos(a) * 2, Math.sin(a) * 2, 0));
            Efeitos.ponto(l, Efeitos.OURO, ceu.add(0, Math.sin(a) * 2, Math.cos(a) * 2));
        }
        l.sendParticles(ParticleTypes.SQUID_INK, ceu.x, ceu.y, ceu.z, 90, 0.6, 0.6, 0.6, 0.01);
        for (double r = 2; r <= 10; r += 2) Efeitos.anel(l, Efeitos.PRATA, p.position().add(0, 0.2, 0), r, (int) (r * 14));
        for (LivingEntity e : inimigos(l, p.position(), 10)) {
            ferir(p, e, 14);
            e.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 200, 1));
            e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 200, 3));
            e.addEffect(new MobEffectInstance(MobEffects.GLOWING, 200, 0));
        }
        l.playSound(null, p.blockPosition(), SoundEvents.TOTEM_USE, SoundSource.PLAYERS, 1f, 0.6f);
    }
}
