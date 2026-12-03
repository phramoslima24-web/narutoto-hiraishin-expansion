package com.narutotoaddon.hiraishin.data;

import com.narutotoaddon.hiraishin.HiraishinMod;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;
import net.minecraftforge.common.capabilities.ICapabilitySerializable;
import net.minecraftforge.common.util.LazyOptional;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/** Token da capability e provedor (registro/attach/clone ficam em ModBusEvents e CommonEvents). */
public final class HiraishinCaps {
    public static final Capability<HiraishinData> CAP = CapabilityManager.get(new CapabilityToken<>() {
    });
    public static final ResourceLocation ID = new ResourceLocation(HiraishinMod.MODID, "data");

    public static class Provider implements ICapabilitySerializable<CompoundTag> {
        private final HiraishinData data = new HiraishinData();
        private final LazyOptional<HiraishinData> optional = LazyOptional.of(() -> data);

        @Nonnull
        @Override
        public <T> LazyOptional<T> getCapability(@Nonnull Capability<T> cap, @Nullable Direction side) {
            return CAP.orEmpty(cap, optional);
        }

        @Override
        public CompoundTag serializeNBT() {
            return data.save();
        }

        @Override
        public void deserializeNBT(CompoundTag nbt) {
            data.load(nbt);
        }

        public void invalidate() {
            optional.invalidate();
        }
    }

    private HiraishinCaps() {
    }
}
