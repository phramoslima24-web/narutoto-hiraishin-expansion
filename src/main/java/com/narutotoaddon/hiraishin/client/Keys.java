package com.narutotoaddon.hiraishin.client;

import net.minecraft.client.KeyMapping;
import org.lwjgl.glfw.GLFW;

/** Teclas padrao escolhidas para nao colidir com as do Narutoto (C X Z V B N K . setas Ctrl). Todas rebindaveis. */
public final class Keys {
    public static final String CATEGORY = "key.categories.narutoto_hiraishin";
    public static final KeyMapping MARK = new KeyMapping("key.narutoto_hiraishin.mark", GLFW.GLFW_KEY_G, CATEGORY);
    public static final KeyMapping TELEPORT = new KeyMapping("key.narutoto_hiraishin.teleport", GLFW.GLFW_KEY_H, CATEGORY);
    public static final KeyMapping NEXT = new KeyMapping("key.narutoto_hiraishin.next", GLFW.GLFW_KEY_RIGHT_BRACKET, CATEGORY);
    public static final KeyMapping PREV = new KeyMapping("key.narutoto_hiraishin.prev", GLFW.GLFW_KEY_LEFT_BRACKET, CATEGORY);
    public static final KeyMapping DORAI = new KeyMapping("key.narutoto_hiraishin.dorai", GLFW.GLFW_KEY_J, CATEGORY);
    public static final KeyMapping REMOVE = new KeyMapping("key.narutoto_hiraishin.remove", GLFW.GLFW_KEY_BACKSLASH, CATEGORY);

    private Keys() {
    }
}
