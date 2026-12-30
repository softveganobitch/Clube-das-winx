package fadas;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.warden.Warden;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class Poderes {
    // Recarga de cada poder, em ticks (20 = 1 segundo).
    private static final int[] RECARGA = {60, 240, 400, 500, 300, 900};

    private static List<LivingEntity> inimigos(ServerLevel l, Vec3 centro, double raio) {
        return l.getEntitiesOfClass(LivingEntity.class, new AABB(centro, centro).inflate(raio),
                e -> e instanceof Enemy && e.isAlive() && e.position().distanceTo(centro) <= raio);
    }

    private static void ferir(ServerPlayer p, LivingEntity alvo, float dano) {
        alvo.hurt(p.serverLevel().damageSources().indirectMagic(p, p), dano);
    }

    public static Vec3 mira(LivingEntity p, double alcance) {
        Vec3 ini = p.getEyePosition();
        return p.level().clip(new ClipContext(ini, ini.add(p.getLookAngle().scale(alcance)),
                ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p)).getLocation();
    }

    private static void som(ServerLevel l, Vec3 v, SoundEvent s, float tom) {
        l.playSound(null, v.x, v.y, v.z, s, SoundSource.PLAYERS, 1.5f, tom);
    }

    private static void clarao(ServerLevel l, Vec3 v) {
        l.sendParticles(ParticleTypes.FLASH, v.x, v.y, v.z, 1, 0, 0, 0, 0);
        l.sendParticles(ParticleTypes.END_ROD, v.x, v.y, v.z, 40, 0.2, 0.2, 0.2, 0.2);
    }

    /** Devolve true se o poder escolhido é o feixe contínuo. */
    public static boolean lancar(ServerPlayer p) {
        if (!Servidor.dados(p).getBoolean("transformada")) {
            p.displayClientMessage(Component.literal("Transforme-se primeiro (R, depois V)"), true);
            return false;
        }
        int poder = Servidor.dados(p).getInt("poder");
        ServerLevel l = p.serverLevel();
        String chave = "fadas_cd" + poder;
        long agora = l.getGameTime();
        long falta = p.getPersistentData().getLong(chave) - agora;
        if (falta > 0 && falta <= RECARGA[poder]) {
            p.displayClientMessage(Component.literal("Recarregando: " + (falta / 20 + 1) + "s"), true);
            return false;
        }
        if (poder == 0) {
            som(l, p.position(), SoundEvents.BEACON_ACTIVATE, 1.8f);
            return true;
        }
        p.getPersistentData().putLong(chave, agora + RECARGA[poder]);
        som(l, p.position(), SoundEvents.AMETHYST_BLOCK_CHIME, 0.8f + poder * 0.15f);
        switch (poder) {
            case 1 -> prisao(p, l);
            case 2 -> miragem(p, l);
            case 3 -> veu(p, l);
            case 4 -> supernova(p, l);
            default -> eclipse(p, l);
        }
        return false;
    }

    public static void feixe(ServerPlayer p, int tempo) {
        if (tempo >= 100 || !Servidor.dados(p).getBoolean("transformada")) {
            p.stopUsingItem();
            fimDoFeixe(p);
            return;
        }
        ServerLevel l = p.serverLevel();
        Vec3 ini = p.getEyePosition();
        Vec3 fim = mira(p, 30);
        Vec3 dir = fim.subtract(ini).normalize();
        double total = ini.distanceTo(fim);
        l.sendParticles(Efeitos.OURO, fim.x, fim.y, fim.z, 6, 0.3, 0.3, 0.3, 0);
        l.sendParticles(ParticleTypes.END_ROD, fim.x, fim.y, fim.z, 2, 0.1, 0.1, 0.1, 0.1);
        if (tempo % 5 != 0) return;
        List<LivingEntity> atingidos = new ArrayList<>();
        for (double d = 1; d <= total; d += 0.5) {
            for (LivingEntity e : inimigos(l, ini.add(dir.scale(d)), 1.6)) if (!atingidos.contains(e)) atingidos.add(e);
        }
        for (LivingEntity e : atingidos) {
            ferir(p, e, 3);
            e.igniteForSeconds(2);
        }
        som(l, fim, SoundEvents.AMETHYST_BLOCK_CHIME, 1.9f);
    }

    public static void fimDoFeixe(ServerPlayer p) {
        p.getPersistentData().putLong("fadas_cd0", p.serverLevel().getGameTime() + RECARGA[0]);
    }

    /** Controle: trava todos os inimigos dentro de um círculo por 4 segundos. */
    private static void prisao(ServerPlayer p, ServerLevel l) {
        Vec3 alvo = mira(p, 30);
        List<LivingEntity> presos = inimigos(l, alvo, 6);
        Tarefas.repetir(80, t -> {
            if (t % 4 == 0) {
                Efeitos.anel(l, Efeitos.PRATA, alvo.add(0, 0.15, 0), 6, 60);
                Efeitos.anel(l, Efeitos.OURO, alvo.add(0, 0.15, 0), 3, 30);
            }
            for (LivingEntity e : presos) {
                if (!e.isAlive()) continue;
                e.setDeltaMovement(Vec3.ZERO);
                e.hurtMarked = true;
                if (e instanceof Mob m) m.getNavigation().stop();
                for (int k = 0; k < 2; k++) {
                    double a = t * 0.25 + k * Math.PI;
                    Efeitos.ponto(l, Efeitos.PRATA, e.position().add(Math.cos(a) * 0.8, (t % 20) / 10.0, Math.sin(a) * 0.8));
                }
                if (t % 20 == 0) ferir(p, e, 2);
                e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 10, 6));
                e.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 10, 1));
            }
        });
        som(l, alvo, SoundEvents.BEACON_POWER_SELECT, 1.3f);
    }

    /** Ilusão: mirando numa criatura, copia a criatura; sem mirar, cria clones seus. */
    private static void miragem(ServerPlayer p, ServerLevel l) {
        Vec3 olho = p.getEyePosition();
        Vec3 ate = olho.add(p.getLookAngle().scale(24));
        EntityHitResult visto = ProjectileUtil.getEntityHitResult(p, olho, ate, new AABB(olho, ate).inflate(1),
                e -> e instanceof Mob && !(e instanceof Ilusao) && !(e instanceof WitherBoss) && !(e instanceof Warden), 24 * 24);
        List<Mob> copias = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
            Mob c;
            if (visto != null) {
                c = (Mob) visto.getEntity().getType().create(l);
            } else {
                Ilusao clone = new Ilusao(Fadas.ILUSAO.get(), l);
                clone.setDono(p.getUUID());
                clone.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Fadas.CETRO.get()));
                c = clone;
            }
            if (c == null) continue;
            double a = Math.PI / 2 * i + Math.toRadians(p.getYRot());
            c.moveTo(p.getX() + Math.cos(a) * 3, p.getY(), p.getZ() + Math.sin(a) * 3, p.getYRot(), 0);
            if (visto != null) {
                c.goalSelector.removeAllGoals(g -> true);
                c.targetSelector.removeAllGoals(g -> true);
            }
            c.setInvulnerable(true);
            c.setSilent(true);
            c.getPersistentData().putLong("fadas_fim", l.getGameTime() + 240);
            l.addFreshEntity(c);
            copias.add(c);
            clarao(l, c.position().add(0, 1, 0));
        }
        esconder(p, 100);
        Tarefas.repetir(240, t -> {
            for (Mob c : copias) {
                if (!c.isAlive()) continue;
                if (t % 4 == 0) l.sendParticles(Efeitos.OURO, c.getX(), c.getY() + 1, c.getZ(), 2, 0.3, 0.6, 0.3, 0);
                List<LivingEntity> perto = inimigos(l, c.position(), 10).stream()
                        .filter(x -> !x.getPersistentData().contains("fadas_fim")).toList();
                if (t % 10 == 0) {
                    if (!perto.isEmpty()) c.getNavigation().moveTo(perto.get(0), 1.1);
                    else c.getNavigation().moveTo(c.getX() + c.getRandom().nextInt(9) - 4, c.getY(),
                            c.getZ() + c.getRandom().nextInt(9) - 4, 1.0);
                }
                if (t % 25 == 0) c.swing(InteractionHand.MAIN_HAND);
                if (perto.stream().anyMatch(x -> x.distanceTo(c) < 1.8)) {
                    for (LivingEntity e : perto) {
                        if (e.distanceTo(c) > 4) continue;
                        ferir(p, e, 8);
                        e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 4));
                    }
                    clarao(l, c.position().add(0, 1, 0));
                    som(l, c.position(), SoundEvents.FIREWORK_ROCKET_BLAST, 1.2f);
                    c.discard();
                }
            }
            if (t % 5 == 0) {
                for (LivingEntity e : inimigos(l, p.position(), 20)) {
                    if (!(e instanceof Mob m) || m.getPersistentData().contains("fadas_fim")) continue;
                    copias.stream().filter(Mob::isAlive)
                            .min((x, y) -> Double.compare(m.distanceToSqr(x), m.distanceToSqr(y)))
                            .ifPresent(c -> { m.setTarget(null); m.getNavigation().moveTo(c, 1.1); });
                }
            }
            if (t == 239) copias.forEach(c -> { clarao(l, c.position().add(0, 1, 0)); c.discard(); });
        });
    }

    private static void esconder(ServerPlayer p, int ticks) {
        p.getPersistentData().putLong("fadas_veu", p.serverLevel().getGameTime() + ticks);
        p.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, ticks, 0, false, false));
        for (Mob m : p.serverLevel().getEntitiesOfClass(Mob.class, p.getBoundingBox().inflate(32), m -> m.getTarget() == p)) {
            m.setTarget(null);
        }
    }

    private static void veu(ServerPlayer p, ServerLevel l) {
        esconder(p, 200);
        p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 200, 1, false, false));
        for (int i = 0; i < 60; i++) {
            double a = i * 0.45;
            Efeitos.ponto(l, i % 2 == 0 ? Efeitos.PRATA : ParticleTypes.END_ROD,
                    p.position().add(Math.cos(a) * 0.9, i * 0.035, Math.sin(a) * 0.9));
        }
        som(l, p.position(), SoundEvents.ILLUSIONER_MIRROR_MOVE, 1.2f);
    }

    /** Puxa os inimigos para um ponto e explode. */
    private static void supernova(ServerPlayer p, ServerLevel l) {
        Vec3 alvo = mira(p, 30).add(0, 1.5, 0);
        som(l, alvo, SoundEvents.RESPAWN_ANCHOR_CHARGE, 0.8f);
        Tarefas.repetir(36, t -> {
            double raio = 7.0 * (1 - t / 36.0) + 0.3;
            Efeitos.anel(l, Efeitos.OURO, alvo, raio, 40);
            Efeitos.anel(l, ParticleTypes.END_ROD, alvo.add(0, Math.sin(t * 0.4), 0), raio * 0.6, 12);
            for (LivingEntity e : inimigos(l, alvo, 8)) {
                e.setDeltaMovement(alvo.subtract(e.position()).scale(0.18));
                e.hurtMarked = true;
            }
            if (t == 35) {
                for (LivingEntity e : inimigos(l, alvo, 6)) {
                    ferir(p, e, 18);
                    Vec3 fora = e.position().subtract(alvo).normalize();
                    e.setDeltaMovement(fora.x, 0.8, fora.z);
                    e.hurtMarked = true;
                }
                clarao(l, alvo);
                l.sendParticles(ParticleTypes.EXPLOSION_EMITTER, alvo.x, alvo.y, alvo.z, 1, 0, 0, 0, 0);
                som(l, alvo, SoundEvents.GENERIC_EXPLODE.value(), 1.3f);
            }
        });
    }

    private static void eclipse(ServerPlayer p, ServerLevel l) {
        Vec3 centro = p.position();
        Vec3 ceu = centro.add(0, 6, 0);
        som(l, centro, SoundEvents.TOTEM_USE, 0.6f);
        Tarefas.repetir(100, t -> {
            if (t % 3 == 0) {
                for (int i = 0; i < 40; i++) {
                    double a = Math.PI * 2 * i / 40;
                    Efeitos.ponto(l, Efeitos.OURO, ceu.add(Math.cos(a) * 2.2, Math.sin(a) * 2.2, 0));
                    Efeitos.ponto(l, Efeitos.OURO, ceu.add(0, Math.sin(a) * 2.2, Math.cos(a) * 2.2));
                }
                l.sendParticles(ParticleTypes.SQUID_INK, ceu.x, ceu.y, ceu.z, 12, 0.6, 0.6, 0.6, 0.01);
                Efeitos.anel(l, Efeitos.PRATA, centro.add(0, 0.2, 0), 1 + (t % 30) / 3.0, 60);
            }
            if (t % 20 == 0) {
                for (LivingEntity e : inimigos(l, centro, 11)) {
                    for (double h = 0; h < 8; h += 0.4) Efeitos.ponto(l, ParticleTypes.END_ROD, e.position().add(0, h, 0));
                    ferir(p, e, 6);
                    e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 4));
                    e.addEffect(new MobEffectInstance(MobEffects.GLOWING, 30, 0));
                }
            }
        });
    }
}
