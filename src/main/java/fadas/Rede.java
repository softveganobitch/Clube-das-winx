package fadas;

import io.netty.buffer.ByteBuf;
import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public class Rede {
    /** Cliente -> servidor. acao: 0 escolher fada, 1 escolher poder, 2 transformar. */
    public record Acao(int acao, int valor) implements CustomPacketPayload {
        public static final Type<Acao> TYPE = new Type<>(Fadas.id("acao"));
        public static final StreamCodec<ByteBuf, Acao> CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, Acao::acao, ByteBufCodecs.VAR_INT, Acao::valor, Acao::new);
        public Type<Acao> type() { return TYPE; }
    }

    /** Servidor -> cliente. */
    public record Estado(UUID quem, int fada, boolean transformada) implements CustomPacketPayload {
        public static final Type<Estado> TYPE = new Type<>(Fadas.id("estado"));
        public static final StreamCodec<ByteBuf, Estado> CODEC = StreamCodec.composite(
                UUIDUtil.STREAM_CODEC, Estado::quem, ByteBufCodecs.VAR_INT, Estado::fada,
                ByteBufCodecs.BOOL, Estado::transformada, Estado::new);
        public Type<Estado> type() { return TYPE; }
    }

    public static void registrar(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar r = event.registrar("1");
        r.playToServer(Acao.TYPE, Acao.CODEC, (msg, ctx) -> {
            if (ctx.player() instanceof ServerPlayer p) Servidor.receber(p, msg.acao(), msg.valor());
        });
        r.playToClient(Estado.TYPE, Estado.CODEC, (msg, ctx) -> Cliente.receber(msg));
    }
}
