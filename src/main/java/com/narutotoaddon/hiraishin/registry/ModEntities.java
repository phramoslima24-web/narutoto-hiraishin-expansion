package com.narutotoaddon.hiraishin.registry;

import com.narutotoaddon.hiraishin.HiraishinMod;
import com.narutotoaddon.hiraishin.entity.HiraishinKunaiEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, HiraishinMod.MODID);

    public static final RegistryObject<EntityType<HiraishinKunaiEntity>> HIRAISHIN_KUNAI = ENTITIES.register("hiraishin_kunai",
            () -> EntityType.Builder.<HiraishinKunaiEntity>of(HiraishinKunaiEntity::new, MobCategory.MISC)
                    .sized(0.4F, 0.4F)
                    .clientTrackingRange(4)
                    .updateInterval(20)
                    .build(HiraishinMod.MODID + ":hiraishin_kunai"));

    private ModEntities() {
    }
}
