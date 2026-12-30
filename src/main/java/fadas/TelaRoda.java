package fadas;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class TelaRoda extends Screen {
    private int sobre = -1;

    public TelaRoda() { super(Component.literal("Roda de poderes")); }

    /** Setor (0 a 5) apontado pelo mouse; -1 no centro. */
    private int setor(double mx, double my) {
        double dx = mx - width / 2.0, dy = my - height / 2.0;
        if (dx * dx + dy * dy < 28 * 28) return -1;
        double graus = (Math.toDegrees(Math.atan2(dy, dx)) + 90 + 30 + 360) % 360;
        return (int) (graus / 60);
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        super.render(g, mx, my, pt);
        sobre = setor(mx, my);
        int cx = width / 2, cy = height / 2;
        // Anel pintado em pequenos quadrados.
        for (int x = -96; x <= 96; x += 3) {
            for (int y = -96; y <= 96; y += 3) {
                int d = x * x + y * y;
                if (d < 34 * 34 || d > 96 * 96) continue;
                int s = setor(cx + x, cy + y);
                int cor = s == sobre ? 0xD0FFC83C : (s % 2 == 0 ? 0xB02A1C50 : 0xB0403070);
                g.fill(cx + x - 1, cy + y - 1, cx + x + 2, cy + y + 2, cor);
            }
        }
        for (int i = 0; i < 6; i++) {
            double a = Math.toRadians(i * 60 - 90);
            int x = cx + (int) (Math.cos(a) * 112), y = cy + (int) (Math.sin(a) * 112);
            g.drawCenteredString(font, Fadas.PODERES[i], x, y - 4, i == sobre ? 0xFFFFD75A : 0xFFFFFFFF);
        }
        g.drawCenteredString(font, Cliente.TRANSFORMAR.getTranslatedKeyMessage(), cx, cy - 10, 0xFFFFD75A);
        g.drawCenteredString(font, "transformar", cx, cy + 2, 0xFFFFFFFF);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int botao) {
        int s = setor(mx, my);
        if (s >= 0) {
            Cliente.enviar(1, s);
            onClose();
            return true;
        }
        return super.mouseClicked(mx, my, botao);
    }

    @Override
    public boolean keyPressed(int tecla, int scan, int mods) {
        if (Cliente.TRANSFORMAR.matches(tecla, scan)) {
            Cliente.enviar(2, 0);
            onClose();
            return true;
        }
        if (Cliente.RODA.matches(tecla, scan)) {
            onClose();
            return true;
        }
        return super.keyPressed(tecla, scan, mods);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
