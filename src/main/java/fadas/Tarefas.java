package fadas;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntConsumer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/** Efeitos que duram vários ticks, ilusões e invisibilidade. */
@EventBusSubscriber(modid = Fadas.ID)
public class Tarefas {
    private static class Tarefa {
        int t = 0;
        final int total;
        final IntConsumer acao;
        Tarefa(int total, IntConsumer acao) { this.total = total; this.acao = acao; }
    }

    private static final List<Tarefa> LISTA = new ArrayList<>();

    public static void repetir(int ticks, IntConsumer acao) { LISTA.add(new Tarefa(ticks, acao)); }

    @SubscribeEvent
    public static void tick(ServerTickEvent.Post e) {
        for (Tarefa a : new ArrayList<>(LISTA)) {
            a.acao.accept(a.t++);
            if (a.t >= a.total) LISTA.remove(a);
        }
    }

    @SubscribeEvent
    public static void parar(ServerStoppedEvent e) { LISTA.clear(); }

    /** Some com ilusões que ficaram salvas no mundo. */
    @SubscribeEvent
    public static void ilusao(EntityTickEvent.Post e) {
        if (e.getEntity() instanceof Entity a && !a.level().isClientSide
                && a.getPersistentData().contains("fadas_fim")
                && a.level().getGameTime() > a.getPersistentData().getLong("fadas_fim")) a.discard();
    }

    @SubscribeEvent
    public static void mexer(PlayerInteractEvent.EntityInteractSpecific e) {
        if (e.getTarget().getPersistentData().contains("fadas_fim")) e.setCanceled(true);
    }

    @SubscribeEvent
    public static void semDano(LivingIncomingDamageEvent e) {
        Entity autor = e.getSource().getEntity();
        if (autor != null && autor.getPersistentData().contains("fadas_fim")) e.setCanceled(true);
    }

    @SubscribeEvent
    public static void alvo(LivingChangeTargetEvent e) {
        if (e.getEntity().getPersistentData().contains("fadas_fim")) e.setNewAboutToBeSetTarget(null);
        else if (e.getNewAboutToBeSetTarget() instanceof ServerPlayer p
                && p.getPersistentData().getLong("fadas_veu") > p.level().getGameTime()) {
            e.setNewAboutToBeSetTarget(null);
        }
    }
}
