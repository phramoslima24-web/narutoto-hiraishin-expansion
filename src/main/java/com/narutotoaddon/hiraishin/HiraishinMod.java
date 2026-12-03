package com.narutotoaddon.hiraishin;

import com.mojang.logging.LogUtils;
import com.narutotoaddon.hiraishin.net.ModNetwork;
import com.narutotoaddon.hiraishin.registry.ModEntities;
import com.narutotoaddon.hiraishin.registry.ModItems;
import com.narutotoaddon.hiraishin.registry.ModTabs;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

/**
 * Narutoto Hiraishin Expansion.
 * Addon independente: nao altera classes do Narutoto; le/escreve apenas o chakra dele por reflexao.
 */
@Mod(HiraishinMod.MODID)
public class HiraishinMod {
    public static final String MODID = "narutoto_hiraishin";
    public static final Logger LOGGER = LogUtils.getLogger();

    public HiraishinMod() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        ModItems.ITEMS.register(bus);
        ModEntities.ENTITIES.register(bus);
        ModTabs.TABS.register(bus);
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, HiraishinConfig.SPEC);
        ModNetwork.register();
    }
}
