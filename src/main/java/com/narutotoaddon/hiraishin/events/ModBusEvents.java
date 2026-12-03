package com.narutotoaddon.hiraishin.events;

import com.narutotoaddon.hiraishin.HiraishinMod;
import com.narutotoaddon.hiraishin.data.HiraishinData;
import net.minecraftforge.common.capabilities.RegisterCapabilitiesEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = HiraishinMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class ModBusEvents {
    @SubscribeEvent
    public static void registerCaps(RegisterCapabilitiesEvent e) {
        e.register(HiraishinData.class);
    }

    private ModBusEvents() {
    }
}
