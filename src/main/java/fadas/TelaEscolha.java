package fadas;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

public class TelaEscolha extends Screen {
    private static final String[] NOMES = {"Sol e Lua", "Chama do Dragão", "Ondas", "Música", "Natureza"};
    private static final int[] CORES = {0xFFFFCD46, 0xFFEB3C23, 0xFF328CFF, 0xFFD750DC, 0xFF46C850};
    private int atual = 0;
    private Button escolher;

    public TelaEscolha() { super(Component.literal("Escolha sua fada")); }

    @Override
    protected void init() {
        int cx = width / 2, base = height / 2 + 85;
        addRenderableWidget(Button.builder(Component.literal("<"), b -> mudar(-1)).bounds(cx - 100, base, 20, 20).build());
        escolher = addRenderableWidget(Button.builder(Component.literal("Escolher"), b -> {
            Cliente.enviar(0, 1);
            onClose();
        }).bounds(cx - 70, base, 140, 20).build());
        addRenderableWidget(Button.builder(Component.literal(">"), b -> mudar(1)).bounds(cx + 80, base, 20, 20).build());
        mudar(0);
    }

    private void mudar(int d) {
        atual = Math.floorMod(atual + d, NOMES.length);
        escolher.active = atual == 0;
        escolher.setMessage(Component.literal(atual == 0 ? "Escolher" : "Em breve"));
    }

    @Override
    public void renderBackground(GuiGraphics g, int mx, int my, float pt) {
        super.renderBackground(g, mx, my, pt);
        int cx = width / 2, cy = height / 2;
        g.fill(cx - 112, cy - 104, cx + 112, cy + 112, CORES[atual]);
        g.fill(cx - 110, cy - 102, cx + 110, cy + 110, 0xF0160F24);
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        super.render(g, mx, my, pt);
        int cx = width / 2, cy = height / 2;
        g.drawCenteredString(font, title, cx, cy - 94, 0xFFFFFFFF);
        g.drawCenteredString(font, NOMES[atual], cx, cy - 76, CORES[atual]);
        if (atual == 0) {
            g.renderItem(new ItemStack(Fadas.CETRO.get()), cx - 8, cy - 62);
            for (int i = 0; i < Fadas.PODERES.length; i++) {
                g.drawCenteredString(font, Fadas.PODERES[i], cx, cy - 38 + i * 12, 0xFFD8D0F0);
            }
            g.drawCenteredString(font, "Asas e voo ao se transformar", cx, cy + 46, 0xFFAAA0C8);
        } else {
            g.drawCenteredString(font, "Ainda em construção", cx, cy - 10, 0xFFAAA0C8);
        }
    }

    @Override
    public boolean shouldCloseOnEsc() { return false; }

    @Override
    public boolean isPauseScreen() { return false; }
}
