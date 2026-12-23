package uz.olov;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import org.lwjgl.glfw.GLFW;

public class OlovClient implements ClientModInitializer {
    public static KeyBinding zoomKey;
    private static KeyBinding menuKey, addKey, clearKey;
    private boolean brightApplied, sprintApplied;

    @Override
    public void onInitializeClient() {
        zoomKey = key("Zoom", GLFW.GLFW_KEY_C);
        menuKey = key("Menyu", GLFW.GLFW_KEY_RIGHT_SHIFT);
        addKey = key("Waypoint qo'shish", GLFW.GLFW_KEY_B);
        clearKey = key("Waypointlarni o'chirish", GLFW.GLFW_KEY_N);
        HudRenderCallback.EVENT.register((ctx, counter) -> Hud.render(ctx));
        ClientTickEvents.END_CLIENT_TICK.register(this::tick);
    }

    private static KeyBinding key(String name, int code) {
        return KeyBindingHelper.registerKeyBinding(
                new KeyBinding(name, InputUtil.Type.KEYSYM, code, "OlovUz"));
    }

    private void tick(MinecraftClient mc) {
        while (menuKey.wasPressed()) mc.setScreen(new ClickGui());
        if (mc.player == null) return;
        Minimap.tick(mc);
        if (!mc.isPaused()) Cosmetics.tick(mc);
        while (addKey.wasPressed()) Minimap.waypoints.add(mc.player.getBlockPos());
        while (clearKey.wasPressed()) Minimap.waypoints.clear();

        if (Module.FULLBRIGHT.on) {
            mc.player.addStatusEffect(new StatusEffectInstance(
                    StatusEffects.NIGHT_VISION, 400, 0, false, false, false));
            brightApplied = true;
        } else if (brightApplied) {
            mc.player.removeStatusEffect(StatusEffects.NIGHT_VISION);
            brightApplied = false;
        }

        if (Module.SPRINT.on) {
            mc.options.sprintKey.setPressed(true);
            sprintApplied = true;
        } else if (sprintApplied) {
            mc.options.sprintKey.setPressed(false);
            sprintApplied = false;
        }
    }
}
