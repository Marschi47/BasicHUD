package com.github.marschi47.basichud;

import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

public class KeystrokesTracker {

    private static boolean isKeyBindingDown(KeyBinding keyBind) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.currentScreen != null) {
            return false;
        }
        int keyCode = keyBind.getKeyCode();
        if (keyCode > 0 && keyCode < Keyboard.KEYBOARD_SIZE) {
            return Keyboard.isKeyDown(keyCode);
        } else if (keyCode < 0) {
            int mouseButton = keyCode + 100;
            return mouseButton >= 0 && mouseButton < Mouse.getButtonCount() && Mouse.isButtonDown(mouseButton);
        }
        return false;
    }

    public static boolean isForwardPressed() {
        return isKeyBindingDown(Minecraft.getMinecraft().gameSettings.keyBindForward);
    }

    public static boolean isLeftPressed() {
        return isKeyBindingDown(Minecraft.getMinecraft().gameSettings.keyBindLeft);
    }

    public static boolean isBackPressed() {
        return isKeyBindingDown(Minecraft.getMinecraft().gameSettings.keyBindBack);
    }

    public static boolean isRightPressed() {
        return isKeyBindingDown(Minecraft.getMinecraft().gameSettings.keyBindRight);
    }

    public static boolean isJumpPressed() {
        return isKeyBindingDown(Minecraft.getMinecraft().gameSettings.keyBindJump);
    }

    public static boolean isSneakPressed() {
        return isKeyBindingDown(Minecraft.getMinecraft().gameSettings.keyBindSneak);
    }

    public static boolean leftClickPressed() {
        return Minecraft.getMinecraft().currentScreen == null && Mouse.isButtonDown(0);
    }

    public static boolean rightClickPressed() {
        return Minecraft.getMinecraft().currentScreen == null && Mouse.isButtonDown(1);
    }
}