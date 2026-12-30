package fadas;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.resources.PlayerSkin;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

public class Cliente {
    public static final KeyMapping RODA = new KeyMapping("key.escola_das_fadas.roda",
            InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_R, "Escola das Fadas");
    public static final KeyMapping TRANSFORMAR = new KeyMapping("key.escola_das_fadas.transformar",
            InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_V, "Escola das Fadas");

    /** Quem está transformada, e desde quando (para as asas abrirem aos poucos). */
    public static final Map<UUID, Long> ASAS = new HashMap<>();
    private static int minhaFada = -1;

    public static void receber(Rede.Estado msg) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null && mc.player.getUUID().equals(msg.quem())) minhaFada = msg.fada();
        if (msg.transformada() && mc.level != null) ASAS.putIfAbsent(msg.quem(), mc.level.getGameTime());
        else ASAS.remove(msg.quem());
    }

    public static void enviar(int acao, int valor) {
        if (acao == 0) minhaFada = valor;
        PacketDistributor.sendToServer(new Rede.Acao(acao, valor));
    }

    @EventBusSubscriber(modid = Fadas.ID, value = Dist.CLIENT)
    public static class Jogo {
        @SubscribeEvent
        public static void tick(ClientTickEvent.Post e) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null) return;
            // Abre a escolha assim que o mundo termina de carregar.
            if (minhaFada == 0 && mc.screen == null) mc.setScreen(new TelaEscolha());
            while (RODA.consumeClick()) {
                if (minhaFada > 0 && mc.screen == null) mc.setScreen(new TelaRoda());
            }
        }

        @SubscribeEvent
        public static void sair(ClientPlayerNetworkEvent.LoggingOut e) {
            minhaFada = -1;
            ASAS.clear();
        }
    }

    @EventBusSubscriber(modid = Fadas.ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
    public static class Registro {
        @SubscribeEvent
        public static void teclas(RegisterKeyMappingsEvent e) {
            e.register(RODA);
            e.register(TRANSFORMAR);
        }

        @SubscribeEvent
        public static void modelos(EntityRenderersEvent.RegisterLayerDefinitions e) {
            e.registerLayerDefinition(CamadaTraje.MODELO, CamadaTraje::criar);
        }

        @SubscribeEvent
        public static void renderizadores(EntityRenderersEvent.RegisterRenderers e) {
            e.registerEntityRenderer(Fadas.ILUSAO.get(), IlusaoRenderer::new);
        }

        @SubscribeEvent
        public static void preparar(net.neoforged.fml.event.lifecycle.FMLClientSetupEvent e) {
            e.enqueueWork(() -> net.minecraft.client.renderer.item.ItemProperties.register(
                    Fadas.CETRO.get(), Fadas.id("oculto"),
                    (stack, level, quem, seed) -> quem != null && quem.isInvisible() ? 1f : 0f));
        }

        @SubscribeEvent
        public static void camadas(EntityRenderersEvent.AddLayers e) {
            for (PlayerSkin.Model skin : e.getSkins()) {
                if (e.getSkin(skin) instanceof PlayerRenderer r) {
                    r.addLayer(new CamadaTraje<>(r, e.getEntityModels()));
                    r.addLayer(new CamadaAsas<>(r));
                }
            }
        }
    }
}
