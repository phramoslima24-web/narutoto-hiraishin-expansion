package com.narutotoaddon.hiraishin.client;

import com.narutotoaddon.hiraishin.HiraishinMod;
import com.narutotoaddon.hiraishin.registry.ModEntities;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = HiraishinMod.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class ClientModEvents {
    @SubscribeEvent
    public static void keys(RegisterKeyMappingsEvent e) {
        e.register(Keys.MARK);
        e.register(Keys.TELEPORT);
        e.register(Keys.NEXT);
        e.register(Keys.PREV);
        e.register(Keys.DORAI);
        e.register(Keys.REMOVE);
    }

    @SubscribeEvent
    public static void renderers(EntityRenderersEvent.RegisterRenderers e) {
        e.registerEntityRenderer(ModEntities.HIRAISHIN_KUNAI.get(), KunaiRenderer::new);
    }

    @SubscribeEvent
    public static void overlays(RegisterGuiOverlaysEvent e) {
        e.registerAboveAll("hiraishin_hud", HiraishinHud::render);
    }

    private ClientModEvents() {
    }
}
