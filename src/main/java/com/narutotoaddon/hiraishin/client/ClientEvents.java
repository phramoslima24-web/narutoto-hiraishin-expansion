package com.narutotoaddon.hiraishin.client;

import com.narutotoaddon.hiraishin.HiraishinMod;
import com.narutotoaddon.hiraishin.net.ActionPacket;
import com.narutotoaddon.hiraishin.net.ModNetwork;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = HiraishinMod.MODID, value = Dist.CLIENT)
public final class ClientEvents {
    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.screen != null) {
            return;
        }
        while (Keys.MARK.consumeClick()) {
            send(ActionPacket.MARK);
        }
        while (Keys.TELEPORT.consumeClick()) {
            send(ActionPacket.TELEPORT);
        }
        while (Keys.NEXT.consumeClick()) {
            send(ActionPacket.NEXT);
        }
        while (Keys.PREV.consumeClick()) {
            send(ActionPacket.PREV);
        }
        while (Keys.DORAI.consumeClick()) {
            send(ActionPacket.DORAI);
        }
        while (Keys.REMOVE.consumeClick()) {
            send(ActionPacket.REMOVE);
        }
    }

    private static void send(int action) {
        ClientData.touchHud();
        ModNetwork.sendToServer(new ActionPacket(action));
    }

    private ClientEvents() {
    }
}
