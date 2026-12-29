package dev.zenvy;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;
import java.util.LinkedHashMap;
import java.util.Map;

public class Zenvy implements ClientModInitializer {
    public static final Map<String, Boolean> MODULES = new LinkedHashMap<>();
    public static KeyBinding zoom;

    public static boolean on(String name) { return MODULES.get(name); }

    @Override
    public void onInitializeClient() {
        for (String m : new String[]{"Логотип", "Инфо", "Клавиши", "Броня", "Цель"}) MODULES.put(m, true);
        KeyBinding menu = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "Меню Zenvy", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, "Zenvy Client"));
        zoom = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "Зум", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_C, "Zenvy Client"));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (menu.wasPressed()) client.setScreen(new Menu());
        });
        HudRenderCallback.EVENT.register((ctx, tick) -> Hud.render(ctx));
    }
}
