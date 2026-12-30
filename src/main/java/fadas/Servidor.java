package fadas;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

@EventBusSubscriber(modid = Fadas.ID)
public class Servidor {
    /** Dados que continuam depois da morte. */
    public static CompoundTag dados(ServerPlayer p) {
        CompoundTag raiz = p.getPersistentData();
        if (!raiz.contains(Player.PERSISTED_NBT_TAG)) raiz.put(Player.PERSISTED_NBT_TAG, new CompoundTag());
        return raiz.getCompound(Player.PERSISTED_NBT_TAG);
    }

    public static void receber(ServerPlayer p, int acao, int valor) {
        CompoundTag d = dados(p);
        if (acao == 0 && valor == 1 && d.getInt("fada") == 0) {
            d.putInt("fada", 1);
            ItemStack cetro = new ItemStack(Fadas.CETRO.get());
            if (!p.getInventory().add(cetro)) p.drop(cetro, false);
            sincronizar(p);
        } else if (acao == 1 && valor >= 0 && valor < Fadas.PODERES.length) {
            d.putInt("poder", valor);
            p.displayClientMessage(Component.literal("Poder: " + Fadas.PODERES[valor]), true);
        } else if (acao == 2 && d.getInt("fada") != 0) {
            transformar(p, !d.getBoolean("transformada"));
        }
    }

    private static void transformar(ServerPlayer p, boolean ligar) {
        dados(p).putBoolean("transformada", ligar);
        voo(p, ligar);
        ServerLevel level = p.serverLevel();
        level.playSound(null, p.blockPosition(),
                ligar ? SoundEvents.BEACON_ACTIVATE : SoundEvents.BEACON_DEACTIVATE,
                SoundSource.PLAYERS, 1f, 1.4f);
        if (ligar) Efeitos.transformacao(p);
        else p.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 160, 0));
        sincronizar(p);
    }

    private static void voo(ServerPlayer p, boolean ligar) {
        AttributeInstance a = p.getAttribute(NeoForgeMod.CREATIVE_FLIGHT);
        if (a == null) return;
        if (ligar) {
            a.addOrUpdateTransientModifier(new AttributeModifier(
                    Fadas.id("asas"), 1, AttributeModifier.Operation.ADD_VALUE));
        } else {
            a.removeModifier(Fadas.id("asas"));
            if (!p.isCreative() && !p.isSpectator()) {
                p.getAbilities().flying = false;
                p.onUpdateAbilities();
            }
        }
    }

    private static Rede.Estado estado(ServerPlayer p) {
        return new Rede.Estado(p.getUUID(), dados(p).getInt("fada"), dados(p).getBoolean("transformada"));
    }

    public static void sincronizar(ServerPlayer p) {
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(p, estado(p));
    }

    @SubscribeEvent
    public static void entrar(PlayerEvent.PlayerLoggedInEvent e) {
        if (e.getEntity() instanceof ServerPlayer p) {
            voo(p, dados(p).getBoolean("transformada"));
            sincronizar(p);
        }
    }

    @SubscribeEvent
    public static void renascer(PlayerEvent.PlayerRespawnEvent e) {
        if (e.getEntity() instanceof ServerPlayer p) {
            dados(p).putBoolean("transformada", false);
            voo(p, false);
            sincronizar(p);
        }
    }

    @SubscribeEvent
    public static void dimensao(PlayerEvent.PlayerChangedDimensionEvent e) {
        if (e.getEntity() instanceof ServerPlayer p) {
            voo(p, dados(p).getBoolean("transformada"));
            sincronizar(p);
        }
    }

    @SubscribeEvent
    public static void observar(PlayerEvent.StartTracking e) {
        if (e.getTarget() instanceof ServerPlayer alvo && e.getEntity() instanceof ServerPlayer quem) {
            PacketDistributor.sendToPlayer(quem, estado(alvo));
        }
    }

    @SubscribeEvent
    public static void tick(PlayerTickEvent.Post e) {
        if (e.getEntity() instanceof ServerPlayer p) Efeitos.tick(p);
    }
}
