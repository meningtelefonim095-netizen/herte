package uz.olov;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class ClickGui extends Screen {
    private static final int W = 140, H = 18;

    public ClickGui() { super(Text.literal("OlovUz")); }

    // chap ustun: funksiyalar, o'ng ustun: kosmetikalar
    private int x(Module m) { return width / 2 + (m.cosmetic() ? 3 : -W - 3); }

    private int y(Module m) {
        int row = m.cosmetic() ? m.ordinal() - Module.TRAIL.ordinal() : m.ordinal();
        return height / 2 - 60 + row * H;
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        int top = height / 2 - 80;
        ctx.fillGradient(width / 2 - W - 3, top, width / 2 + W + 3, top + 20, 0xFFFF9500, 0xFFD62800);
        ctx.drawCenteredTextWithShadow(textRenderer, "OlovUz Client  |  Trail uslubi: o'ng tugma", width / 2, top + 6, 0xFFFFFFFF);
        for (Module m : Module.values()) {
            int x = x(m), y = y(m);
            boolean hover = mouseX >= x && mouseX < x + W && mouseY >= y && mouseY < y + H;
            ctx.fill(x, y, x + W, y + H, hover ? 0xF03A1500 : 0xE0150800);
            if (m.on) ctx.fill(x, y, x + 3, y + H, 0xFFFF6A00);
            String label = m == Module.TRAIL ? m.title + ": " + Cosmetics.NAMES[Cosmetics.style] : m.title;
            ctx.drawTextWithShadow(textRenderer, label, x + 9, y + 5, m.on ? 0xFFFFB347 : 0xFF888888);
        }
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        for (Module m : Module.values()) {
            if (mx >= x(m) && mx < x(m) + W && my >= y(m) && my < y(m) + H) {
                if (button == 1 && m == Module.TRAIL) Cosmetics.style = (Cosmetics.style + 1) % Cosmetics.NAMES.length;
                else if (button == 0) m.on = !m.on;
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean shouldPause() { return false; }
}
