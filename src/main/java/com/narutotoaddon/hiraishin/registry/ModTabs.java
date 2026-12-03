package com.narutotoaddon.hiraishin.registry;

import com.narutotoaddon.hiraishin.HiraishinMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public final class ModTabs {
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, HiraishinMod.MODID);

    public static final RegistryObject<CreativeModeTab> MAIN = TABS.register("main",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup." + HiraishinMod.MODID))
                    .icon(() -> new ItemStack(ModItems.TEST_MANUAL.get()))
                    .displayItems((params, output) -> {
                        output.accept(ModItems.TEST_MANUAL.get());
                        output.accept(ModItems.HIRAISHIN_KUNAI.get());
                        output.accept(ModItems.HIRAISHIN_SCROLL.get());
                    })
                    .build());

    private ModTabs() {
    }
}
