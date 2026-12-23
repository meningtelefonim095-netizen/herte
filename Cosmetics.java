package uz.olov;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import java.util.Random;

/** Faqat o'zingizga ko'rinadigan zarrachali bezaklar. */
public class Cosmetics {
    public static final String[] NAMES = {"Olov", "Ko'k olov", "Yurak", "Nota", "Yulduz", "Sakura", "Elektr"};
    private static final ParticleEffect[] TYPES = {
            ParticleTypes.FLAME, ParticleTypes.SOUL_FIRE_FLAME, ParticleTypes.HEART, ParticleTypes.NOTE,
            ParticleTypes.END_ROD, ParticleTypes.CHERRY_LEAVES, ParticleTypes.ELECTRIC_SPARK};
    public static int style = 0;
    private static final Random random = new Random();
    private static int age;

    public static void tick(MinecraftClient mc) {
        ClientPlayerEntity p = mc.player;
        if (p == null || mc.world == null || p.isSpectator() || p.isInvisible()) return;
        age++;
        double x = p.getX(), y = p.getY(), z = p.getZ(), h = p.getHeight();

        if (Module.TRAIL.on && p.getVelocity().horizontalLengthSquared() > 0.002 && age % 2 == 0)
            add(mc, TYPES[style], x, y + 0.15, z);

        if (Module.HALO.on && age % 3 == 0) circle(mc, ParticleTypes.WAX_ON, x, y + h + 0.35, z, 0.35, 6);
        if (Module.RING.on && age % 4 == 0) circle(mc, ParticleTypes.FLAME, x, y + 0.05, z, 0.8, 10);

        if (Module.ORBIT.on) {
            double a = age * 0.25;
            add(mc, ParticleTypes.END_ROD, x + Math.cos(a), y + 1, z + Math.sin(a));
            add(mc, ParticleTypes.END_ROD, x - Math.cos(a), y + 1, z - Math.sin(a));
        }

        if (Module.HAT.on && age % 4 == 0) {
            for (int i = 0; i < 3; i++)
                circle(mc, ParticleTypes.ELECTRIC_SPARK, x, y + h + 0.05 + i * 0.12, z, 0.55 - i * 0.2, 12 - i * 4);
        }

        if (Module.WINGS.on && age % 4 == 0) {
            double yaw = Math.toRadians(p.bodyYaw);
            double fx = -Math.sin(yaw), fz = Math.cos(yaw);
            double rx = -fz, rz = fx;
            for (int i = 1; i <= 7; i++) {
                double side = i * 0.14, up = 1.1 + Math.sin(i * 0.45) * 0.55;
                for (int s = -1; s <= 1; s += 2) {
                    double px = x - fx * 0.35 + rx * side * s, pz = z - fz * 0.35 + rz * side * s;
                    add(mc, ParticleTypes.FLAME, px, y + up, pz);
                    add(mc, ParticleTypes.FLAME, px, y + up - 0.25 - i * 0.05, pz);
                }
            }
        }

        if (Module.SNOW.on)
            add(mc, ParticleTypes.SNOWFLAKE, x + random.nextDouble() * 6 - 3, y + 3, z + random.nextDouble() * 6 - 3);
    }

    private static void circle(MinecraftClient mc, ParticleEffect type, double x, double y, double z, double r, int n) {
        for (int i = 0; i < n; i++) {
            double a = Math.PI * 2 * i / n;
            add(mc, type, x + Math.cos(a) * r, y, z + Math.sin(a) * r);
        }
    }

    private static void add(MinecraftClient mc, ParticleEffect type, double x, double y, double z) {
        mc.world.addParticle(type, x, y, z, 0, 0, 0);
    }
}
