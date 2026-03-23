package com.example.cartpvphelper.client;

import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class KeybindHandler {

    public static KeyBinding toggleModKey;
    public static boolean modEnabled = false;

    public static void register() {
        toggleModKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.cartpvphelper.toggle",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_N,
                "category.cartpvphelper"
        ));
    }

    public static void tick() {
        while (toggleModKey.wasPressed()) {
            modEnabled = !modEnabled;
            System.out.println("CartPvPHelper: " + (modEnabled ? "Включен" : "Выключен"));
        }
    }
}