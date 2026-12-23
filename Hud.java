package uz.olov;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import java.util.ArrayDeque;

public class Hud {
    private static final ArrayDeque<Long> clicks = new ArrayDeque<>();
    private static boolean wasDown;
    private static int y;

    public static void render(DrawContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.options.hudHidden) return;

        long now = System.currentTimeMillis();
        boolean down = mc.options.attackKey.isPressed();
        if (down && !wasDown) clicks.add(now);
        wasDown = down;
        while (!clicks.isEmpty() && now - clicks.peek() > 1000) clicks.poll();

        if (Module.MINIMAP.on) Minimap.render(ctx, mc);

        y = 4;
        line(ctx, mc, "OlovUz", 0xFFFF6A00);
        if (Module.FPS.on) line(ctx, mc, "FPS: " + mc.getCurrentFps(), 0xFFFFB347);
        if (Module.COORDS.on) line(ctx, mc, String.format("XYZ: %.0f %.0f %.0f",
                mc.player.getX(), mc.player.getY(), mc.player.getZ()), 0xFFFFB347);
        if (Module.CPS.on) line(ctx, mc, "CPS: " + clicks.size(), 0xFFFFB347);

        if (Module.ARMOR.on) {
            EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
            for (EquipmentSlot slot : slots) {
                ItemStack stack = mc.player.getEquippedStack(slot);
                if (stack.isEmpty()) continue;
                ctx.drawItem(stack, 4, y);
                ctx.drawStackOverlay(mc.textRenderer, stack, 4, y);
                y += 18;
            }
        }
    }

    private static void line(DrawContext ctx, MinecraftClient mc, String text, int color) {
        ctx.fill(2, y - 2, mc.textRenderer.getWidth(text) + 8, y + 10, 0x90100500);
        ctx.drawTextWithShadow(mc.textRenderer, text, 5, y, color);
        y += 12;
    }
}
