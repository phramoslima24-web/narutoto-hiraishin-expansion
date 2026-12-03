package com.narutotoaddon.hiraishin.client;

import net.minecraft.client.Minecraft;

/** Ponte client-only usada pelo item (via DistExecutor) para abrir a tela do Manual. */
public final class ManualClient {
    public static void open() {
        Minecraft.getInstance().setScreen(new ManualScreen());
    }

    private ManualClient() {
    }
}
