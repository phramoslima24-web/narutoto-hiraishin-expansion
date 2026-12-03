package com.narutotoaddon.hiraishin.registry;

import com.narutotoaddon.hiraishin.HiraishinMod;
import com.narutotoaddon.hiraishin.item.HiraishinKunaiItem;
import com.narutotoaddon.hiraishin.item.HiraishinScrollItem;
import com.narutotoaddon.hiraishin.item.TestManualItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, HiraishinMod.MODID);

    public static final RegistryObject<Item> HIRAISHIN_KUNAI = ITEMS.register("hiraishin_kunai",
            () -> new HiraishinKunaiItem(new Item.Properties().stacksTo(16)));
    public static final RegistryObject<Item> HIRAISHIN_SCROLL = ITEMS.register("hiraishin_scroll",
            () -> new HiraishinScrollItem(new Item.Properties().stacksTo(16).rarity(Rarity.UNCOMMON)));
    public static final RegistryObject<Item> TEST_MANUAL = ITEMS.register("test_manual",
            () -> new TestManualItem(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)));

    private ModItems() {
    }
}
