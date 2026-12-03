package com.narutotoaddon.hiraishin.logic;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;
import org.joml.Vector3f;

/** Efeitos amarelos (clarao do Hiraishin). Reaproveita som/particula do Narutoto quando existirem. */
public final class Fx {
    public static final DustParticleOptions YELLOW = new DustParticleOptions(new Vector3f(1.0F, 0.85F, 0.10F), 1.3F);
    public static final DustParticleOptions YELLOW_SMALL = new DustParticleOptions(new Vector3f(1.0F, 0.92F, 0.25F), 0.8F);

    private static ParticleOptions narutotoFlash() {
        Object p = ForgeRegistries.PARTICLE_TYPES.getValue(new ResourceLocation("narutoto", "flash"));
        return p instanceof SimpleParticleType s ? s : null;
    }

    public static void sound(ServerLevel level, Vec3 pos, String narutotoSound, SoundEvent fallback, float vol, float pitch) {
        SoundEvent ev = ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("narutoto", narutotoSound));
        level.playSound(null, pos.x, pos.y, pos.z, ev != null ? ev : fallback, SoundSource.PLAYERS, vol, pitch);
    }

    /** Clarao no ponto de partida/chegada. */
    public static void flash(ServerLevel level, Vec3 pos) {
        double y = pos.y + 1.0D;
        level.sendParticles(YELLOW, pos.x, y, pos.z, 45, 0.35D, 0.8D, 0.35D, 0.03D);
        level.sendParticles(ParticleTypes.END_ROD, pos.x, y, pos.z, 18, 0.25D, 0.7D, 0.25D, 0.12D);
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, pos.x, y, pos.z, 16, 0.4D, 0.8D, 0.4D, 0.25D);
        ParticleOptions f = narutotoFlash();
        if (f != null) {
            level.sendParticles(f, pos.x, y, pos.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
        }
    }

    /** Rastro amarelo ligando origem e destino (mesma dimensao). */
    public static void trail(ServerLevel level, Vec3 from, Vec3 to) {
        Vec3 d = to.subtract(from);
        double len = d.length();
        if (len < 1.5D) {
            return;
        }
        int steps = (int) Math.min(48, Math.max(6, len * 1.5D));
        for (int i = 0; i <= steps; i++) {
            double t = i / (double) steps;
            level.sendParticles(YELLOW_SMALL, from.x + d.x * t, from.y + 1.0D + d.y * t, from.z + d.z * t, 1, 0.05D, 0.05D, 0.05D, 0.0D);
        }
    }

    public static void teleportSound(ServerLevel level, Vec3 pos) {
        sound(level, pos, "hiraishin", SoundEvents.ENDERMAN_TELEPORT, 1.6F, 1.0F);
    }

    public static void markSound(ServerLevel level, Vec3 pos) {
        sound(level, pos, "chargingchakra", SoundEvents.AMETHYST_BLOCK_CHIME, 1.0F, 1.4F);
    }

    /** Selo/glifo breve sobre uma marca. */
    public static void markGlyph(ServerLevel level, Vec3 pos) {
        for (int i = 0; i < 24; i++) {
            double a = i * (Math.PI * 2.0D / 24.0D);
            level.sendParticles(YELLOW, pos.x + Math.cos(a) * 0.6D, pos.y + 0.1D, pos.z + Math.sin(a) * 0.6D, 1, 0.0D, 0.02D, 0.0D, 0.0D);
        }
        level.sendParticles(ParticleTypes.END_ROD, pos.x, pos.y + 0.3D, pos.z, 6, 0.1D, 0.3D, 0.1D, 0.02D);
    }

    private Fx() {
    }
}
