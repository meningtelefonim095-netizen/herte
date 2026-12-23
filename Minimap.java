package uz.olov;

import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Heightmap;
import java.util.ArrayList;
import java.util.List;

public class Minimap {
    private static final int SIZE = 48, CELL = 2;
    private static final int[] colors = new int[SIZE * SIZE];
    public static final List<BlockPos> waypoints = new ArrayList<>();
    private static Object lastWorld;
    private static int age;

    public static void tick(MinecraftClient mc) {
        if (mc.world == null || mc.player == null) return;
        if (mc.world != lastWorld) { waypoints.clear(); lastWorld = mc.world; age = 0; }
        if (!Module.MINIMAP.on || age++ % 10 != 0) return;

        boolean roof = mc.world.getDimension().hasCeiling();
        int cx = mc.player.getBlockX(), cz = mc.player.getBlockZ();
        BlockPos.Mutable pos = new BlockPos.Mutable();
        for (int i = 0; i < SIZE; i++) {
            for (int j = 0; j < SIZE; j++) {
                int x = cx - SIZE / 2 + i, z = cz - SIZE / 2 + j;
                // Netherda shift ostidagi qavat ko'rsatiladi
                int y = roof ? mc.player.getBlockY() : mc.world.getTopY(Heightmap.Type.WORLD_SURFACE, x, z) - 1;
                pos.set(x, y, z);
                BlockState state = mc.world.getBlockState(pos);
                while (roof && state.isAir() && pos.getY() > y - 16) {
                    pos.move(0, -1, 0);
                    state = mc.world.getBlockState(pos);
                }
                colors[i * SIZE + j] = 0xFF000000 | state.getMapColor(mc.world, pos).color;
            }
        }
    }

    public static void render(DrawContext ctx, MinecraftClient mc) {
        int w = SIZE * CELL, left = ctx.getScaledWindowWidth() - w - 6, top = 6;
        ctx.fill(left - 2, top - 2, left + w + 2, top + w + 2, 0xFFFF6A00);
        for (int i = 0; i < SIZE; i++)
            for (int j = 0; j < SIZE; j++)
                ctx.fill(left + i * CELL, top + j * CELL, left + (i + 1) * CELL, top + (j + 1) * CELL, colors[i * SIZE + j]);

        for (BlockPos p : waypoints) {
            int x = clamp((int) (p.getX() - mc.player.getX()) * CELL + w / 2, w);
            int z = clamp((int) (p.getZ() - mc.player.getZ()) * CELL + w / 2, w);
            ctx.fill(left + x - 2, top + z - 2, left + x + 2, top + z + 2, 0xFF00E5FF);
        }

        // o'yinchi va qarash yo'nalishi (tepa = shimol)
        int mx = left + w / 2, mz = top + w / 2;
        double yaw = Math.toRadians(mc.player.getYaw());
        ctx.fill(mx - 2, mz - 2, mx + 2, mz + 2, 0xFFFFFFFF);
        for (int d = 3; d <= 7; d++) {
            int x = mx - (int) Math.round(Math.sin(yaw) * d), z = mz + (int) Math.round(Math.cos(yaw) * d);
            ctx.fill(x, z, x + 1, z + 1, 0xFFFF0000);
        }
        ctx.drawCenteredTextWithShadow(mc.textRenderer, "N", mx, top + 1, 0xFFFFFFFF);
    }

    private static int clamp(int v, int max) { return Math.max(2, Math.min(max - 2, v)); }
}
